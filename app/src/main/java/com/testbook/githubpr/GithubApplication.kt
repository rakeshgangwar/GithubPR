package com.testbook.githubpr

import android.app.Activity
import android.app.Application
import com.testbook.githubpr.di.AppInjector
import dagger.android.AndroidInjector
import dagger.android.DispatchingAndroidInjector
import dagger.android.HasActivityInjector
import javax.inject.Inject

/**
 * Application class for GitHub PR Viewer.
 *
 * This class serves as the entry point for the application and is responsible for:
 * - Initializing the Dagger dependency injection framework
 * - Providing the AndroidInjector for Activity injection
 * - Setting up global application state
 *
 * The class implements [HasActivityInjector] to enable Dagger Android's automatic
 * Activity injection mechanism.
 *
 * @see AppInjector for dependency injection initialization
 */
class GithubApplication : Application(), HasActivityInjector {

    /**
     * Dagger's injector for Activities.
     * This is automatically injected after [AppInjector.init] is called.
     * It dispatches injection requests to the appropriate Activity injectors.
     */
    @Inject
    lateinit var dispatchingAndroidInjector: DispatchingAndroidInjector<Activity>

    /**
     * Called when the application is starting, before any activity, service,
     * or receiver objects have been created.
     *
     * Initializes the Dagger dependency injection framework via [AppInjector.init].
     */
    override fun onCreate() {
        super.onCreate()
        AppInjector.init(this)
    }

    /**
     * Returns the [AndroidInjector] for Activities.
     *
     * This method is called by Dagger Android to inject dependencies into
     * Activities when they are created.
     *
     * @return The dispatching injector for Activities
     */
    override fun activityInjector(): AndroidInjector<Activity> {
        return dispatchingAndroidInjector
    }

}