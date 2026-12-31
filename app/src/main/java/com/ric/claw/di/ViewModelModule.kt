package com.ric.claw.di

import com.ric.claw.ui.pages.assistant.AssistantVM
import com.ric.claw.ui.pages.assistant.detail.AssistantDetailVM
import com.ric.claw.ui.pages.backup.BackupVM
import com.ric.claw.ui.pages.chat.ChatDrawerVM
import com.ric.claw.ui.pages.chat.ChatVM
import com.ric.claw.ui.pages.debug.DebugVM
import com.ric.claw.ui.pages.extensions.PromptVM
import com.ric.claw.ui.pages.extensions.QuickMessagesVM
import com.ric.claw.ui.pages.extensions.skills.SkillDetailVM
import com.ric.claw.ui.pages.extensions.skills.SkillsVM
import com.ric.claw.ui.pages.extensions.workspace.WorkspaceDetailVM
import com.ric.claw.ui.pages.extensions.workspace.WorkspaceSandboxEditorVM
import com.ric.claw.ui.pages.extensions.workspace.WorkspaceSshEditorVM
import com.ric.claw.ui.pages.extensions.workspace.WorkspaceVM
import com.ric.claw.ui.pages.favorite.FavoriteVM
import com.ric.claw.ui.pages.history.HistoryVM
import com.ric.claw.ui.pages.home.HomeVM
import com.ric.claw.ui.pages.home.ProfileVM
import com.ric.claw.ui.pages.imggen.ImgGenVM
import com.ric.claw.ui.pages.mediacreation.MediaCreationSessionsVM
import com.ric.claw.ui.pages.mediacreation.MediaCreationVM
import com.ric.claw.ui.pages.memory.MemoryFileVM
import com.ric.claw.ui.pages.quickstart.QuickStartVM
import com.ric.claw.ui.pages.search.SearchVM
import com.ric.claw.ui.pages.setting.SettingVM
import com.ric.claw.ui.pages.share.handler.ShareHandlerVM
import com.ric.claw.ui.pages.stats.StatsVM
import com.ric.claw.ui.pages.translator.TranslatorVM
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModel<ChatVM> { params ->
        ChatVM(
            id = params[0],
            assistantId = params[1],
            context = get(),
            settingsStore = get(),
            chatService = get(),
            updateChecker = get(),
            filesManager = get(),
            favoriteRepository = get(),
            backgroundShellManager = get(),
            draftStore = get(),
            appScope = get(),
        )
    }
    viewModelOf(::ChatDrawerVM)
    viewModelOf(::HomeVM)
    viewModelOf(::ProfileVM)
    viewModelOf(::SettingVM)
    viewModelOf(::DebugVM)
    viewModelOf(::HistoryVM)
    viewModelOf(::AssistantVM)
    viewModel<AssistantDetailVM> {
        AssistantDetailVM(
            id = it.get(),
            settingsStore = get(),
            memoryRepository = get(),
            memoryConsolidationScheduler = get(),
            filesManager = get(),
            skillManager = get(),
            workspaceRepository = get(),
        )
    }
    viewModel<MemoryFileVM> {
        MemoryFileVM(
            memoryId = it[0],
            path = it[1],
            memoryRepository = get(),
        )
    }
    viewModelOf(::TranslatorVM)
    viewModel<ShareHandlerVM> {
        ShareHandlerVM(
            text = it.get(),
            settingsStore = get(),
        )
    }
    viewModelOf(::BackupVM)
    viewModelOf(::QuickStartVM)
    viewModelOf(::ImgGenVM)
    viewModelOf(::MediaCreationSessionsVM)
    viewModel<MediaCreationVM> {
        MediaCreationVM(
            id = it.get(),
            context = get(),
            settingsStore = get(),
            repository = get(),
            service = get(),
            remoteFileStore = get(),
            appScope = get(),
        )
    }
    viewModelOf(::PromptVM)
    viewModelOf(::QuickMessagesVM)
    viewModelOf(::SkillsVM)
    viewModelOf(::SkillDetailVM)
    viewModelOf(::WorkspaceVM)
    viewModel<WorkspaceDetailVM> {
        WorkspaceDetailVM(
            id = it.get(),
            repository = get(),
            terminalSessionManager = get(),
            backgroundShellManager = get(),
        )
    }
    viewModel<WorkspaceSshEditorVM> {
        WorkspaceSshEditorVM(
            id = it.getOrNull(),
            repository = get(),
        )
    }
    viewModel<WorkspaceSandboxEditorVM> {
        WorkspaceSandboxEditorVM(
            id = it.getOrNull(),
            repository = get(),
        )
    }
    viewModelOf(::FavoriteVM)
    viewModelOf(::SearchVM)
    viewModelOf(::StatsVM)
}
