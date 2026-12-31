package com.ric.claw.data.ai.tools

import android.content.Context
import android.util.Log
import kotlinx.serialization.json.jsonObject
import com.ric.claw.lib.ai.core.Tool
import com.ric.claw.lib.ai.provider.BuiltInTools
import com.ric.claw.lib.ai.provider.Model
import com.ric.claw.lib.ai.provider.ModelAbility
import com.ric.claw.lib.ai.ui.UIMessagePart
import com.ric.claw.data.ai.mcp.McpManager
import com.ric.claw.data.ai.mcp.mcpToolName
import com.ric.claw.data.ai.tools.local.LocalTools
import com.ric.claw.data.datastore.Settings
import com.ric.claw.data.files.DocumentReader
import com.ric.claw.data.files.FileFolders
import com.ric.claw.data.model.Assistant
import com.ric.claw.data.repository.ConversationRepository
import com.ric.claw.data.repository.MemoryRepository
import com.ric.claw.data.repository.WorkspaceRepository
import com.ric.claw.data.repository.memoryId
import com.ric.claw.data.skills.SkillManager
import com.ric.claw.service.BackgroundShellManager
import java.io.File
import kotlin.uuid.Uuid

private const val TAG = "ChatToolFactory"
private const val MAX_TOOL_OUTPUT_CHARS = 32 * 1024
private const val TOOL_OUTPUT_PREVIEW_CHARS = 4 * 1024

// 搜索结果的体积由用户设置的结果数决定，且结果列表 UI 与引用跳转都依赖完整的 JSON 结构，不参与截断
private val TOOLS_WITHOUT_OUTPUT_TRUNCATION = setOf("search_web")

internal fun shouldUseExternalWebSearch(assistant: Assistant, model: Model): Boolean {
    return assistant.enableWebSearch && BuiltInTools.Search !in model.tools
}

class InvalidMcpServerNamesException(val names: List<String>) :
    IllegalStateException("Invalid MCP server names: ${names.joinToString(", ")}")

/** Creates the complete tool set for one generation run, including approval resumption. */
class ChatToolFactory(
    private val context: Context,
    private val memoryRepository: MemoryRepository,
    private val conversationRepository: ConversationRepository,
    private val localTools: LocalTools,
    private val mcpManager: McpManager,
    private val skillManager: SkillManager,
    private val workspaceRepository: WorkspaceRepository,
    private val backgroundShellManager: BackgroundShellManager,
    private val documentReader: DocumentReader,
) {
    suspend fun createTools(
        settings: Settings,
        assistant: Assistant,
        model: Model,
        conversationId: Uuid,
        workspaceCwd: String? = null,
        documents: List<UIMessagePart.Document> = emptyList(),
    ): List<Tool> {
        val workspaces = workspaceRepository.readyWorkspacesOf(assistant, workspaceCwd)
        val tools = buildList {
            if (assistant.enableMemory) {
                addAll(buildMemoryTools(memoryRepository, assistant.memoryId))
            }
            if (shouldUseExternalWebSearch(assistant, model)) {
                addAll(createSearchTools(settings))
            }
            addAll(localTools.getTools(assistant.localTools))
            if (assistant.enableRecentChatsReference) {
                addAll(createConversationTools(conversationRepository, assistant.id))
            }
            // 模型不支持工具时长附件仍然直接附上全文
            if (ModelAbility.TOOL in model.abilities) {
                addAll(createDocumentTools(documents) { documentReader.read(it) })
            }
            addAll(createWorkspaceTools(workspaces, workspaceRepository, conversationId, backgroundShellManager))
            addAll(
                createSkillTools(
                    enabledSkills = assistant.enabledSkills,
                    allSkills = if (assistant.enabledSkills.isEmpty()) emptyList() else skillManager.listSkills(),
                    mcpSkills = mcpManager.getAvailableSkills(assistant),
                    readMcpSkill = mcpManager::readSkill,
                )
            )

            val mcpTools = mcpManager.getAllAvailableTools(assistant)
            val invalidNames = mcpTools
                .map { it.second }
                .distinct()
                .filter { name -> name.isEmpty() || !name.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' } }
            if (invalidNames.isNotEmpty()) {
                throw InvalidMcpServerNamesException(invalidNames)
            }
            mcpTools.forEach { (serverId, serverName, tool) ->
                add(
                    Tool(
                        name = mcpToolName(serverName, tool.name),
                        description = tool.description ?: "",
                        parameters = { tool.inputSchema },
                        needsApproval = { tool.needsApproval },
                        execute = { mcpManager.callTool(serverId, tool.name, it.jsonObject) },
                    )
                )
            }
        }
        // 过长的输出存成文件让模型用 shell 按需读取；没有 shell 时模型读不到文件，只能原样返回。
        // 文件放在本机, 只有本地 Rootfs 挂载了 /tool_outputs, 远程工作区同样读不到
        val local = workspaces.find { !it.entity.isRemote() } ?: return tools
        val location = if (workspaces.size > 1) " in workspace \"${local.label}\"" else ""
        return tools.map { withOutputTruncation(it, location) }
    }

    private fun withOutputTruncation(tool: Tool, location: String): Tool {
        if (tool.name in TOOLS_WITHOUT_OUTPUT_TRUNCATION) return tool
        val execute = tool.execute
        return tool.copy(execute = { truncateOutput(execute(it), location) })
    }

    private fun truncateOutput(output: List<UIMessagePart>, location: String): List<UIMessagePart> {
        val textParts = output.filterIsInstance<UIMessagePart.Text>()
        val totalChars = textParts.sumOf { it.text.length }
        if (totalChars <= MAX_TOOL_OUTPUT_CHARS) return output

        val fileName = "${Uuid.random()}.txt"
        Log.i(TAG, "truncateOutput: saving $totalChars chars to $fileName")
        val fullText = textParts.joinToString("\n") { it.text }
        val outputDir = File(context.filesDir, FileFolders.TOOL_OUTPUTS).apply { mkdirs() }
        File(outputDir, fileName).writeText(fullText)

        return listOf(
            UIMessagePart.Text(
                buildString {
                    appendLine("[Tool output truncated: $totalChars characters total]")
                    appendLine("Full output saved to: /tool_outputs/$fileName$location")
                    appendLine("Use shell to read: `cat /tool_outputs/$fileName`")
                    appendLine("Use shell to search: `grep \"pattern\" /tool_outputs/$fileName`")
                    appendLine()
                    append(fullText.take(TOOL_OUTPUT_PREVIEW_CHARS))
                }
            )
        ) + output.filter { it !is UIMessagePart.Text }
    }
}
