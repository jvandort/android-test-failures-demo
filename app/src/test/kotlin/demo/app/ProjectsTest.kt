package demo.app

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ProjectsTest {
    @Test
    fun canCreateFirstProject() {
        assertTrue(Projects.canCreate(existing = 0), "A new user must be able to create a project")
    }
}
