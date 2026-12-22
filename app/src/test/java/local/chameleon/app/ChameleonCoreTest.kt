package local.chameleon.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChameleonCoreTest {
    @Test
    fun parseAndDiffFollowersAndFollowing() {
        val followersJson = """
            [
              {"string_list_data": [{"value": "Alice", "href": "https://www.instagram.com/alice", "timestamp": 1700000001}]},
              {"string_list_data": [{"value": "fan_user", "timestamp": 1700000002}]}
            ]
        """.trimIndent()
        val followingJson = """
            {
              "relationships_following": [
                {"title": "alice", "string_list_data": [{"href": "https://www.instagram.com/_u/alice", "timestamp": 1700000003}]},
                {"title": "not_back", "string_list_data": [{"href": "https://www.instagram.com/_u/not_back", "timestamp": 1700000004}]}
              ]
            }
        """.trimIndent()

        val followers = InstagramImporter.parseInstagramJson(followersJson)
        val following = InstagramImporter.parseInstagramJson(followingJson)
        val diff = FollowerDiff.compute(Snapshot(label = "Now", followers = followers, following = following))

        assertEquals(listOf("not_back"), diff.notFollowingBack.map { it.normalizedUsername })
        assertEquals(listOf("alice"), diff.mutuals.map { it.normalizedUsername })
        assertEquals(listOf("fan_user"), diff.fans.map { it.normalizedUsername })
        assertEquals("https://www.instagram.com/not_back/", diff.notFollowingBack.first().profileUrl)
        assertTrue(ListExporter.toTxt(diff.notFollowingBack).contains("not_back"))
    }

    @Test
    fun paceTrackerWarnsWhenTooFastWithoutBlocking() {
        val base = 1_000_000L
        var ts = emptyList<Long>()
        for (i in 0 until 4) ts = PaceTracker.record(ts, base + i * 5_000L)
        assertEquals(false, PaceTracker.evaluate(ts, base + 20_000L).isTooFast)

        ts = PaceTracker.record(ts, base + 21_000L)
        val fast = PaceTracker.evaluate(ts, base + 22_000L)
        assertEquals(5, fast.perMinute)
        assertTrue(fast.isTooFast)
        assertTrue(fast.warningMessage!!.contains("last min"))

        val cooled = PaceTracker.evaluate(ts, base + 90_000L)
        assertEquals(0, cooled.perMinute)
        assertEquals(false, cooled.isTooFast)
    }

    @Test
    fun appUpdateCheckerParsesNewerGitHubRelease() {
        val json = """
            {
              "tag_name": "v1.1",
              "html_url": "https://github.com/acme/chameleon/releases/tag/v1.1",
              "body": "Bug fixes and faster list",
              "assets": [
                {"browser_download_url": "https://github.com/acme/chameleon/releases/download/v1.1/Chameleon.apk"}
              ]
            }
        """.trimIndent()
        val update = AppUpdateChecker.parseGitHubRelease(json, "1.0")
        assertEquals("1.1", update?.versionName)
        assertTrue(update!!.downloadUrl.endsWith("Chameleon.apk"))
        assertEquals(null, AppUpdateChecker.parseGitHubRelease(json, "1.1"))
        assertTrue(AppUpdateChecker.isNewerVersion("v1.10", "1.2"))

        val redirect = AppUpdateChecker.parseGitHubReleaseRedirect(
            "https://github.com/acecraigeeee/ChameleonAndroid/releases/tag/v1.5",
            "acecraigeeee/ChameleonAndroid",
            "1.4",
        )
        assertEquals("1.5", redirect?.versionName)
        assertEquals(
            "https://github.com/acecraigeeee/ChameleonAndroid/releases/download/v1.5/Chameleon.apk",
            redirect?.downloadUrl,
        )
        assertEquals(
            null,
            AppUpdateChecker.parseGitHubReleaseRedirect(
                "https://github.com/acecraigeeee/ChameleonAndroid/releases/tag/v1.4",
                "acecraigeeee/ChameleonAndroid",
                "1.4",
            ),
        )
    }
}
