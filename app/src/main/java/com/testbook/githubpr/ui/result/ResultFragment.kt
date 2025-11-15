package com.testbook.githubpr.ui.result

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import com.testbook.githubpr.R
import com.testbook.githubpr.models.pr.PullRequest
import com.testbook.githubpr.ui.input.InteractionListener
import dagger.android.support.DaggerFragment
import kotlinx.android.synthetic.main.result_fragment.*
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Fragment for displaying pull requests for a selected GitHub repository.
 *
 * This Fragment is responsible for:
 * - Receiving repository information (username and repo name) from navigation arguments
 * - Fetching all pull requests for the specified repository
 * - Displaying pull requests in a scrollable list
 * - Handling pull request selection to open in a web browser
 * - Managing loading and error states
 *
 * The Fragment follows the MVVM pattern, delegating business logic to [ResultViewModel]
 * and focusing solely on UI presentation and user interaction handling.
 *
 * Dependencies are automatically injected by Dagger Android when the Fragment is created.
 *
 * Navigation Arguments (received from InputFragment):
 * - username: The GitHub username (repository owner)
 * - repo_name: The repository name
 *
 * UI Components:
 * - Loading animation during API calls (Lottie animation)
 * - RecyclerView for displaying pull request list
 * - Error state with animated emoji
 *
 * User Actions:
 * - Tap on a pull request → Opens PR in default web browser via Intent
 *
 * @see ResultViewModel for business logic
 * @see ResultAdapter for pull request list rendering
 * @see InputFragment for the source screen that navigates here
 */
class ResultFragment : DaggerFragment(), InteractionListener {

    /**
     * Factory for creating ViewModels with dependencies.
     * Injected by Dagger via [GithubViewModelFactory].
     */
    @Inject
    lateinit var viewModelFactory: ViewModelProvider.Factory

    /**
     * ViewModel instance for this Fragment.
     * Survives configuration changes (e.g., screen rotation).
     */
    private lateinit var viewModel: ResultViewModel

    /**
     * Called to create the view hierarchy for this Fragment.
     *
     * @param inflater The LayoutInflater object to inflate views
     * @param container The parent view that the fragment's UI should be attached to
     * @param savedInstanceState Previous state data (if any)
     * @return The root View for the fragment's UI
     */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.result_fragment, container, false)
    }

    /**
     * Called when the fragment's activity has been created and this fragment's
     * view hierarchy instantiated.
     *
     * Sets up:
     * - ViewModel initialization via ViewModelProviders
     * - Extracts navigation arguments (username and repo_name)
     * - Initiates pull request fetching automatically
     */
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        // Initialize ViewModel with custom factory for dependency injection
        viewModel = ViewModelProviders.of(this, viewModelFactory).get(ResultViewModel::class.java)

        // Extract navigation arguments passed from InputFragment
        // Note: Using !! operator assumes arguments are always present (safe due to navigation flow)
        getPullRequests(arguments?.getString("username")!!, arguments?.getString("repo_name")!!)
    }

    /**
     * Fetches all pull requests for the specified GitHub repository.
     *
     * This method launches a coroutine to make an asynchronous API call.
     * On success with data, it updates the UI with the pull request list.
     * On failure or empty results, it displays an error state.
     *
     * The loading animation is shown immediately when this method is called.
     *
     * Note: Uses GlobalScope which is not best practice. Should use viewModelScope
     * or lifecycleScope for proper lifecycle management.
     *
     * @param username The GitHub username (repository owner)
     * @param repo_name The repository name
     */
    private fun getPullRequests(username: String, repo_name: String) {
        loading_animation.visibility = View.VISIBLE
        GlobalScope.launch {
            val result = viewModel.getPullRequests(username, repo_name)
            // Check if response is successful (HTTP 2xx status code)
            if (result != null && result.isSuccessful) {
                val repos = result.body()
                if (repos != null && repos.isNotEmpty()) {
                    // Pull requests found, update UI
                    setData(repos)
                } else {
                    // Repository has no pull requests (empty list)
                    showError()
                }
            } else {
                // API call failed (network error, 404, etc.)
                showError()
            }
        }
    }

    /**
     * Updates the UI with the list of pull requests.
     *
     * This method:
     * - Hides the loading animation
     * - Configures RecyclerView with LinearLayoutManager
     * - Sets up the adapter with pull request data and click listener
     * - Makes the RecyclerView visible
     *
     * Must be called on the main UI thread.
     *
     * @param repos List of pull requests to display
     */
    private fun setData(repos: List<PullRequest>) {
        activity?.runOnUiThread {
            loading_animation.visibility = View.GONE
            recycler_view.layoutManager = LinearLayoutManager(context)
            recycler_view.adapter = ResultAdapter(repos, this)
            recycler_view.visibility = View.VISIBLE
        }
    }

    /**
     * Displays an error state when pull requests cannot be fetched or are empty.
     *
     * This method:
     * - Changes the loading animation to an error emoji animation
     * - Shows a toast message at the top of the screen
     * - Provides user feedback that no pull requests were found
     *
     * Must be called on the main UI thread.
     */
    private fun showError() {
        activity?.runOnUiThread {
            // Switch to error animation (from loading animation)
            loading_animation.setAnimation(R.raw.error_emoji)
            // Display toast at top of screen
            val toast = Toast.makeText(context, "No pull requests found", Toast.LENGTH_SHORT)
            toast.setGravity(Gravity.TOP, 0, 0)
            toast.show()
        }
    }

    /**
     * Opens a pull request in the default web browser.
     *
     * This method is called when a user taps on a pull request in the list
     * (via the InteractionListener interface). It creates an ACTION_VIEW Intent
     * with the pull request's HTML URL and launches the browser.
     *
     * @param repo The URL of the pull request to open (e.g., https://github.com/user/repo/pull/123)
     */
    override fun openResult(repo: String) {
        // Create implicit intent to view URL in browser
        val i = Intent(Intent.ACTION_VIEW)
        i.data = Uri.parse(repo)
        startActivity(i)
    }

}
