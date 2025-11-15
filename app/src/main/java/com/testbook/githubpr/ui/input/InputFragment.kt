package com.testbook.githubpr.ui.input

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProviders
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.testbook.githubpr.R
import com.testbook.githubpr.models.Repo
import dagger.android.support.DaggerFragment
import kotlinx.android.synthetic.main.input_fragment.*
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Fragment for the initial input screen where users can search for GitHub users
 * and view their repositories.
 *
 * This Fragment is responsible for:
 * - Accepting GitHub username input from the user
 * - Fetching and displaying user information
 * - Displaying a list of the user's public repositories
 * - Handling repository selection to navigate to the pull request view
 *
 * The Fragment follows the MVVM pattern, delegating business logic to [InputViewModel]
 * and focusing solely on UI presentation and user interaction handling.
 *
 * Dependencies are automatically injected by Dagger Android when the Fragment is created.
 *
 * UI Components:
 * - Username input field with submit button
 * - Loading animation during API calls (Lottie animation)
 * - RecyclerView for displaying repository list
 * - Error state display
 *
 * Navigation:
 * - On repository selection → Navigate to ResultFragment with username and repo_name arguments
 *
 * @see InputViewModel for business logic
 * @see RepoAdapter for repository list rendering
 * @see ResultFragment for the destination screen
 */
class InputFragment : DaggerFragment(), InteractionListener {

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
    private lateinit var viewModel: InputViewModel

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
        return inflater.inflate(R.layout.input_fragment, container, false)
    }

    /**
     * Called when the fragment's activity has been created and this fragment's
     * view hierarchy instantiated.
     *
     * Sets up:
     * - ViewModel initialization via ViewModelProviders
     * - Username submit button click listener
     * - Input validation and keyboard management
     */
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        // Initialize ViewModel with custom factory for dependency injection
        viewModel = ViewModelProviders.of(this, viewModelFactory).get(InputViewModel::class.java)

        // Setup submit button click listener
        username_submit.setOnClickListener {
            val usernameString = username.text.toString()

            // Hide the soft keyboard after user submits
            val inputManager = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            inputManager.hideSoftInputFromWindow(
                activity?.currentFocus?.windowToken,
                InputMethodManager.HIDE_NOT_ALWAYS
            )
            username.clearFocus()

            // Validate input before making API call
            if (usernameString.isEmpty()) {
                Toast.makeText(context, "Username cannot be empty", Toast.LENGTH_SHORT).show()
            } else {
                // Start user fetch process and show loading animation
                getUser(usernameString)
                loading_animation.visibility = View.VISIBLE
            }
        }
    }

    /**
     * Called when the fragment is visible to the user and actively running.
     * Clears the username input field when returning to this screen.
     */
    override fun onResume() {
        super.onResume()
        username.setText("")
    }

    /**
     * Fetches user information from the GitHub API.
     *
     * This method launches a coroutine to make an asynchronous API call.
     * On success, it automatically proceeds to fetch the user's repositories.
     * On failure, it displays an error message and hides the loading animation.
     *
     * Note: Uses GlobalScope which is not best practice. Should use viewModelScope
     * or lifecycleScope for proper lifecycle management.
     *
     * @param username The GitHub username to search for
     */
    private fun getUser(username: String) {
        GlobalScope.launch {
            val response = viewModel.getUser(username)
            // Check if response is successful (HTTP 2xx status code)
            if (response != null && response.isSuccessful) {
                val user = response.body()
                if (user != null) {
                    // User found successfully, fetch their repositories
                    getRepositories(user.login)
                }
            } else {
                // User not found or API error occurred
                activity?.runOnUiThread {
                    loading_animation.visibility = View.GONE
                    Toast.makeText(context, "User not found", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * Fetches all public repositories for the specified GitHub user.
     *
     * This method launches a coroutine to make an asynchronous API call.
     * On success, it updates the UI with the repository list.
     * On failure or if no repositories exist, it displays an appropriate error message.
     *
     * @param username The GitHub username whose repositories to fetch
     */
    private fun getRepositories(username: String) {
        GlobalScope.launch {
            val response = viewModel.getRepos(username)
            // Check if response is successful and contains data
            if (response != null && response.isSuccessful) {
                val repos = response.body()
                if (repos != null && repos.isNotEmpty()) {
                    // Repositories found, update UI
                    setData(repos)
                } else {
                    // User has no public repositories
                    activity?.runOnUiThread {
                        loading_animation.visibility = View.GONE
                        Toast.makeText(context, "No repos found", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                // API call failed
                activity?.runOnUiThread {
                    loading_animation.visibility = View.GONE
                    Toast.makeText(context, "No repos found", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * Updates the UI with the list of repositories.
     *
     * This method:
     * - Hides error and loading states
     * - Configures RecyclerView with LinearLayoutManager
     * - Sets up the adapter with repository data and click listener
     * - Makes the RecyclerView visible
     *
     * Must be called on the main UI thread.
     *
     * @param repos List of repositories to display
     */
    private fun setData(repos: List<Repo>) {
        activity?.runOnUiThread {
            error_message.visibility = View.GONE
            loading_animation.visibility = View.GONE
            recycler_view.layoutManager = LinearLayoutManager(context)
            recycler_view.adapter = RepoAdapter(repos, this)
            recycler_view.visibility = View.VISIBLE
        }
    }

    /**
     * Handles repository selection by navigating to the ResultFragment.
     *
     * This method is called when a user taps on a repository in the list
     * (via the InteractionListener interface). It creates navigation arguments
     * and navigates to the ResultFragment to display pull requests.
     *
     * @param repo The name of the selected repository
     */
    override fun openResult(repo: String) {
        // Prepare navigation arguments
        val args = Bundle()
        args.putString("username", username.text.toString())
        args.putString("repo_name", repo)

        // Navigate to ResultFragment with type-safe navigation
        NavHostFragment.findNavController(this).navigate(R.id.resultFragment, args)
    }
}
