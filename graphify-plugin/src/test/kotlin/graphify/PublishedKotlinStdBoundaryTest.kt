package graphify

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File
import kotlin.text.Charsets.UTF_8

/**
 * Publication guard for issue #5 (rollout): `graphify-plugin` used to publish
 * `kotlin-stdlib-jdk8:2.5.0`, which made a Gradle 9.9.4 + Kotlin 2.4.21
 * `build.gradle.kts` consumer fail at plugin load. The stdlib is provided by
 * the Gradle runtime, so it must stay `compileOnly` and never be published.
 */
class PublishedKotlinStdBoundaryTest {
    private val build = File(System.getProperty("user.dir")).resolve("build.gradle.kts").readText(UTF_8)

    @Test
    fun `the Kotlin stdlib is compileOnly, never published`() {
        assertTrue(
            build.contains("compileOnly(kotlin(\"stdlib-jdk8\"))"),
            "kotlin-stdlib-jdk8 must stay compileOnly (issue #5)",
        )
        assertFalse(
            Regex("""\b(implementation|api)\(kotlin\("stdlib""").containsMatchIn(build),
            "kotlin-stdlib must never be published (a Kotlin consumer pins its own line)",
        )
    }
}
