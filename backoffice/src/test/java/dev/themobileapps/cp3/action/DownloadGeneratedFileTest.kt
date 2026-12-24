package dev.themobileapps.cp3.action

import org.apache.catalina.startup.Tomcat
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.servlet.http.HttpServlet
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse

/** Downloads through a real Tomcat, so the address is decoded exactly as in production. */
class DownloadGeneratedFileTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val tomcat = Tomcat()
    private lateinit var secret: File

    @Before
    fun setUp() {
        val reports = temporaryFolder.newFolder("GeneratedReports")
        File(reports, "Occupancy_Report.xlsx").writeText("report content")
        File(reports, "20260701_20260731_Entry-1_BIRSalesSummaryReport.xlsx").writeText("bir content")
        File(reports, "subfolder").mkdir()
        File(reports, "subfolder/nested.txt").writeText(SECRET)
        secret = temporaryFolder.newFile("secret.txt").apply { writeText(SECRET) }
        // shares the beginning of its name with the reports folder
        temporaryFolder.newFolder("GeneratedReports2").resolve("other.txt").writeText(SECRET)

        tomcat.setBaseDir(temporaryFolder.newFolder("tomcat").path)
        tomcat.setPort(0)
        tomcat.connector.setProperty("address", "127.0.0.1")
        val context = tomcat.addContext("", temporaryFolder.root.path)
        Tomcat.addServlet(context, "download", DownloadGeneratedFile(reports))
        context.addServletMappingDecoded("/DownloadGeneratedFile", "download")
        Tomcat.addServlet(context, "signIn", SignInServlet())
        context.addServletMappingDecoded("/signIn", "signIn")
        tomcat.start()
    }

    @After
    fun tearDown() {
        tomcat.stop()
        tomcat.destroy()
    }

    @Test
    fun `signed in user downloads a generated report`() {
        val response = get("filename=Occupancy_Report.xlsx", signIn())

        assertEquals(200, response.status)
        assertEquals("report content", response.body)
        assertEquals("attachment; filename=\"Occupancy_Report.xlsx\"", response.disposition)
    }

    @Test
    fun `signed in user downloads a BIR report`() {
        val response = get("filename=20260701_20260731_Entry-1_BIRSalesSummaryReport.xlsx", signIn())

        assertEquals(200, response.status)
        assertEquals("bir content", response.body)
    }

    @Test
    fun `visitor without a session is rejected`() {
        assertEquals(401, get("filename=Occupancy_Report.xlsx").status)
    }

    @Test
    fun `visitor with a session but not signed in is rejected`() {
        assertEquals(401, get("filename=Occupancy_Report.xlsx", signIn(user = "")).status)
    }

    @Test
    fun `path given in the address is ignored`() {
        val folder = encode(secret.parent.replace("\\", "/") + "/")

        assertBlocked("path=$folder&filename=secret.txt")
    }

    @Test
    fun `files outside the reports folder are not served`() {
        val session = signIn()
        listOf(
            "../secret.txt",
            "..\\secret.txt",
            "subfolder/../../secret.txt",
            "../GeneratedReports2/other.txt",
            "subfolder/nested.txt",
            secret.path,
            secret.path.replace("\\", "/"),
            "//localhost/" + secret.path.replace(":", "$")
        ).forEach { assertBlocked("filename=" + encode(it), session) }
    }

    @Test
    fun `invalid names are reported as not found`() {
        val session = signIn()
        listOf("filename=missing.xlsx", "filename=", "", "filename=.", "filename=..", "filename=subfolder",
            "filename=a%00b", "filename=" + encode("C:secret.txt"), "filename=" + encode("a|b?.xlsx")
        ).forEach { assertBlocked(it, session) }
    }

    private fun assertBlocked(query: String, session: String = signIn()) {
        val response = get(query, session)

        assertEquals(query, 404, response.status)
        assertFalse(query, response.body.contains(SECRET))
    }

    private fun signIn(user: String = "tester"): String {
        val connection = open("/signIn?user=$user")
        assertEquals(200, connection.responseCode)
        return connection.getHeaderField("Set-Cookie").substringBefore(";")
    }

    private fun get(query: String, session: String? = null): Response {
        val connection = open("/DownloadGeneratedFile?$query")
        session?.let { connection.setRequestProperty("Cookie", it) }
        val status = connection.responseCode
        val stream = if (status < 400) connection.inputStream else connection.errorStream
        return Response(
            status,
            stream?.use { it.readBytes().toString(Charsets.UTF_8) } ?: "",
            connection.getHeaderField("Content-Disposition")
        )
    }

    private fun open(address: String) =
        URL("http://127.0.0.1:${tomcat.connector.localPort}$address").openConnection() as HttpURLConnection

    private fun encode(value: String) = URLEncoder.encode(value, "UTF-8")

    private class Response(val status: Int, val body: String, val disposition: String?)

    /** Leaves the session as OpenXava does after signing in, or without a user when it is empty. */
    private class SignInServlet : HttpServlet() {
        override fun doGet(request: HttpServletRequest, response: HttpServletResponse) {
            val user = request.getParameter("user")
            request.session.setAttribute("naviox.user", user.ifEmpty { null })
        }
    }

    private companion object {
        const val SECRET = "must not be served"
    }
}
