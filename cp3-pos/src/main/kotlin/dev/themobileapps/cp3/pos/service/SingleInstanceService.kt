package dev.themobileapps.cp3.pos.service

import java.io.IOException
import java.net.ServerSocket

class SingleInstanceService private constructor() {

    companion object {
        private var instance: SingleInstanceService? = null
        private var serverSocket: ServerSocket? = null
        private const val SINGLE_INSTANCE_PORT = 12345

        @Synchronized
        fun getInstance(): SingleInstanceService? {
            if (instance == null) {
                try {
                    serverSocket = ServerSocket(SINGLE_INSTANCE_PORT)
                    instance = SingleInstanceService()
                } catch (e: IOException) {
                    serverSocket = null
                    instance = null
                }
            }
            return instance
        }
    }

}