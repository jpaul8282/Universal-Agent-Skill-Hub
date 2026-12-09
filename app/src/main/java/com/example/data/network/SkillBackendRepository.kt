package com.example.data.network

import android.util.Log
import com.example.data.model.RepoBackendDetails
import com.example.data.model.RepoFetchState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val TAG = "SkillBackendRepository"

class SkillBackendRepository {

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "SupersonicBotAndroid/1.0")
                    .build()
                chain.proceed(req)
            }
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val gitHubApi: GitHubRepoApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GitHubRepoApi::class.java)
    }

    suspend fun fetchRepositoryDetails(
        repoPath: String,
        includeManifest: Boolean = false
    ): RepoBackendDetails = withContext(Dispatchers.IO) {
        val parsed = parseOwnerRepo(repoPath)
            ?: return@withContext RepoBackendDetails(
                repoPath = repoPath,
                fullName = repoPath,
                fetchState = RepoFetchState.OFFLINE
            )
        val (owner, initialRepo) = parsed
        try {
            var resolvedRepo = initialRepo
            var response = gitHubApi.getRepository(owner, resolvedRepo)
            if (response.code() == 404 && resolvedRepo.endsWith("-Gri")) {
                val altRepo = "${resolvedRepo}d"
                val altResponse = gitHubApi.getRepository(owner, altRepo)
                if (altResponse.isSuccessful) {
                    resolvedRepo = altRepo
                    response = altResponse
                }
            }
            if (!response.isSuccessful) {
                val state = if (response.code() == 403 || response.code() == 429) {
                    RepoFetchState.RATE_LIMITED
                } else {
                    RepoFetchState.OFFLINE
                }
                return@withContext RepoBackendDetails(
                    repoPath = repoPath,
                    fullName = "$owner/$resolvedRepo",
                    htmlUrl = "https://github.com/$owner/$resolvedRepo",
                    fetchState = state
                )
            }

            val dto = response.body()
            val branch = dto?.defaultBranch?.takeIf { it.isNotBlank() } ?: "main"
            val manifest = if (includeManifest) {
                fetchRemoteManifestExcerpt(owner, resolvedRepo, branch)
            } else {
                ""
            }

            RepoBackendDetails(
                repoPath = repoPath,
                fullName = dto?.fullName ?: "$owner/$resolvedRepo",
                description = dto?.description.orEmpty(),
                starsCount = dto?.stargazersCount ?: 0,
                forksCount = dto?.forksCount ?: 0,
                openIssuesCount = dto?.openIssuesCount ?: 0,
                defaultBranch = branch,
                language = dto?.language.orEmpty(),
                pushedAt = dto?.pushedAt?.take(10).orEmpty(),
                topics = dto?.topics.orEmpty().take(6),
                htmlUrl = dto?.htmlUrl ?: "https://github.com/$owner/$initialRepo",
                remoteManifestPreview = manifest,
                fetchState = RepoFetchState.LIVE
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch repository details for $repoPath", e)
            RepoBackendDetails(
                repoPath = repoPath,
                fullName = "$owner/$initialRepo",
                htmlUrl = "https://github.com/$owner/$initialRepo",
                fetchState = RepoFetchState.OFFLINE
            )
        }
    }

    suspend fun fetchRemoteManifestExcerpt(
        owner: String,
        repo: String,
        branch: String
    ): String = withContext(Dispatchers.IO) {
        val candidateFiles = listOf("SKILL.md", "AGENTS.md", "README.md")
        for (file in candidateFiles) {
            try {
                val rawUrl = "https://raw.githubusercontent.com/$owner/$repo/$branch/$file"
                val resp = gitHubApi.fetchRawFile(rawUrl)
                if (resp.isSuccessful) {
                    val text = resp.body()?.string()?.trim().orEmpty()
                    if (text.isNotEmpty()) {
                        val preview = text.take(1100)
                        return@withContext "[$file @ $branch]\n$preview"
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Try next manifest candidate
            }
        }
        ""
    }

    companion object {
        fun parseOwnerRepo(repoPath: String): Pair<String, String>? {
            val cleaned = repoPath.trim()
                .removePrefix("https://")
                .removePrefix("http://")
                .removePrefix("github.com/")
                .removeSuffix(".git")
                .trim('/')
            val segments = cleaned.split('/').filter { it.isNotBlank() }
            if (segments.size < 2) return null
            return segments[0] to segments[1]
        }

        fun formatCompactCount(count: Int): String = when {
            count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000.0)
            count >= 1_000 -> String.format(Locale.US, "%.1fK", count / 1_000.0)
            else -> count.toString()
        }
    }
}
