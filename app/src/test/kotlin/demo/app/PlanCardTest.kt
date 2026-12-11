package demo.app

import org.junit.jupiter.api.MediaType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestReporter
import org.junit.jupiter.api.fail
import java.nio.file.Files
import java.nio.file.StandardCopyOption

class PlanCardTest {
    // Stands in for a screenshot testing library, which would render the card and compare it to a golden image.
    // The paid flavor bundles the images of a mismatch, the free flavor bundles nothing.
    @Test
    fun matchesGolden(reporter: TestReporter) {
        if (javaClass.getResource("/plan-card/diff.png") == null) {
            return
        }
        for (name in listOf("expected.png", "actual.png", "diff.png")) {
            reporter.publishFile(name, MediaType.IMAGE_PNG) { path ->
                javaClass.getResourceAsStream("/plan-card/$name")!!.use {
                    Files.copy(it, path, StandardCopyOption.REPLACE_EXISTING)
                }
            }
        }
        reporter.publishEntry("screenshot.mismatch", "997 of 28800 pixels differ")
        fail("The plan card does not match the golden image")
    }
}
