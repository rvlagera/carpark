package dev.themobileapps.cp3.action

import dev.themobileapps.cp3.utility.Common
import java.io.File
import java.io.IOException
import javax.servlet.annotation.WebServlet
import javax.servlet.http.HttpServlet
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse

/**
 * Downloads a report from the generated reports folder.
 *
 * OpenXava's sign in filter does not cover this address, so the servlet checks the session itself.
 */
@WebServlet("/DownloadGeneratedFile")
class DownloadGeneratedFile(
    private val reportFolder: File = File(Common.getReportSavePath())
) : HttpServlet() {

    override fun doGet(request: HttpServletRequest, response: HttpServletResponse) {
        if (!isSignedIn(request)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED)
            return
        }

        val file = findReport(request.getParameter("filename"))
        if (file == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND)
            return
        }

        response.setContentLengthLong(file.length())
        response.setHeader("Content-Disposition", "attachment; filename=\"" + file.name + "\"")
        file.inputStream().use { it.copyTo(response.outputStream) }
    }

    private fun isSignedIn(request: HttpServletRequest): Boolean {
        val user = request.getSession(false)?.getAttribute("naviox.user") as? String
        return !user.isNullOrBlank()
    }

    /** Only files directly inside the reports folder are returned, whatever the name contains. */
    private fun findReport(filename: String?): File? {
        if (filename.isNullOrBlank()) return null

        return try {
            val file = File(reportFolder, filename.replace("""\s""".toRegex(), "_")).canonicalFile
            file.takeIf { it.isFile && it.parentFile == reportFolder.canonicalFile }
        } catch (e: IOException) {
            null
        }
    }

}
