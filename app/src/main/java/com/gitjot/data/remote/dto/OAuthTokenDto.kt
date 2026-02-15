package com.gitjot.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DeviceCodeResponse(
    @SerializedName("device_code")
    val deviceCode: String,
    @SerializedName("user_code")
    val userCode: String,
    @SerializedName("verification_uri")
    val verificationUri: String,
    @SerializedName("verification_uri_complete")
    val verificationUriComplete: String?,
    @SerializedName("expires_in")
    val expiresIn: Int,
    val interval: Int
)

data class DeviceTokenResponse(
    @SerializedName("access_token")
    val accessToken: String?,
    @SerializedName("token_type")
    val tokenType: String?,
    val scope: String?,
    val error: String?,
    @SerializedName("error_description")
    val errorDescription: String?
)
