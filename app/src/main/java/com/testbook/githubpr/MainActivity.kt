package com.testbook.githubpr

import android.os.Bundle
import dagger.android.support.DaggerAppCompatActivity

/**
 * Main Activity for the GitHub PR Viewer application.
 *
 * This Activity serves as the single container for the entire application,
 * following the Single Activity Architecture pattern. It hosts a NavHostFragment
 * that manages fragment navigation between different screens.
 *
 * The Activity extends [DaggerAppCompatActivity] to enable automatic dependency
 * injection for fragments hosted within this activity.
 *
 * Navigation Flow:
 * - InputFragment (Start destination) - User search and repository list
 * - ResultFragment - Pull request list for selected repository
 *
 * @see InputFragment for the initial user input screen
 * @see ResultFragment for the pull request display screen
 */
class MainActivity : DaggerAppCompatActivity() {

    /**
     * Called when the activity is starting.
     *
     * Sets up the activity's UI by inflating the main layout which contains
     * the NavHostFragment for fragment-based navigation.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down, this Bundle contains the data it most
     *     recently supplied in [onSaveInstanceState]. Otherwise it is null.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}
