package com.testbook.githubpr.ui.input

import androidx.lifecycle.ViewModel
import com.testbook.githubpr.models.Repo
import com.testbook.githubpr.models.User
import com.testbook.githubpr.network.GithubService
import retrofit2.Response
import javax.inject.Inject

/**
 * ViewModel for the Input screen that handles user search and repository listing.
 *
 * This ViewModel is responsible for:
 * - Fetching GitHub user information by username
 * - Retrieving all public repositories for a user
 * - Managing the business logic for the InputFragment
 *
 * The ViewModel survives configuration changes (e.g., screen rotations) and
 * maintains UI-related data across the lifecycle of the InputFragment.
 *
 * Dependencies are injected via constructor injection using Dagger 2.
 *
 * @property githubService The GitHub API service for making network requests
 * @constructor Creates an InputViewModel with the provided GitHub service
 *
 * @see InputFragment for the associated UI component
 * @see GithubService for API endpoint definitions
 */
class InputViewModel
@Inject constructor(private val githubService: GithubService) : ViewModel() {

    /**
     * Fetches user information from the GitHub API.
     *
     * This is a suspending function that makes an asynchronous network request
     * to retrieve user profile data for the specified username.
     *
     * @param username The GitHub username to search for (e.g., "torvalds", "google")
     * @return A [Response] containing the [User] object if successful, or null if the request fails
     *
     * @see User for the user data model
     */
    suspend fun getUser(username: String): Response<User>? {
        val request = githubService.getUser(username)
        return request.await()
    }

    /**
     * Fetches all public repositories for a GitHub user.
     *
     * This is a suspending function that makes an asynchronous network request
     * to retrieve the complete list of public repositories owned by the specified user.
     *
     * @param username The GitHub username whose repositories to fetch
     * @return A [Response] containing a list of [Repo] objects if successful, or null if the request fails
     *
     * @see Repo for the repository data model
     */
    suspend fun getRepos(username: String): Response<List<Repo>>? {
        val request = githubService.getRepos(username)
        return request.await()
    }
}
