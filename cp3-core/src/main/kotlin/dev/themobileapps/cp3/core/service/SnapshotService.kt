package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.SnapshotDto
import dev.themobileapps.cp3.core.enums.SnapshotType
import dev.themobileapps.cp3.core.model.RetailSnapshot
import dev.themobileapps.cp3.core.model.RetailTransaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.springframework.stereotype.Service
import java.io.File

@Service
class SnapshotService(
    private val retailTransactionService: RetailTransactionService,
    private val retailSnapshotService: RetailSnapshotService
) {

    class SaveSnapshot(
        val transaction: RetailTransaction,
        val snapshotType: SnapshotType,
        val snapshotNo: Int,
        val imageContent: ByteArray
    )

    val channel = Channel<SaveSnapshot>()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            saveSnapshot()
        }
    }

    fun takeSnapshotsAndSave(request: SnapshotDto) {
        val transaction = retailTransactionService.getRetailTransaction(request.requestId)
        if (transaction != null) {
            CoroutineScope(Dispatchers.IO).launch {
                takeSnapshot1AndSave(request, transaction)
            }

            if (request.dualCamera) {
                CoroutineScope(Dispatchers.IO).launch {
                    takeSnapshot2AndSave(request, transaction)
                }
            }
        }

    }

    private suspend fun takeSnapshot1AndSave(request: SnapshotDto, transaction: RetailTransaction) {
        if (request.ipCameraType1.isNotBlank() &&
            request.ipCameraAddress1.isNotBlank() &&
            request.ipCameraUsername1.isNotBlank() &&
            request.ipCameraPassword1.isNotBlank()) {

            val cmd = getCommand(
                CommandRequest(
                    requestId = request.requestId,
                    snapshotType = request.snapshotType,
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
            println("Snapshot result 1: $result")
            if (result) {
                // wait 0.5 sec. before reading
                delay(500)
                val file = File("${request.snapshotImageFolder}/${request.requestId}-1-${request.snapshotType}.jpg")
                if (file.exists()) {
                    println("Snapshot 1 file (${file}) found...")
                    val imageContent = file.readBytes()

                    // save image
                    channel.send(
                        SaveSnapshot(
                            transaction = transaction,
                            snapshotType = request.snapshotType,
                            snapshotNo = 1,
                            imageContent = imageContent
                        )
                    )
                }

            } else {
                println("Failed to take snapshot 1...")
            }
        }
    }

    private suspend fun takeSnapshot2AndSave(request: SnapshotDto, transaction: RetailTransaction) {
        if (request.ipCameraType2.isNotBlank() &&
            request.ipCameraAddress2.isNotBlank() &&
            request.ipCameraUsername2.isNotBlank() &&
            request.ipCameraPassword2.isNotBlank()) {

            val cmd = getCommand(
                CommandRequest(
                    requestId = request.requestId,
                    snapshotType = request.snapshotType,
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
            println("Snapshot result 2: $result")
            if (result) {
                // wait 0.5 sec. before reading
                delay(500)
                val file = File("${request.snapshotImageFolder}/${request.requestId}-2-${request.snapshotType}.jpg")
                if (file.exists()) {
                    println("Snapshot 2 file (${file}) found...")
                    val imageContent = file.readBytes()

                    // save image
                    channel.send(
                        SaveSnapshot(
                            transaction = transaction,
                            snapshotType = request.snapshotType,
                            snapshotNo = 2,
                            imageContent = imageContent
                        )
                    )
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
            cmd.add("${request.snapshotImageFolder}/${request.requestId}-${request.snapshotNo}-${request.snapshotType}.jpg")

        } else if (request.cameraType == "Rover") {
            cmd.add(request.curlCommand)
            cmd.add("--digest")
            cmd.add("http://${request.ipAddress}" +
                    "/webcapture.jpg?command=snap&channel=0" +
                    "&user=${request.username}" +
                    "&password=${request.password}")
            cmd.add("--output")
            cmd.add("${request.snapshotImageFolder}/${request.requestId}-${request.snapshotNo}-${request.snapshotType}.jpg")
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

    suspend fun saveSnapshot() {
        for (saveSnapshot in channel) {
            // create RetailSnapshot if not existing
            if (saveSnapshot.transaction.snapshot == null) {
                val retailSnapshot = retailSnapshotService.save(RetailSnapshot())
                saveSnapshot.transaction.snapshot = retailSnapshot
                retailTransactionService.save(saveSnapshot.transaction)
            }
            val snapshot = retailSnapshotService.getRetailSnapshot(saveSnapshot.transaction.snapshot!!.id!!)
            if (snapshot != null) {
                println("${saveSnapshot.snapshotType} - ${saveSnapshot.snapshotNo}")
                if (saveSnapshot.snapshotType == SnapshotType.Entry) {
                    if (saveSnapshot.snapshotNo == 1) {
                        snapshot.entryImage1 = saveSnapshot.imageContent
                    } else if (saveSnapshot.snapshotNo == 2) {
                        snapshot.entryImage2 = saveSnapshot.imageContent
                    }
                } else if (saveSnapshot.snapshotType == SnapshotType.Exit) {
                    if (saveSnapshot.snapshotNo == 1) {
                        snapshot.exitImage1 = saveSnapshot.imageContent
                    } else if (saveSnapshot.snapshotNo == 2) {
                        snapshot.exitImage2 = saveSnapshot.imageContent
                    }
                }
                retailSnapshotService.save(snapshot)
            }
        }
    }
}

private data class CommandRequest(
    val requestId: Int,
    val snapshotType: SnapshotType,
    val snapshotNo: Int,
    val curlCommand: String,
    val snapshotImageFolder: String,
    val cameraType:String,
    val ipAddress: String,
    val username: String,
    val password: String
)

