package com.gitjot.data.remote.api

import com.gitjot.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface GitHubApi {
    @GET("user")
    suspend fun getCurrentUser(): Response<GitHubUserDto>
    
    @GET("user/repos")
    suspend fun getUserRepositories(
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1,
        @Query("sort") sort: String = "updated",
        @Query("affiliation") affiliation: String = "owner,collaborator"
    ): Response<List<RepositoryDto>>
    
    @GET("repos/{owner}/{repo}/contents/{path}")
    suspend fun getFileContent(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Query("ref") ref: String? = null
    ): Response<FileContentDto>
    
    @PUT("repos/{owner}/{repo}/contents/{path}")
    suspend fun createOrUpdateFile(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Body request: CommitRequest
    ): Response<CommitResponse>
    
    @GET("repos/{owner}/{repo}")
    suspend fun getRepository(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<RepositoryDto>
}
