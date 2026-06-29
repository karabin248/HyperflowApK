package com.hyperflow.operator

import android.app.Application
import com.hyperflow.operator.data.network.ApiClientProvider
import com.hyperflow.operator.data.repository.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class HyperflowApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob())

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var apiClientProvider: ApiClientProvider
        private set

    lateinit var tasksRepository: TasksRepository
        private set

    lateinit var workflowsRepository: WorkflowsRepository
        private set

    lateinit var approvalsRepository: ApprovalsRepository
        private set

    lateinit var repositoriesRepository: RepositoriesRepository
        private set

    lateinit var agentsRepository: AgentsRepository
        private set

    lateinit var miscRepository: MiscRepository
        private set

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(this)
        val sharedSettings = settingsRepository.settings.stateIn(
            scope = appScope,
            started = SharingStarted.Eagerly,
            initialValue = ConnectionSettings(
                baseUrl = BuildConfig.DEFAULT_BASE_URL,
                apiToken = "",
            ),
        )
        apiClientProvider = ApiClientProvider(sharedSettings, appScope)
        tasksRepository = TasksRepository(apiClientProvider)
        workflowsRepository = WorkflowsRepository(apiClientProvider)
        approvalsRepository = ApprovalsRepository(apiClientProvider)
        repositoriesRepository = RepositoriesRepository(apiClientProvider)
        agentsRepository = AgentsRepository(apiClientProvider)
        miscRepository = MiscRepository(apiClientProvider)
    }

    override fun onTerminate() {
        appScope.cancel()
        super.onTerminate()
    }
}
