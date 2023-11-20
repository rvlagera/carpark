package dev.themobileapps.cp3.core.dto

data class SnapshotDto(
    val curlCommand: String,
    val requestId: Int,
    val snapshotFolder: String,
    val ipCameraType1: String,
    val ipCameraAddress1: String,
    val ipCameraUsername1: String,
    val ipCameraPassword1: String,
    val dualCamera: Boolean = false,
    val ipCameraType2: String = "",
    val ipCameraAddress2: String = "",
    val ipCameraUsername2: String = "",
    val ipCameraPassword2: String = "",
)