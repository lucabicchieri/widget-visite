package com.lucabicchieri.widgetvisite

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/** Visite di oggi di un sito: 24 valori orari (ora locale) e pagina più vista. */
data class SiteStats(val hours: IntArray, val topPage: String) {
    val total: Int get() = hours.sum()
}

object Cloudflare {

    private const val QUERY = """
query (${'$'}account: string!, ${'$'}site: string!, ${'$'}start: Time!, ${'$'}end: Time!) {
  viewer {
    accounts(filter: { accountTag: ${'$'}account }) {
      hours: rumPageloadEventsAdaptiveGroups(
        limit: 100
        filter: { siteTag: ${'$'}site, datetime_geq: ${'$'}start, datetime_lt: ${'$'}end }
        orderBy: [datetimeHour_ASC]
      ) {
        sum { visits }
        dimensions { datetimeHour }
      }
      pages: rumPageloadEventsAdaptiveGroups(
        limit: 1
        filter: { siteTag: ${'$'}site, datetime_geq: ${'$'}start, datetime_lt: ${'$'}end }
        orderBy: [count_DESC]
      ) {
        count
        dimensions { requestPath }
      }
    }
  }
}"""

    fun fetchToday(token: String, account: String, site: String): SiteStats {
        val zone = ZoneId.systemDefault()
        val startOfDay = ZonedDateTime.now(zone).toLocalDate().atStartOfDay(zone)
        val start = startOfDay.toInstant()
        val end = startOfDay.plusDays(1).toInstant()

        val body = JSONObject()
            .put("query", QUERY)
            .put(
                "variables", JSONObject()
                    .put("account", account)
                    .put("site", site)
                    .put("start", start.toString())
                    .put("end", end.toString())
            )

        val conn = URL("https://api.cloudflare.com/client/v4/graphql").openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.connectTimeout = 15000
        conn.readTimeout = 20000
        conn.doOutput = true
        conn.setRequestProperty("Authorization", "Bearer $token")
        conn.setRequestProperty("Content-Type", "application/json")
        conn.outputStream.use { it.write(body.toString().toByteArray()) }

        val code = conn.responseCode
        val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
            ?.bufferedReader()?.use { it.readText() } ?: ""
        if (code !in 200..299) throw RuntimeException("HTTP $code")

        val json = JSONObject(text)
        val errors = json.optJSONArray("errors")
        if (errors != null && errors.length() > 0) {
            throw RuntimeException(errors.getJSONObject(0).optString("message", "Errore Cloudflare"))
        }
        val accounts = json.getJSONObject("data").getJSONObject("viewer").getJSONArray("accounts")
        if (accounts.length() == 0) throw RuntimeException("Account non trovato")
        val acc = accounts.getJSONObject(0)

        val hours = IntArray(24)
        val hourRows = acc.getJSONArray("hours")
        for (i in 0 until hourRows.length()) {
            val row = hourRows.getJSONObject(i)
            val instant = Instant.parse(row.getJSONObject("dimensions").getString("datetimeHour"))
            val h = instant.atZone(zone).hour
            hours[h] += row.getJSONObject("sum").optInt("visits", 0)
        }

        val pages = acc.getJSONArray("pages")
        val top = if (pages.length() > 0)
            pages.getJSONObject(0).getJSONObject("dimensions").optString("requestPath", "")
        else ""

        return SiteStats(hours, top)
    }
}
