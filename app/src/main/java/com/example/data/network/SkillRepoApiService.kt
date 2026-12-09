package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Url

@JsonClass(generateAdapter = true)
data class GitHubRepoDto(
    @Json(name = "full_name") val fullName: String?,
    @Json(name = "description") val description: String?,
    @Json(name = "stargazers_count") val stargazersCount: Int?,
    @Json(name = "forks_count") val forksCount: Int?,
    @Json(name = "open_issues_count") val openIssuesCount: Int?,
    @Json(name = "default_branch") val defaultBranch: String?,
    @Json(name = "language") val language: String?,
    @Json(name = "pushed_at") val pushedAt: String?,
    @Json(name = "topics") val topics: List<String>?,
    @Json(name = "html_url") val htmlUrl: String?
)

interface GitHubRepoApi {
    @GET("repos/{owner}/{repo}")
    suspend fun getRepository(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<GitHubRepoDto>

    @GET
    suspend fun fetchRawFile(@Url rawUrl: String): Response<ResponseBody>
}
