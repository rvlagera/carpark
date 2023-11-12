package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.dto.SnapshotRequestDto
import org.springframework.stereotype.Service

@Service
class SnapshotService {

    fun getSnapshots(snapshotRequest: SnapshotRequestDto, curlCmd: String = "curl") {

        if (snapshotRequest.ipCameraType1.isNotBlank() &&
            snapshotRequest.ipCameraAddress1.isNotBlank() &&
            snapshotRequest.ipCameraUsername1.isNotBlank() &&
            snapshotRequest.ipCameraPassword1.isNotBlank()) {

            val cmd = getCommand(
                curlCmd = curlCmd,
                snapshotFolder = snapshotRequest.snapshotFolder,
                requestId = snapshotRequest.requestId,
                type = snapshotRequest.ipCameraType1,
                address = snapshotRequest.ipCameraAddress1,
                username = snapshotRequest.ipCameraUsername1,
                password = snapshotRequest.ipCameraPassword1
            )

            println("IP Camera 1 Command: ${cmd.joinToString(separator = " ")}")
            val result = issueCommand(cmd)
            if (!result) println("Failed to take snapshot image 1")
        }

        if (snapshotRequest.dualCamera) {
            if (snapshotRequest.ipCameraType2.isNotBlank() &&
                snapshotRequest.ipCameraAddress2.isNotBlank() &&
                snapshotRequest.ipCameraUsername2.isNotBlank() &&
                snapshotRequest.ipCameraPassword2.isNotBlank()) {

                val cmd = getCommand(
                    curlCmd = curlCmd,
                    snapshotFolder = snapshotRequest.snapshotFolder,
                    requestId = snapshotRequest.requestId,
                    type = snapshotRequest.ipCameraType2,
                    address = snapshotRequest.ipCameraAddress2,
                    username = snapshotRequest.ipCameraUsername2,
                    password = snapshotRequest.ipCameraPassword2
                )

                println("IP Camera 2 Command: ${cmd.joinToString(separator = " ")}")
                val result = issueCommand(cmd.toList())
                if (!result) println("Failed to take snapshot image 2")
            }
        }

    }

    private fun getCommand(curlCmd: String, snapshotFolder: String, requestId: Int, type: String, address: String, username: String, password: String): List<String> {
        val cmd = mutableListOf<String>()

        if (type == "Samsung") {
            cmd.add(curlCmd)
            cmd.add("--digest")
            cmd.add("-u")
            cmd.add("$username:$password")
            cmd.add("http://${address}/cgi-bin/video.cgi?msubmenu=jpg")
            cmd.add("--output")
            cmd.add("${snapshotFolder}/${requestId}.jpg")

        } else if (type == "Rover") {
            cmd.add(curlCmd)
            cmd.add("--digest")
            cmd.add("http://${address}" +
                    "/webcapture.jpg?command=snap&channel=0" +
                    "&user=${username}" +
                    "&password=${password}")
            cmd.add("--output")
            cmd.add("${snapshotFolder}/${requestId}.jpg")
        }

        return cmd
    }

    private fun issueCommand(cmd: List<String>): Boolean {
        var result = false

        val exitCode = ProcessBuilder(cmd)
            .redirectOutput(ProcessBuilder.Redirect.INHERIT)
            .redirectOutput(ProcessBuilder.Redirect.INHERIT)
            .start()
            .waitFor()
        if (exitCode == 0) {
            result = true
        }

        return result
    }
}
