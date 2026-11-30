package bg.pu.mobileapps.tasks

import android.app.Application
import bg.pu.mobileapps.tasks.di.AppContainer
import com.google.android.material.color.DynamicColors

class TasksApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}