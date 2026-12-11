package demo.report;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.tasks.testing.Test;

/**
 * Adds a "screenshot" tab to the HTML report of every test task, for the tests that publish screenshots.
 */
public abstract class ScreenshotReportPlugin implements Plugin<Project> {
    @Override
    public void apply(Project project) {
        project.getTasks().withType(Test.class).configureEach(test ->
            test.getReports().getCustomHtmlReportEntries().register("screenshot", ScreenshotContributor.class)
        );
    }
}
