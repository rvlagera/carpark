package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.SnapshotDto
import org.springframework.stereotype.Service

@Service
class SnapshotService {

    fun getSnapshots(terminalCode: String, request: SnapshotDto) {

        if (request.ipCameraType1.isNotBlank() &&
            request.ipCameraAddress1.isNotBlank() &&
            request.ipCameraUsername1.isNotBlank() &&
            request.ipCameraPassword1.isNotBlank()) {

            val cmd = getCommand(
                curlCommand = request.curlCommand,
                snapshotFolder = request.snapshotFolder,
                requestId = request.requestId,
                type = request.ipCameraType1,
                address = request.ipCameraAddress1,
                username = request.ipCameraUsername1,
                password = request.ipCameraPassword1
            )

            println("IP Camera 1 Command: ${cmd.joinToString(separator = " ")}")
            val result = issueCommand(cmd)
            if (!result) println("Failed to take snapshot image 1")
        }

        if (request.dualCamera) {
            if (request.ipCameraType2.isNotBlank() &&
                request.ipCameraAddress2.isNotBlank() &&
                request.ipCameraUsername2.isNotBlank() &&
                request.ipCameraPassword2.isNotBlank()) {

                val cmd = getCommand(
                    curlCommand = request.curlCommand,
                    snapshotFolder = request.snapshotFolder,
                    requestId = request.requestId,
                    type = request.ipCameraType2,
                    address = request.ipCameraAddress2,
                    username = request.ipCameraUsername2,
                    password = request.ipCameraPassword2
                )

                println("IP Camera 2 Command: ${cmd.joinToString(separator = " ")}")
                val result = issueCommand(cmd.toList())
                if (!result) println("Failed to take snapshot image 2")
            }
        }

    }

    private fun getCommand(curlCommand: String, snapshotFolder: String, requestId: Int, type: String, address: String, username: String, password: String): List<String> {
        val cmd = mutableListOf<String>()

        if (type == "Samsung") {
            cmd.add(curlCommand)
            cmd.add("--digest")
            cmd.add("-u")
            cmd.add("$username:$password")
            cmd.add("http://${address}/cgi-bin/video.cgi?msubmenu=jpg")
            cmd.add("--output")
            cmd.add("${snapshotFolder}/${requestId}.jpg")

        } else if (type == "Rover") {
            cmd.add(curlCommand)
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
            .start()
            .waitFor()
        if (exitCode == 0) {
            result = true
        }

        return result
    }
}