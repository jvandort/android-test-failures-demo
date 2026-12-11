package demo.report;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.tasks.testing.Test;
import org.gradle.api.tasks.testing.TestReport;

/**
 * Adds a "screenshot" tab to the HTML report of every test task and every test report task, for the tests that
 * publish screenshots.
 */
public abstract class ScreenshotReportPlugin implements Plugin<Project> {
    @Override
    public void apply(Project project) {
        project.getTasks().withType(Test.class).configureEach(test ->
            test.getReports().getCustomHtmlReportEntries().register("screenshot", ScreenshotContributor.class)
        );
        project.getTasks().withType(TestReport.class).configureEach(report ->
            report.getCustomHtmlReportEntries().register("screenshot", ScreenshotContributor.class)
        );
    }
}
