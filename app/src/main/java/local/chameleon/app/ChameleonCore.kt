package local.chameleon.app

import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipInputStream

data class AccountEntry(
    val username: String,
    val href: String? = null,
    val timestamp: Long? = null,
    val followerCount: Int? = null,
) {
    val normalizedUsername: String
        get() = normalize(username)

    val profileUrl: String
        get() = if (!href.isNullOrBlank() && !href.contains("/_u/")) {
            href
        } else {
            "https://www.instagram.com/$normalizedUsername/"
        }

    companion object {
        fun normalize(raw: String): String {
            var s = raw.trim()
            if (s.startsWith("@")) s = s.substring(1)
            return s.lowercase(Locale.US)
        }

        fun deduplicated(entries: List<AccountEntry>): List<AccountEntry> {
            val map = LinkedHashMap<String, AccountEntry>()
            for (e in entries) {
                val k = e.normalizedUsername
                if (k.isNotEmpty() && !map.containsKey(k)) {
                    map[k] = e
                }
            }
            return map.values.sortedBy { it.normalizedUsername }
        }
    }
}

enum class AccountSortOrder(val label: String) {
    NAME_AZ("A–Z"),
    NAME_ZA("Z–A"),
    NEWEST("Newest"),
    OLDEST("Oldest");

    fun sort(entries: List<AccountEntry>): List<AccountEntry> = when (this) {
        NAME_AZ -> entries.sortedBy { it.normalizedUsername }
        NAME_ZA -> entries.sortedByDescending { it.normalizedUsername }
        NEWEST -> entries.sortedWith(
            compareByDescending<AccountEntry> { it.timestamp ?: Long.MIN_VALUE }
                .thenBy { it.normalizedUsername }
        )
        OLDEST -> entries.sortedWith(
            compareBy<AccountEntry> { it.timestamp ?: Long.MAX_VALUE }
                .thenBy { it.normalizedUsername }
        )
    }
}

data class Snapshot(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val createdAtMs: Long = System.currentTimeMillis(),
    val accountUsername: String? = null,
    val followers: List<AccountEntry>,
    val following: List<AccountEntry>,
    val pendingRequests: List<AccountEntry> = emptyList(),
    val closeFriends: List<AccountEntry> = emptyList(),
    val recentlyUnfollowed: List<AccountEntry> = emptyList(),
)

data class FollowerDiff(
    val followers: List<AccountEntry>,
    val following: List<AccountEntry>,
    val notFollowingBack: List<AccountEntry>,
    val fans: List<AccountEntry>,
    val mutuals: List<AccountEntry>,
    val unfollowers: List<AccountEntry>,
    val newFollowers: List<AccountEntry>,
    val pendingRequests: List<AccountEntry>,
    val closeFriends: List<AccountEntry>,
    val recentlyUnfollowed: List<AccountEntry>,
) {
    companion object {
        fun compute(current: Snapshot, previous: Snapshot? = null): FollowerDiff {
            val fMap = current.followers.associateBy { it.normalizedUsername }
            val gMap = current.following.associateBy { it.normalizedUsername }
            val fKeys = fMap.keys
            val gKeys = gMap.keys

            val notBack = (gKeys - fKeys).mapNotNull { gMap[it] }.sortedBy { it.normalizedUsername }
            val fans = (fKeys - gKeys).mapNotNull { fMap[it] }.sortedBy { it.normalizedUsername }
            val mutuals = (fKeys intersect gKeys).mapNotNull { fMap[it] }.sortedBy { it.normalizedUsername }

            val unfollowers: List<AccountEntry>
            val newFollowers: List<AccountEntry>
            if (previous != null) {
                val pMap = previous.followers.associateBy { it.normalizedUsername }
                val pKeys = pMap.keys
                unfollowers = (pKeys - fKeys).mapNotNull { pMap[it] }.sortedBy { it.normalizedUsername }
                newFollowers = (fKeys - pKeys).mapNotNull { fMap[it] }.sortedBy { it.normalizedUsername }
            } else {
                unfollowers = emptyList()
                newFollowers = emptyList()
            }

            return FollowerDiff(
                followers = AccountEntry.deduplicated(current.followers),
                following = AccountEntry.deduplicated(current.following),
                notFollowingBack = notBack,
                fans = fans,
                mutuals = mutuals,
                unfollowers = unfollowers,
                newFollowers = newFollowers,
                pendingRequests = AccountEntry.deduplicated(current.pendingRequests),
                closeFriends = AccountEntry.deduplicated(current.closeFriends),
                recentlyUnfollowed = AccountEntry.deduplicated(current.recentlyUnfollowed),
            )
        }
    }
}

data class ImportedDataset(
    val followers: List<AccountEntry> = emptyList(),
    val following: List<AccountEntry> = emptyList(),
    val pendingRequests: List<AccountEntry> = emptyList(),
    val closeFriends: List<AccountEntry> = emptyList(),
    val recentlyUnfollowed: List<AccountEntry> = emptyList(),
    val accountUsername: String? = null,
)

object InstagramImporter {
    fun parseInstagramJson(jsonText: String): List<AccountEntry> {
        val trimmed = jsonText.trim()
        if (trimmed.isEmpty()) return emptyList()

        val arr: JSONArray = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val obj = JSONObject(trimmed)
                when {
                    obj.has("relationships_following") -> obj.getJSONArray("relationships_following")
                    obj.has("relationships_followers") -> obj.getJSONArray("relationships_followers")
                    else -> {
                        var found: JSONArray? = null
                        val keys = obj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = obj.opt(k)
                            if (v is JSONArray) {
                                found = v
                                break
                            }
                        }
                        found ?: throw IllegalArgumentException("Unsupported Instagram JSON format")
                    }
                }
            }
            else -> throw IllegalArgumentException("Unsupported Instagram JSON format")
        }

        val entries = mutableListOf<AccountEntry>()
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val title = item.optString("title", "").trim()
            val listData = item.optJSONArray("string_list_data")
            if (listData != null && listData.length() > 0) {
                for (j in 0 until listData.length()) {
                    val entry = listData.optJSONObject(j) ?: continue
                    val value = entry.optString("value", "").trim()
                    val href = entry.optString("href", "").takeIf { it.isNotEmpty() }
                    val ts = if (entry.has("timestamp") && !entry.isNull("timestamp")) {
                        entry.optLong("timestamp")
                    } else null
                    val username = when {
                        value.isNotEmpty() -> value
                        title.isNotEmpty() -> title
                        else -> extractUsernameFromHref(href)
                    }
                    if (username.isNotEmpty()) {
                        entries.add(AccountEntry(username = username, href = href, timestamp = ts))
                    }
                }
            } else if (title.isNotEmpty()) {
                entries.add(AccountEntry(username = title))
            }
        }
        return AccountEntry.deduplicated(entries)
    }

    fun parsePlainText(text: String): List<AccountEntry> {
        val entries = mutableListOf<AccountEntry>()
        for (line in text.lines()) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            val firstCol = trimmed.split(",", limit = 2).first().trim().trim('"', '\'', ' ')
            if (firstCol.equals("username", ignoreCase = true)) continue
            if (firstCol.isNotEmpty()) entries.add(AccountEntry(username = firstCol))
        }
        return AccountEntry.deduplicated(entries)
    }

    fun parsePersonalInformation(jsonText: String): String? {
        return try {
            val root = JSONObject(jsonText)
            val users = root.optJSONArray("profile_user") ?: return null
            val first = users.optJSONObject(0) ?: return null
            val map = first.optJSONObject("string_map_data") ?: return null
            val userObj = map.optJSONObject("Username") ?: return null
            userObj.optString("value", "").trim().takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
    }

    fun extractUsernameFromExportName(name: String): String? {
        if (!name.lowercase(Locale.US).startsWith("instagram-")) return null
        val rest = name.substring("instagram-".length)
        val match = Regex("""-\d{4}-\d{2}-\d{2}""").find(rest) ?: return null
        val user = rest.substring(0, match.range.first).trim()
        return user.takeIf { it.isNotEmpty() }
    }

    fun importZipBytes(zipBytes: ByteArray, archiveName: String? = null): ImportedDataset {
        val followers = mutableListOf<AccountEntry>()
        val following = mutableListOf<AccountEntry>()
        val pending = mutableListOf<AccountEntry>()
        val closeFriends = mutableListOf<AccountEntry>()
        val recentlyUnfollowed = mutableListOf<AccountEntry>()
        var accountUsername: String? = null
        var matchedAny = false

        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && entry.name.lowercase(Locale.US).endsWith(".json")) {
                    val fileName = entry.name.substringAfterLast('/').lowercase(Locale.US)
                    val content = readZipEntryText(zis)
                    when {
                        fileName.startsWith("followers") && !fileName.contains("unfollowed") && !fileName.contains("pending") -> {
                            followers.addAll(parseInstagramJson(content))
                            matchedAny = true
                        }
                        fileName == "following.json" || (fileName.startsWith("following_") && !fileName.contains("hashtags")) -> {
                            following.addAll(parseInstagramJson(content))
                            matchedAny = true
                        }
                        fileName.startsWith("pending_follow_requests") -> {
                            runCatching { pending.addAll(parseInstagramJson(content)) }
                            matchedAny = true
                        }
                        fileName.startsWith("close_friends") -> {
                            runCatching { closeFriends.addAll(parseInstagramJson(content)) }
                            matchedAny = true
                        }
                        fileName.startsWith("recently_unfollowed") -> {
                            runCatching { recentlyUnfollowed.addAll(parseInstagramJson(content)) }
                            matchedAny = true
                        }
                        fileName == "personal_information.json" -> {
                            if (accountUsername == null) accountUsername = parsePersonalInformation(content)
                        }
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        if (!matchedAny) {
            throw IllegalArgumentException("No followers or following JSON files found in ZIP.")
        }
        if (accountUsername == null && archiveName != null) {
            accountUsername = extractUsernameFromExportName(archiveName)
        }

        return ImportedDataset(
            followers = AccountEntry.deduplicated(followers),
            following = AccountEntry.deduplicated(following),
            pendingRequests = AccountEntry.deduplicated(pending),
            closeFriends = AccountEntry.deduplicated(closeFriends),
            recentlyUnfollowed = AccountEntry.deduplicated(recentlyUnfollowed),
            accountUsername = accountUsername,
        )
    }

    private fun readZipEntryText(zis: ZipInputStream): String {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        while (true) {
            val n = zis.read(buf)
            if (n <= 0) break
            out.write(buf, 0, n)
        }
        return out.toString("UTF-8")
    }

    private fun extractUsernameFromHref(href: String?): String {
        if (href.isNullOrBlank()) return ""
        val path = href.substringAfter("instagram.com/", "").trim('/')
        val parts = path.split('/').filter { it.isNotEmpty() }
        return if (parts.firstOrNull() == "_u" && parts.size >= 2) parts[1] else parts.lastOrNull() ?: ""
    }
}

object ListExporter {
    fun toCsv(entries: List<AccountEntry>): String {
        val sb = StringBuilder("username,profile_url,timestamp\n")
        for (e in entries) {
            val ts = e.timestamp?.toString() ?: ""
            sb.append("${csvEscape(e.username)},${csvEscape(e.profileUrl)},$ts\n")
        }
        return sb.toString()
    }

    fun toTxt(entries: List<AccountEntry>): String {
        if (entries.isEmpty()) return ""
        return entries.joinToString("\n") { it.username } + "\n"
    }

    private fun csvEscape(value: String): String {
        return if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"${value.replace("\"", "\"\"")}\""
        } else value
    }
}

data class AccountProfileState(
    val doneUsernames: Set<String> = emptySet(),
    val whitelistedUsernames: Set<String> = emptySet(),
    val deactivatedUsernames: Set<String> = emptySet(),
)

class LocalDataStore(private val baseDir: File) {
    private val snapshotsFile = File(baseDir, "snapshots.json")
    private val statesFile = File(baseDir, "account_states.json")

    fun loadSnapshots(): List<Snapshot> {
        if (!snapshotsFile.exists()) return emptyList()
        return try {
            val arr = JSONArray(snapshotsFile.readText())
            (0 until arr.length()).mapNotNull { idx ->
                val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                Snapshot(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    label = o.optString("label", ""),
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
                    accountUsername = o.optString("accountUsername", "").takeIf { it.isNotEmpty() },
                    followers = decodeEntries(o.optJSONArray("followers")),
                    following = decodeEntries(o.optJSONArray("following")),
                    pendingRequests = decodeEntries(o.optJSONArray("pendingRequests")),
                    closeFriends = decodeEntries(o.optJSONArray("closeFriends")),
                    recentlyUnfollowed = decodeEntries(o.optJSONArray("recentlyUnfollowed")),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveSnapshots(list: List<Snapshot>) {
        baseDir.mkdirs()
        val arr = JSONArray()
        for (s in list) {
            val o = JSONObject()
            o.put("id", s.id)
            o.put("label", s.label)
            o.put("createdAtMs", s.createdAtMs)
            if (s.accountUsername != null) o.put("accountUsername", s.accountUsername)
            o.put("followers", encodeEntries(s.followers))
            o.put("following", encodeEntries(s.following))
            o.put("pendingRequests", encodeEntries(s.pendingRequests))
            o.put("closeFriends", encodeEntries(s.closeFriends))
            o.put("recentlyUnfollowed", encodeEntries(s.recentlyUnfollowed))
            arr.put(o)
        }
        snapshotsFile.writeText(arr.toString())
    }

    fun loadAccountStates(): MutableMap<String, AccountProfileState> {
        val result = mutableMapOf<String, AccountProfileState>()
        if (!statesFile.exists()) return result
        return try {
            val root = JSONObject(statesFile.readText())
            val keys = root.keys()
            while (keys.hasNext()) {
                val acct = keys.next()
                val o = root.optJSONObject(acct) ?: continue
                result[acct] = AccountProfileState(
                    doneUsernames = decodeStringSet(o.optJSONArray("done")),
                    whitelistedUsernames = decodeStringSet(o.optJSONArray("whitelist")),
                    deactivatedUsernames = decodeStringSet(o.optJSONArray("deactivated")),
                )
            }
            result
        } catch (_: Exception) {
            result
        }
    }

    fun saveAccountStates(states: Map<String, AccountProfileState>) {
        baseDir.mkdirs()
        val root = JSONObject()
        for ((acct, st) in states) {
            val o = JSONObject()
            o.put("done", JSONArray(st.doneUsernames.sorted()))
            o.put("whitelist", JSONArray(st.whitelistedUsernames.sorted()))
            o.put("deactivated", JSONArray(st.deactivatedUsernames.sorted()))
            root.put(acct, o)
        }
        statesFile.writeText(root.toString())
    }

    private fun encodeEntries(list: List<AccountEntry>): JSONArray {
        val arr = JSONArray()
        for (e in list) {
            val o = JSONObject()
            o.put("u", e.username)
            if (e.href != null) o.put("h", e.href)
            if (e.timestamp != null) o.put("t", e.timestamp)
            arr.put(o)
        }
        return arr
    }

    private fun decodeEntries(arr: JSONArray?): List<AccountEntry> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val u = o.optString("u", "")
            if (u.isEmpty()) return@mapNotNull null
            AccountEntry(
                username = u,
                href = o.optString("h", "").takeIf { it.isNotEmpty() },
                timestamp = if (o.has("t")) o.optLong("t") else null,
            )
        }
    }

    private fun decodeStringSet(arr: JSONArray?): Set<String> {
        if (arr == null) return emptySet()
        val set = mutableSetOf<String>()
        for (i in 0 until arr.length()) {
            val v = arr.optString(i, "")
            if (v.isNotEmpty()) set.add(v)
        }
        return set
    }
}

fun formatTimestampShort(epochSeconds: Long?): String {
    if (epochSeconds == null || epochSeconds <= 0L) return ""
    return SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(epochSeconds * 1000L))
}

data class PaceStatus(
    val perMinute: Int,
    val perTenMinutes: Int,
    val isTooFast: Boolean,
    val warningMessage: String?,
)

object PaceTracker {
    private const val ONE_MIN_MS = 60_000L
    private const val TEN_MIN_MS = 600_000L
    const val WARN_PER_MINUTE = 5
    const val WARN_PER_TEN_MINUTES = 15

    fun record(timestamps: List<Long>, nowMs: Long): List<Long> =
        (timestamps + nowMs).filter { nowMs - it <= TEN_MIN_MS }

    fun evaluate(timestamps: List<Long>, nowMs: Long): PaceStatus {
        val recent10 = timestamps.count { nowMs - it in 0..TEN_MIN_MS }
        val recent1 = timestamps.count { nowMs - it in 0..ONE_MIN_MS }
        val tooFast = recent1 >= WARN_PER_MINUTE || recent10 >= WARN_PER_TEN_MINUTES
        val message = when {
            recent1 >= WARN_PER_MINUTE ->
                "Going fast ($recent1 in the last min). Pause 1–2 min so Instagram doesn't block you."
            recent10 >= WARN_PER_TEN_MINUTES ->
                "High pace ($recent10 in 10 min). Slow down to avoid \"Try again later\" on Instagram."
            else -> null
        }
        return PaceStatus(
            perMinute = recent1,
            perTenMinutes = recent10,
            isTooFast = tooFast,
            warningMessage = message,
        )
    }
}

data class AppUpdateInfo(
    val versionName: String,
    val downloadUrl: String,
    val notes: String = "",
)

object AppUpdateChecker {
    /**
     * Parses a GitHub Releases latest response:
     * https://api.github.com/repos/<owner>/<repo>/releases/latest
     * Returns AppUpdateInfo only when remote tag is newer than currentVersionName.
     */
    fun parseGitHubRelease(jsonText: String, currentVersionName: String): AppUpdateInfo? {
        val obj = JSONObject(jsonText)
        val tag = obj.optString("tag_name", "").trim()
        if (tag.isEmpty() || !isNewerVersion(tag, currentVersionName)) return null

        val assets = obj.optJSONArray("assets")
        var apkUrl = ""
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val url = asset.optString("browser_download_url", "")
                if (url.lowercase(Locale.US).endsWith(".apk")) {
                    apkUrl = url
                    break
                }
            }
        }
        val fallbackUrl = obj.optString("html_url", "")
        val downloadUrl = apkUrl.ifEmpty { fallbackUrl }
        if (downloadUrl.isEmpty()) return null

        return AppUpdateInfo(
            versionName = tag.removePrefix("v").removePrefix("V"),
            downloadUrl = downloadUrl,
            notes = obj.optString("body", "").trim().take(220),
        )
    }

    fun parseGitHubReleaseRedirect(locationUrl: String, repo: String, currentVersionName: String): AppUpdateInfo? {
        val tag = locationUrl.trim().substringAfter("/releases/tag/", "").substringBefore('?').substringBefore('/').trim()
        if (tag.isEmpty() || !isNewerVersion(tag, currentVersionName)) return null
        val cleanRepo = repo.trim().removePrefix("https://github.com/").trim('/')
        return AppUpdateInfo(
            versionName = tag.removePrefix("v").removePrefix("V"),
            downloadUrl = "https://github.com/$cleanRepo/releases/download/$tag/Chameleon.apk",
            notes = "Tap Update to download inside the app.",
        )
    }

    fun isNewerVersion(remote: String, current: String): Boolean {
        val rParts = parseVersionParts(remote)
        val cParts = parseVersionParts(current)
        if (rParts.isEmpty()) return false
        val len = maxOf(rParts.size, cParts.size)
        for (i in 0 until len) {
            val r = rParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    private fun parseVersionParts(raw: String): List<Int> =
        raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .split('.')
            .mapNotNull { it.trim().toIntOrNull() }
}
