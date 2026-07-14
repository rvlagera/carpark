package dev.themobileapps.cp3.action

import java.io.File
import java.io.FileInputStream
import java.nio.file.Paths
import javax.servlet.annotation.WebServlet
import javax.servlet.http.HttpServlet
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse
import kotlin.ByteArray

private const val BUFFER_SIZE = 4096

@WebServlet("/DownloadGeneratedFile")
class DownloadGeneratedFile : HttpServlet() {

    override fun doGet(request: HttpServletRequest, response: HttpServletResponse) {
        val path = request.getParameter("path")
        val filename = request.getParameter("filename")
            .replace("""\s""".toRegex(), "_")
        val pathFileName = Paths.get(path + filename).toString()
        val file = File(pathFileName)

        val inputStream = FileInputStream(file)
        val outputStream = response.outputStream

        response.setContentLength(file.length().toInt())
        response.setHeader("Content-Disposition", "attachment; filename=\"" + file.name + "\"")

        val buffer = ByteArray(BUFFER_SIZE)
        var bytesRead: Int
        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
            outputStream.write(buffer, 0, bytesRead)
        }

        inputStream.close()
        outputStream.close()
    }

//    @Throws(ServletException::class, IOException::class)
//    override fun doGet(request: HttpServletRequest, response: HttpServletResponse) {
//        println(">>>>>>>>>>>>>>>>>>DownloadGeneratedFile<<<<<<<<<<<<<<<<<<<<<")
//        val path = request.getParameter("path")
//        val filename = request.getParameter("filename").replace("\\s".toRegex(), "_").replace(" ".toRegex(), "_")
//        val file = File(Paths.get(path, filename).toString())
//        response.setHeader("Content-Length", (file.length()).toString())
//        response.contentType = "application/vnd.openxml"
//        response.setHeader(
//            "Content-Disposition",
//            "attachment;filename=$filename"
//        )
//        val `in` = FileInputStream(file)
//        val out = response.outputStream
//        val buffer = ByteArray(BUFFER_SIZE)
//        var bytesRead = 0
//        // Copy binary content to output stream
//        while (`in`.read(buffer, 0, BUFFER_SIZE).also { bytesRead = it } != -1) {
//            out.write(buffer, 0, bytesRead)
//        }
//        `in`.close()
//        out.flush()
//        out.close()
//    }

}