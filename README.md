# Failing Android tests in Gradle 9.10: every variant runs, one link to the results

This small Android build shows three changes coming in Gradle 9.10.

- **The build keeps going after failing tests** ([gradle/gradle#39963](https://github.com/gradle/gradle/pull/39963)).
  Before, the first failing test task stopped the build, so the tests of other modules and other variants never ran.
  Now Gradle runs them all, fails at the end, and reports every failure.
- **One link to one page with every result** ([gradle/gradle#40043](https://github.com/gradle/gradle/pull/40043)).
  Before, each failed task printed a link to its own report.
  Now the build prints a single link, to a summary page with a row for each test task, each linking to its full report.
- **Custom tabs in the test report** ([gradle/gradle#39834](https://github.com/gradle/gradle/pull/39834)).
  A plugin can add its own tabs to the page of each test, for example to show the images of a failed screenshot test.
  This works for the report of each test task, and for a `TestReport` task that combines the results of several test tasks into one report.

On Android, `./gradlew test` runs a unit test task for every module and every variant.
With these changes, one run tells you which variants fail and which pass, on one page.

![The summary page: testFreeDebugUnitTest passed, testPaidDebugUnitTest failed](screenshots/aggregate-all.png)

## The build

It uses the Android Gradle Plugin 9.5.2 with its defaults.
The tests use JUnit Jupiter 6 on the JUnit Platform, set up with `testOptions.unitTests.all { it.useJUnitPlatform() }`.

| Module | What it is | Unit test tasks |
| --- | --- | --- |
| `app` | An application with two flavors, `free` and `paid` | `testFreeDebugUnitTest`, `testPaidDebugUnitTest` |
| `feature` | An Android library | `testDebugUnitTest` |
| `core` | A Kotlin JVM library | `test` |

It has two bugs.

- **Only the `paid` flavor is broken.** `app` limits how many projects a user can create, with a limit per flavor.
  The `paid` flavor sets it to `0`, meant as "unlimited", but the code treats it as a limit, so a paid user cannot create any project.
  `ProjectsTest` runs for both flavors. It passes for `free` and fails for `paid`.
  `PlanCardTest`, a screenshot test of the card that shows the plan, fails for `paid` too: the card says "Up to 0 projects" instead of "Unlimited projects".
- **`feature` has an ordinary bug.** `Greeter` does not trim names, and `GreeterTest` fails.

AGP 9 creates unit test tasks for the debug build type only, so there is no `testReleaseUnitTest`.

`report-entries` is an included build with the plugin that adds the screenshot tab.
Gradle 9.9.3 doesn't have the API it needs, so `./before.sh` runs without it.

## Running it yourself

You need a JDK 17, which runs the Gradle wrapper and daemon, and the Android SDK with platform 36.
Set `ANDROID_HOME`, or `sdk.dir` in `local.properties`.

- `./before.sh` runs Gradle 9.9.3, the current release, through the wrapper.
- `./after.sh` runs Gradle 9.10.0-milestone-1, which contains all three changes.
  It uses a second copy of the wrapper, in `gradle/after`, and downloads the milestone on its first run.

`./record.sh` runs every scenario below from a clean state and writes the output to `recordings/`.
It keeps only the lines of the test tasks, and the outputs below leave out a few more lines.
Tasks run in parallel, so their order can vary between runs.
Both versions print a deprecation warning, which comes from AGP 9.5.2 and is unrelated to these changes.

## 1. Before: the first failure hides the broken variant

```
$ ./before.sh test

> Task :core:test

> Task :feature:testDebugUnitTest FAILED

GreeterTest > trimsName() FAILED
    org.opentest4j.AssertionFailedError at GreeterTest.kt:14

2 tests completed, 1 failed

> Task :app:testFreeDebugUnitTest

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':feature:testDebugUnitTest'.
> There were failing tests. See the report at: file:///path/to/android-test-failures-demo/feature/build/reports/tests/testDebugUnitTest/index.html

BUILD FAILED in 1s
```

The `feature` tests failed, and the build stopped.
`testFreeDebugUnitTest` was already running and passed, but `testPaidDebugUnitTest` never ran.
The developer fixes `Greeter`, runs the build again, and only then learns that the `paid` flavor is broken.
Full output: [recordings/1-before.txt](recordings/1-before.txt).

## 2. Before, with `--continue`: every failure, one link each

```
$ ./before.sh test --continue
...
FAILURE: Build completed with 2 failures.

1: Task failed with an exception.
-----------
* What went wrong:
Execution failed for task ':feature:testDebugUnitTest'.
> There were failing tests. See the report at: file:///path/to/android-test-failures-demo/feature/build/reports/tests/testDebugUnitTest/index.html

2: Task failed with an exception.
-----------
* What went wrong:
Execution failed for task ':app:testPaidDebugUnitTest'.
> There were failing tests. See the report at: file:///path/to/android-test-failures-demo/app/build/reports/tests/testPaidDebugUnitTest/index.html
```

With `--continue`, all variants ran, but each failure has its own report.
Nothing shows that `free` passed, so it is not clear that the bug is specific to `paid`.
A project with many modules and flavors can print dozens of these links.
Full output: [recordings/2-before-continue.txt](recordings/2-before-continue.txt).

## 3. After: every variant runs, and one link

```
$ ./after.sh test

> Task :core:test

> Task :feature:testDebugUnitTest FAILED

GreeterTest > trimsName() FAILED
    org.opentest4j.AssertionFailedError at GreeterTest.kt:14

2 tests completed, 1 failed

> Task :app:testFreeDebugUnitTest

> Task :app:testPaidDebugUnitTest FAILED

PlanCardTest > matchesGolden(TestReporter) FAILED
    org.opentest4j.AssertionFailedError at PlanCardTest.kt:26

ProjectsTest > canCreateFirstProject() FAILED
    org.opentest4j.AssertionFailedError at ProjectsTest.kt:9

2 tests completed, 2 failed

There were failing tests. See the report at: file:///path/to/android-test-failures-demo/build/reports/aggregate-test-results/index.html

FAILURE: Build completed with 2 failures.

1: Task failed with an exception.
-----------
* What went wrong:
Execution failed for task ':feature:testDebugUnitTest'.
> There were failing tests.

2: Task failed with an exception.
-----------
* What went wrong:
Execution failed for task ':app:testPaidDebugUnitTest'.
> There were failing tests.

BUILD FAILED in 1s
```

The same command as in scenario 1, with no extra flags.
Every variant ran, the build failed at the end with both failures, and it printed one link.
Full output: [recordings/3-after.txt](recordings/3-after.txt).

The link opens a summary of every test task in the build, with the failed ones first:

![The summary page with the Failed tab: testPaidDebugUnitTest and feature's testDebugUnitTest](screenshots/aggregate-failed.png)

The All tab, shown at the top of this page, puts the two flavors of `app` next to each other.
`testFreeDebugUnitTest` passed and `testPaidDebugUnitTest` failed, so the bug is in what `paid` does differently.

Each row links to the full report of that task:

![The report of testPaidDebugUnitTest, with PlanCardTest and ProjectsTest failed](screenshots/paid-debug-report.png)

## 4. After: stopping at the first failing test, on request

```
$ ./after.sh test --no-continue

> Task :feature:testDebugUnitTest FAILED

GreeterTest > trimsName() FAILED
    org.opentest4j.AssertionFailedError at GreeterTest.kt:14

2 tests completed, 1 failed

There were failing tests. See the report at: file:///path/to/android-test-failures-demo/build/reports/aggregate-test-results/index.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':feature:testDebugUnitTest'.
> There were failing tests.
```

To get the old behavior back, run with `--no-continue`, or set `org.gradle.continue=false` in `gradle.properties`.
The link to the summary page is still printed.
Test tasks that already started still finish, as before, so a parallel build can occasionally report a second failure.
Only failing tests and other verification failures, such as code quality violations, let the build continue.
A compilation error still stops the build, as before.
Full output: [recordings/4-after-no-continue.txt](recordings/4-after-no-continue.txt).

## 5. After: a screenshot tab in the test report

`PlanCardTest` stands in for a screenshot testing library, which would render the card and compare it to a golden image.
For `paid`, it publishes bundled expected, actual and diff images with JUnit's `TestReporter.publishFile`, and the number of pixels that differ with `publishEntry`, then fails.

The `report-entries` plugin registers a custom entry named `screenshot` on every test task:

```java
project.getTasks().withType(Test.class).configureEach(test ->
    test.getReports().getCustomHtmlReportEntries().register("screenshot", ScreenshotContributor.class)
);
```

For each test, `ScreenshotContributor` looks for the three images in what the test published, and shows them side by side, embedded in the report.
A test that published no images gets no `screenshot` tab, so it only shows up on `PlanCardTest`:

![The page of PlanCardTest in the report of testPaidDebugUnitTest, with the screenshot tab: the expected card says "Unlimited projects", the actual one "Up to 0 projects", and the diff marks the text](screenshots/paid-screenshot-tab.png)

The built-in "attachments" and "data" tabs list the same files and entry, without the side-by-side view.
The contributor is about 90 lines of Java: [ScreenshotContributor.java](report-entries/src/main/java/demo/report/ScreenshotContributor.java).

## 6. After: one combined report with the screenshot tab

The root project has a `testReport` task of type `TestReport`, which combines the results of every unit test task into one HTML report.
The `report-entries` plugin registers the same `screenshot` entry on it:

```java
project.getTasks().withType(TestReport.class).configureEach(report ->
    report.getCustomHtmlReportEntries().register("screenshot", ScreenshotContributor.class)
);
```

```
$ ./after.sh testReport

> Task :core:test

> Task :app:testFreeDebugUnitTest

> Task :feature:testDebugUnitTest FAILED

GreeterTest > trimsName() FAILED
    org.opentest4j.AssertionFailedError at GreeterTest.kt:14

2 tests completed, 1 failed

> Task :app:testPaidDebugUnitTest FAILED

PlanCardTest > matchesGolden(TestReporter) FAILED
    org.opentest4j.AssertionFailedError at PlanCardTest.kt:26

ProjectsTest > canCreateFirstProject() FAILED
    org.opentest4j.AssertionFailedError at ProjectsTest.kt:9

2 tests completed, 2 failed

> Task :testReport

There were failing tests. See the report at: file:///path/to/android-test-failures-demo/build/reports/aggregate-test-results/index.html

FAILURE: Build completed with 2 failures.
```

`testReport` runs even though two of the test tasks it reads from failed, because their failures are verification failures.
With Gradle 9.9.3, the build stops at the first failing test task, and `testReport` never runs.

The report is in `build/reports/tests/all/index.html`.
It shows each test once, with a tab for each test task that ran it, so the `free` and `paid` runs of `PlanCardTest` are on the same page.
The `paid` run has the same `screenshot` tab as in the report of `testPaidDebugUnitTest`.
Full output: [recordings/6-after-test-report.txt](recordings/6-after-test-report.txt).

## Instrumented tests

This demo covers local unit tests only, because instrumented tests need a device or an emulator.
We did not run them, but inspected the AGP 9.5.2 and 9.6.0-alpha08 code.

- `connectedDebugAndroidTest` and the Gradle Managed Device tasks fail with a verification failure, so **the build continues after them** too.
  A failing device test no longer keeps the unit tests of other modules from running.
- They write their own reports, and do not report their results to Gradle.
  So they are **not on the summary page**, and their failure still links to their own report.

They would join the summary page if AGP reported their results through Gradle's [Test Event Reporting API](https://docs.gradle.org/current/userguide/test_reporting_api.html), the way any test runner can.
With custom entries, AGP could then also add its own views of their results, like the side-by-side diff above for its screenshot tests.
