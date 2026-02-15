package com.gitjot.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FileContentDto(
    @SerializedName("name") val name: String,
    @SerializedName("path") val path: String,
    @SerializedName("sha") val sha: String,
    @SerializedName("size") val size: Int,
    @SerializedName("content") val content: String?,
    @SerializedName("encoding") val encoding: String?
)

data class CommitRequest(
    @SerializedName("message") val message: String,
    @SerializedName("content") val content: String,
    @SerializedName("branch") val branch: String? = null,
    @SerializedName("sha") val sha: String? = null
)

data class CommitResponse(
    @SerializedName("content") val content: FileContentDto,
    @SerializedName("commit") val commit: CommitInfo
)

data class CommitInfo(
    @SerializedName("sha") val sha: String,
    @SerializedName("message") val message: String
)
