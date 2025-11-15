package com.testbook.githubpr.network

import com.testbook.githubpr.models.Repo
import com.testbook.githubpr.models.User
import com.testbook.githubpr.models.pr.PullRequest
import kotlinx.coroutines.Deferred
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Retrofit service interface for GitHub REST API v3.
 *
 * This interface defines all API endpoints used in the application for interacting
 * with GitHub's public API. Retrofit generates the implementation at compile time.
 *
 * All methods return [Deferred] objects which can be awaited in coroutines for
 * asynchronous execution. The [Response] wrapper provides access to both the
 * response body and HTTP metadata (status codes, headers, etc.).
 *
 * Base URL: https://api.github.com/
 *
 * Authentication: Requests include an API token in headers (configured in AppModule)
 * Rate Limiting: GitHub API allows 5000 requests/hour with authentication
 *
 * @see AppModule for Retrofit configuration
 * @see <a href="https://docs.github.com/en/rest">GitHub REST API Documentation</a>
 */
interface GithubService {

    /**
     * Fetches public profile information for a GitHub user.
     *
     * Endpoint: GET /users/{username}
     *
     * @param username The GitHub username to retrieve (e.g., "torvalds", "google")
     * @return A [Deferred] that resolves to a [Response] containing the [User] object
     *
     * Example response includes: login, name, avatar_url, bio, public_repos, followers, etc.
     *
     * @see User for the complete user data model
     */
    @GET("users/{username}")
    fun getUser(@Path("username") username: String): Deferred<Response<User>>

    /**
     * Retrieves all public repositories owned by a GitHub user.
     *
     * Endpoint: GET /users/{username}/repos
     *
     * @param username The GitHub username whose repositories to fetch
     * @return A [Deferred] that resolves to a [Response] containing a list of [Repo] objects
     *
     * Note: This endpoint returns only public repositories. Private repos require
     * additional authentication scopes.
     *
     * @see Repo for the complete repository data model
     */
    @GET("users/{username}/repos")
    fun getRepos(@Path("username") username: String): Deferred<Response<List<Repo>>>

    /**
     * Fetches all pull requests (both open and closed) for a specific repository.
     *
     * Endpoint: GET /repos/{username}/{repo_name}/pulls
     *
     * @param username The repository owner's GitHub username
     * @param repo_name The name of the repository
     * @return A [Deferred] that resolves to a [Response] containing a list of [PullRequest] objects
     *
     * Default state: Returns all pull requests regardless of state (open, closed, merged)
     * Default sort: Created date, descending order
     *
     * @see PullRequest for the complete pull request data model
     */
    @GET("repos/{username}/{repo_name}/pulls")
    fun getPullRequests(@Path("username") username: String, @Path("repo_name") repo_name: String):
            Deferred<Response<List<PullRequest>>>

}