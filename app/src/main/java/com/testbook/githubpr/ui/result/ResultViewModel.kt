package com.testbook.githubpr.ui.result

import androidx.lifecycle.ViewModel
import com.testbook.githubpr.models.Repo
import com.testbook.githubpr.models.pr.PullRequest
import com.testbook.githubpr.network.GithubService
import retrofit2.Response
import javax.inject.Inject

/**
 * ViewModel for the Result screen that handles pull request fetching and display.
 *
 * This ViewModel is responsible for:
 * - Fetching all pull requests for a specified GitHub repository
 * - Managing the business logic for the ResultFragment
 * - Providing data to the UI layer
 *
 * The ViewModel survives configuration changes (e.g., screen rotations) and
 * maintains UI-related data across the lifecycle of the ResultFragment.
 *
 * Dependencies are injected via constructor injection using Dagger 2.
 *
 * @property githubService The GitHub API service for making network requests
 * @constructor Creates a ResultViewModel with the provided GitHub service
 *
 * @see ResultFragment for the associated UI component
 * @see GithubService for API endpoint definitions
 */
class ResultViewModel
    @Inject constructor(private val githubService: GithubService): ViewModel() {

    /**
     * Fetches all pull requests for a specific GitHub repository.
     *
     * This is a suspending function that makes an asynchronous network request
     * to retrieve both open and closed pull requests for the specified repository.
     *
     * @param username The GitHub username (repository owner)
     * @param repoName The repository name
     * @return A [Response] containing a list of [PullRequest] objects if successful,
     *         or null if the request fails
     *
     * @see PullRequest for the pull request data model
     */
    suspend fun getPullRequests(username: String, repoName: String): Response<List<PullRequest>>? {
        val request = githubService.getPullRequests(username, repoName)
        return request.await()
    }

}
