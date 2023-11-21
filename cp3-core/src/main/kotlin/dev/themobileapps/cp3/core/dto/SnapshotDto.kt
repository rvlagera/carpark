package dev.themobileapps.cp3.core.dto

data class SnapshotDto(
    val requestId: Int,
    val snapshotType: SnapshotType,
    val curlCommand: String,
    val snapshotImageFolder: String,
    val ipCameraType1: String,
    val ipCameraAddress1: String,
    val ipCameraUsername1: String,
    val ipCameraPassword1: String,
    val snapshot1Taken: Boolean = false,
    val dualCamera: Boolean = false,
    val ipCameraType2: String = "",
    val ipCameraAddress2: String = "",
    val ipCameraUsername2: String = "",
    val ipCameraPassword2: String = "",
    val snapshot2Taken: Boolean = false
)

enum class SnapshotType {
    Entry,
    Exit
}