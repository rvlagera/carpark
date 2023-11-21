package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.SnapshotDto
import dev.themobileapps.cp3.core.enums.SnapshotType
import dev.themobileapps.cp3.core.model.RetailSnapshot
import dev.themobileapps.cp3.core.repository.RetailSnapshotRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.springframework.stereotype.Service
import java.io.File

@Service
class SnapshotService(
    private val retailTransactionService: RetailTransactionService,
    private val retailSnapshotService: RetailSnapshotService, private val retailSnapshotRepository: RetailSnapshotRepository
) {

    fun takeSnapshotsAndSave(request: SnapshotDto) {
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
                    requestId = request.requestId,
                    snapshotNo = 1,
                    curlCommand = request.curlCommand,
                    snapshotImageFolder = request.snapshotImageFolder,
                    cameraType = request.ipCameraType1,
                    ipAddress = request.ipCameraAddress1,
                    username = request.ipCameraUsername1,
                    password = request.ipCameraPassword1
                )
            )

            println("IP Camera 1 Command: ${cmd.joinToString(separator = " ")}")
            val result = issueCommand(cmd)
            if (result) {
                // wait a second before reading
                delay(1000)
                val file = File("${request.snapshotImageFolder}/${request.requestId}1.jpg")
                if (file.exists()) {
                    val imageContent = file.readBytes()

                    val transaction = retailTransactionService.getRetailTransaction(request.requestId)
                    if (transaction != null) {
                        // create RetailSnapshot if not existing
                        if (transaction.snapshot == null) {
                            val retailSnapshot = retailSnapshotService.save(RetailSnapshot())
                            transaction.snapshot = retailSnapshot
                            retailTransactionService.save(transaction)
                        }
                        // save image
                        val retailSnapshot = retailSnapshotService.getRetailSnapshot(transaction.snapshot!!.id)
                        if (retailSnapshot != null) {
                            if (request.snapshotType == SnapshotType.Entry) {
                                retailSnapshot.entryImage1 = imageContent
                                retailSnapshotService.save(retailSnapshot)
                            } else if (request.snapshotType == SnapshotType.Exit) {
                                retailSnapshot.exitImage1 = imageContent
                                retailSnapshotService.save(retailSnapshot)
                            }
                        }
                    }
                }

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
                    requestId = request.requestId,
                    snapshotNo = 2,
                    curlCommand = request.curlCommand,
                    snapshotImageFolder = request.snapshotImageFolder,
                    cameraType = request.ipCameraType2,
                    ipAddress = request.ipCameraAddress2,
                    username = request.ipCameraUsername2,
                    password = request.ipCameraPassword2
                )
            )

            println("IP Camera 2 Command: ${cmd.joinToString(separator = " ")}")
            val result = issueCommand(cmd.toList())
            if (result) {
                // wait a second before reading
                delay(1000)
                val file = File("${request.snapshotImageFolder}/${request.requestId}2.jpg")
                if (file.exists()) {
                    val imageContent = file.readBytes()

                    val transaction = retailTransactionService.getRetailTransaction(request.requestId)
                    if (transaction != null) {
                        // create RetailSnapshot if not existing
                        if (transaction.snapshot == null) {
                            val retailSnapshot = retailSnapshotService.save(RetailSnapshot())
                            transaction.snapshot = retailSnapshot
                            retailTransactionService.save(transaction)
                        }
                        // save image
                        val retailSnapshot = retailSnapshotService.getRetailSnapshot(transaction.snapshot!!.id)
                        if (retailSnapshot != null) {
                            if (request.snapshotType == SnapshotType.Entry) {
                                retailSnapshot.entryImage2 = imageContent
                                retailSnapshotService.save(retailSnapshot)
                            } else if (request.snapshotType == SnapshotType.Exit) {
                                retailSnapshot.exitImage2 = imageContent
                                retailSnapshotService.save(retailSnapshot)
                            }
                        }
                    }
                }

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
            cmd.add("${request.snapshotImageFolder}/${request.requestId}${request.snapshotNo}.jpg")

        } else if (request.cameraType == "Rover") {
            cmd.add(request.curlCommand)
            cmd.add("--digest")
            cmd.add("http://${request.ipAddress}" +
                    "/webcapture.jpg?command=snap&channel=0" +
                    "&user=${request.username}" +
                    "&password=${request.password}")
            cmd.add("--output")
            cmd.add("${request.snapshotImageFolder}/${request.requestId}${request.snapshotNo}.jpg")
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
    val snapshotNo: Int,
    val curlCommand: String,
    val snapshotImageFolder: String,
    val cameraType:String,
    val ipAddress: String,
    val username: String,
    val password: String
)
