package com.ric.claw.di

import android.content.Context
import kotlinx.serialization.json.Json
import com.ric.claw.AppScope
import com.ric.claw.data.ai.ChatRequestFactory
import com.ric.claw.data.ai.tools.ChatToolFactory
import com.ric.claw.data.ai.tools.local.LocalTools
import com.ric.claw.data.event.AppEventBus
import com.ric.claw.data.files.DocumentReader
import com.ric.claw.phoneuse.PhoneUseManager
import com.ric.claw.service.BackgroundShellManager
import com.ric.claw.service.ChatFloatingTracker
import com.ric.claw.service.ChatNotificationManager
import com.ric.claw.service.ChatService
import com.ric.claw.service.MediaCreationService
import com.ric.claw.ui.floating.ChatFloatingWindows
import com.ric.claw.ui.pages.extensions.workspace.WorkspaceTerminalSessionManager
import com.ric.claw.utils.EmojiData
import com.ric.claw.utils.EmojiUtils
import com.ric.claw.utils.JsonInstant
import com.ric.claw.utils.SoundEffectPlayer
import com.ric.claw.utils.UpdateChecker
import com.ric.claw.web.WebServerManager
import com.ric.claw.lib.tts.provider.TTSManager
import org.koin.dsl.module

val appModule = module {
    single<Json> { JsonInstant }

    single {
        AppEventBus()
    }

    single {
        PhoneUseManager()
    }

    single {
        LocalTools(get(), get(), get(), get(), get(), get())
    }

    single {
        UpdateChecker(
            client = get(),
            appScope = get(),
        )
    }

    single {
        AppScope()
    }

    single<EmojiData> {
        EmojiUtils.loadEmoji(get())
    }

    single {
        TTSManager(get())
    }

    single {
        SoundEffectPlayer(get())
    }

    single {
        WorkspaceTerminalSessionManager(get(), get(), get(), get())
    }

    // 生成通知与业务解耦：ChatService 只发事件，通知由这里消费；
    // createdAtStart 保证进程启动即订阅，否则后台生成的事件会因无订阅者而丢失
    single(createdAtStart = true) {
        ChatNotificationManager(
            context = get(),
            appScope = get(),
            eventBus = get(),
            settingsStore = get(),
        )
    }

    // ChatService 只在后台才用到，延迟创建
    single {
        ChatFloatingTracker(
            appScope = get(),
            lazyChatService = lazy { get() },
            settingsStore = get(),
        )
    }

    // 同上，进程启动即开始监听前后台切换
    single(createdAtStart = true) {
        ChatFloatingWindows(
            context = get(),
            appScope = get(),
            tracker = get(),
            phoneUseManager = get(),
            lazyChatService = lazy { get() },
        )
    }

    single { DocumentReader(cacheDir = get<Context>().cacheDir) }

    single {
        ChatToolFactory(
            context = get(),
            memoryRepository = get(),
            conversationRepository = get(),
            localTools = get(),
            mcpManager = get(),
            skillManager = get(),
            workspaceRepository = get(),
            backgroundShellManager = get(),
            documentReader = get(),
        )
    }

    single {
        BackgroundShellManager(
            context = get(),
            workspaceRepository = get(),
        )
    }

    single {
        ChatRequestFactory(
            context = get(),
            providerManager = get(),
            usageRecorder = get(),
            chatToolFactory = get(),
            memoryRepository = get(),
            templateTransformer = get(),
            workspaceRepository = get(),
            documentReader = get(),
        )
    }

    single {
        ChatService(
            context = get(),
            appScope = get(),
            appEventBus = get(),
            settingsStore = get(),
            conversationRepo = get(),
            requestFactory = get(),
            memoryConsolidationScheduler = get(),
            translationHandler = get(),
            metaGenerator = get(),
            toolApprovalReviewer = get(),
            mcpManager = get(),
            filesManager = get(),
            folderRepository = get(),
            backgroundShellManager = get(),
            draftStore = get(),
        )
    }

    single {
        MediaCreationService(
            context = get(),
            appScope = get(),
            settingsStore = get(),
            repository = get(),
            manager = get(),
            remoteFileStore = get(),
            okHttpClient = get(),
        )
    }

    single {
        WebServerManager(
            context = get(),
            appScope = get(),
            chatService = get(),
            conversationRepo = get(),
            folderRepo = get(),
            settingsStore = get(),
            filesManager = get()
        )
    }
}
