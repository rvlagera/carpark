package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.SnapshotDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Service

@Service
class SnapshotService {

    fun takeSnapshots(request: SnapshotDto) {
        CoroutineScope(Dispatchers.Default).launch {
            takeSnapshot1AndSave(request)
        }

        if (request.dualCamera) {
            CoroutineScope(Dispatchers.Default).launch {
                takeSnapshot2AndSave(request)
            }
        }

    }

    private suspend fun takeSnapshot1AndSave(request: SnapshotDto) {
        if (request.ipCameraType1.isNotBlank() &&
            request.ipCameraAddress1.isNotBlank() &&
            request.ipCameraUsername1.isNotBlank() &&
            request.ipCameraPassword1.isNotBlank()) {

            val cmd = getCommand(
                CommandRequest(
                    curlCommand = request.curlCommand,
                    snapshotImageFolder = request.snapshotImageFolder,
                    requestId = request.requestId,
                    cameraType = request.ipCameraType1,
                    ipAddress = request.ipCameraAddress1,
                    username = request.ipCameraUsername1,
                    password = request.ipCameraPassword1
                )
            )

            println("IP Camera 1 Command: ${cmd.joinToString(separator = " ")}")
            val result = issueCommand(cmd)
            if (result) {
                // save
            } else {
                println("Failed to take snapshot 1...")
            }
        }
    }

    private suspend fun takeSnapshot2AndSave(request: SnapshotDto) {
        if (request.ipCameraType2.isNotBlank() &&
            request.ipCameraAddress2.isNotBlank() &&
            request.ipCameraUsername2.isNotBlank() &&
            request.ipCameraPassword2.isNotBlank()) {

            val cmd = getCommand(
                CommandRequest(
                    curlCommand = request.curlCommand,
                    snapshotImageFolder = request.snapshotImageFolder,
                    requestId = request.requestId,
                    cameraType = request.ipCameraType2,
                    ipAddress = request.ipCameraAddress2,
                    username = request.ipCameraUsername2,
                    password = request.ipCameraPassword2
                )
            )

            println("IP Camera 2 Command: ${cmd.joinToString(separator = " ")}")
            val result = issueCommand(cmd.toList())
            if (result) {
                // save
            } else {
                println("Failed to take snapshot 2...")
            }
        }
    }

    private fun getCommand(request: CommandRequest): List<String> {
        val cmd = mutableListOf<String>()

        if (request.cameraType == "Samsung") {
            cmd.add(request.curlCommand)
            cmd.add("--digest")
            cmd.add("-u")
            cmd.add("${request.username}:${request.password}")
            cmd.add("http://${request.ipAddress}/cgi-bin/video.cgi?msubmenu=jpg")
            cmd.add("--output")
            cmd.add("${request.snapshotImageFolder}/${request.requestId}.jpg")

        } else if (request.cameraType == "Rover") {
            cmd.add(request.curlCommand)
            cmd.add("--digest")
            cmd.add("http://${request.ipAddress}" +
                    "/webcapture.jpg?command=snap&channel=0" +
                    "&user=${request.username}" +
                    "&password=${request.password}")
            cmd.add("--output")
            cmd.add("${request.snapshotImageFolder}/${request.requestId}.jpg")
        }

        return cmd
    }

    private fun issueCommand(cmd: List<String>): Boolean {
        var result = false

        val exitCode = ProcessBuilder(cmd)
            .redirectOutput(ProcessBuilder.Redirect.INHERIT)
            .start()
            .waitFor()
        if (exitCode == 0) {
            result = true
        }

        return result
    }
}

private data class CommandRequest(
    val requestId: Int,
    val curlCommand: String,
    val snapshotImageFolder: String,
    val cameraType:String,
    val ipAddress: String,
    val username: String,
    val password: String
)
