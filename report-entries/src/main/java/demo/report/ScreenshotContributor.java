package demo.report;

import org.gradle.api.tasks.testing.TestFileAttachmentDataEvent;
import org.gradle.api.tasks.testing.TestKeyValueDataEvent;
import org.gradle.api.tasks.testing.TestMetadataEvent;
import org.gradle.api.tasks.testing.TestReportEntryContext;
import org.gradle.api.tasks.testing.TestReportEntryContribution;
import org.gradle.api.tasks.testing.TestReportEntryContributor;
import org.gradle.api.tasks.testing.TestReportEntryContributorParameters;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shows the expected, actual and diff images of a screenshot test side by side. A test opts in by publishing files
 * named expected.png, actual.png and diff.png, and optionally a "screenshot.mismatch" entry.
 */
public abstract class ScreenshotContributor implements TestReportEntryContributor<TestReportEntryContributorParameters.None> {

    private static final List<String> IMAGES = List.of("expected.png", "actual.png", "diff.png");

    private static final String STYLE = """
        <style>
          .images { display: flex; gap: 16px; flex-wrap: wrap; }
          figure { margin: 0; }
          figcaption { font-weight: bold; margin-bottom: 4px; }
          img { border: 1px solid #ccc; image-rendering: pixelated; }
        </style>
        """;

    @Override
    public TestReportEntryContribution contributionFor(TestReportEntryContext context) {
        if (context.getTestDescriptor().isComposite()) {
            return TestReportEntryContribution.empty();
        }

        Map<String, Path> images = new HashMap<>();
        String mismatch = null;
        for (TestMetadataEvent event : context.getMetadataEvents()) {
            if (event instanceof TestFileAttachmentDataEvent attachment) {
                Path fileName = attachment.getPath().getFileName();
                if (fileName != null && IMAGES.contains(fileName.toString())) {
                    images.put(fileName.toString(), attachment.getPath());
                }
            } else if (event instanceof TestKeyValueDataEvent keyValue && keyValue.getValues().containsKey("screenshot.mismatch")) {
                mismatch = keyValue.getValues().get("screenshot.mismatch");
            }
        }
        if (!images.keySet().containsAll(IMAGES)) {
            return TestReportEntryContribution.empty();
        }

        String mismatchText = mismatch;
        return TestReportEntryContribution.html(html -> {
            html.append(STYLE);
            if (mismatchText != null) {
                html.append("<p>").append(escape(mismatchText)).append("</p>");
            }
            html.append("<div class=\"images\">");
            for (String name : IMAGES) {
                html.append("<figure><figcaption>")
                    .append(escape(name.substring(0, name.length() - ".png".length())))
                    .append("</figcaption><img alt=\"")
                    .append(escape(name))
                    .append("\" src=\"data:image/png;base64,")
                    .append(base64(images.get(name)))
                    .append("\"></figure>");
            }
            html.append("</div>");
        });
    }

    private static String base64(Path path) {
        try {
            return Base64.getEncoder().encodeToString(Files.readAllBytes(path));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
