package com.ric.claw.di

import android.content.Context
import com.ric.claw.data.ai.AIRequestInterceptor
import com.ric.claw.data.ai.RequestLoggingInterceptor
import com.ric.claw.data.db.dao.WorkspaceDAO
import com.ric.claw.data.files.ChatDraftStore
import com.ric.claw.data.files.FileFolders
import com.ric.claw.data.files.FilesManager
import com.ric.claw.data.repository.ConversationRepository
import com.ric.claw.data.repository.FavoriteRepository
import com.ric.claw.data.repository.FilesRepository
import com.ric.claw.data.repository.FolderRepository
import com.ric.claw.data.repository.GenMediaRepository
import com.ric.claw.data.repository.MediaCreationRepository
import com.ric.claw.data.repository.MemoryRepository
import com.ric.claw.data.repository.TranslationHistoryRepository
import com.ric.claw.data.repository.WorkspaceRepository
import com.ric.claw.data.skills.SkillManager
import com.ric.claw.data.sync.importer.DeepSeekMigrator
import com.ric.claw.lib.workspace.ProotShellRunner
import com.ric.claw.lib.workspace.RootfsInstaller
import com.ric.claw.lib.workspace.WorkspaceBindMount
import com.ric.claw.lib.workspace.WorkspaceManager
import com.ric.claw.lib.workspace.sandbox.SandboxIdStore
import com.ric.claw.lib.workspace.sandbox.SandboxSessions
import com.ric.claw.lib.workspace.ssh.SshConnectionPool
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import org.koin.dsl.onClose
import java.io.File

val repositoryModule = module {
    single {
        ConversationRepository(get(), get(), get(), get(), get(), get(), get())
    }

    single {
        FolderRepository(get(), get())
    }

    single {
        MemoryRepository(get())
    }

    single {
        TranslationHistoryRepository(get())
    }

    single {
        GenMediaRepository(get())
    }

    single {
        MediaCreationRepository(context = get(), database = get(), dao = get(), json = get())
    }

    single {
        FilesRepository(get())
    }

    single {
        FavoriteRepository(get())
    }

    single {
        val context: Context = get()
        WorkspaceManager(
            baseDir = File(context.filesDir, "workspaces"),
            shellRunner = ProotShellRunner(
                nativeLibraryDir = File(context.applicationInfo.nativeLibraryDir),
            ),
            // 同一份挂载表同时用于 PRoot 的 -b 参数 (命令执行与终端)、文件工具的路径解析和写入审批, 避免多处漂移
            bindMounts = listOf(
                WorkspaceBindMount(
                    source = File(context.filesDir, FileFolders.SKILLS).apply { mkdirs() },
                    target = "/skills",
                    writable = true,
                ),
                WorkspaceBindMount(
                    source = File(context.filesDir, FileFolders.BUILTIN_SKILLS).apply { mkdirs() },
                    target = "/builtin_skills",
                ),
                WorkspaceBindMount(
                    source = File(context.filesDir, FileFolders.TOOL_OUTPUTS).apply { mkdirs() },
                    target = "/tool_outputs",
                ),
                WorkspaceBindMount(
                    source = File(context.filesDir, FileFolders.UPLOAD).apply { mkdirs() },
                    target = "/upload",
                ),
            ),
        )
    }

    single {
        RootfsInstaller(get())
    }

    single {
        SshConnectionPool()
    } onClose { it?.close() }

    single {
        val dao: WorkspaceDAO = get()
        // 复用代理等网络设置, 去掉会把 API Key 和访问令牌写进日志的拦截器
        val http = get<OkHttpClient>().newBuilder().apply {
            interceptors().removeAll { it is HttpLoggingInterceptor || it is AIRequestInterceptor }
            networkInterceptors().removeAll { it is RequestLoggingInterceptor }
        }.build()
        SandboxSessions(
            http = http,
            store = object : SandboxIdStore {
                override fun load(workspaceId: String): String? = dao.getSandboxId(workspaceId)

                override fun save(workspaceId: String, sandboxId: String?): Boolean =
                    dao.setSandboxId(workspaceId, sandboxId) > 0

                override fun revision(workspaceId: String): String? = dao.getSandboxConfig(workspaceId)
            },
        )
    }

    single {
        WorkspaceRepository(get(), get(), get(), get(), get(), get())
    }

    single {
        FilesManager(get(), get(), get(), get())
    }

    single {
        ChatDraftStore(get(), get())
    }

    single {
        SkillManager(get(), get())
    }

    single {
        DeepSeekMigrator(get(), get(), get(), get())
    }
}
