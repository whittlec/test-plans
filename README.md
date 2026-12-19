# Test Plans

Test Plans turns Gherkin feature files into readable test plan documents. You can write the plan as Markdown, AsciiDoc, HTML or PDF.

See a live example of the generated HTML test plan at [whittlec.github.io/test-plans](https://whittlec.github.io/test-plans/).

The project has four Maven modules:

- `core` (`test-plans-core`): reads Gherkin feature files and writes test plans. The other modules use it.
- `cli` (`test-plans-cli`): a command line tool for `core`.
- `maven` (`test-plans-maven-plugin`): a Maven plugin that runs `core` during a build.
- `report` (`test-plans-report`): renders this project's own Gherkin test files as test plans during `verify`.

## Requirements

- Java 8 or later.
- No local Maven install is needed. Use the Maven wrapper (`./mvnw` on Linux and macOS, `mvnw.cmd` on Windows).

## Build and test

```bash
./mvnw test      # runs all tests
./mvnw verify    # runs all tests and builds this project's own test plan
```

All tests use Cucumber and Gherkin feature files. Each module has its own feature files under `src/test/resources/features`. Core tests also use selected feature files from the `cucumber/gherkin` test data (tag `v26.2.0`) under `core/src/test/resources/gherkin-testdata`. See `core/src/test/resources/gherkin-testdata/README.md`.

`verify` also runs the `report` module. It collects the feature files from the three test JARs and writes this project's test plan to `report/target/test-plans/`.

Builds are reproducible. The parent POM sets `project.build.outputTimestamp`, so two clean builds produce the same JARs. To check this locally, run:

```bash
./scripts/check-reproducible-builds.sh
```

To skip the report, use:

```bash
./mvnw verify -DtestPlans.skip=true
```

## Continuous integration and releases

GitHub Actions runs `./mvnw verify` on Java 8, 11, 17 and 21 for pushes to `main` and pull requests. On Java 21, it also runs `scripts/check-third-party-notices.sh` to check that every runtime dependency is listed in `THIRD-PARTY-NOTICES.md`, and uploads the generated Markdown test plan `test-plan.md` as the `test-plan-report` artifact. Markdown renders directly in GitHub.

A separate job runs `scripts/check-reproducible-builds.sh` to compare two clean builds. Windows and macOS jobs run the CLI tests to check path handling on those systems. On pushes to `main`, the workflow also builds the HTML report and deploys it to GitHub Pages.

Dependabot checks Maven dependencies and GitHub Actions weekly. To make a release, run the Release workflow from the Actions tab with a release version such as `1.0.0` and the next development version such as `1.1-SNAPSHOT`. The workflow uses the Maven Release Plugin to update the POM versions, commit the change, create tag `v1.0.0`, and build the GitHub release from that tag with the CLI JAR and generated test plan files. Afterward, the next snapshot version is committed to `main`.

## Output formats

| Format | Extension | Notes |
| --- | --- | --- |
| `markdown` | `.md` | Native format |
| `asciidoc` | `.adoc` | Native format |
| `html` | `.html` | Converted from Markdown or AsciiDoc |
| `pdf` | `.pdf` | Converted from Markdown or AsciiDoc |

For `html` and `pdf`, you can choose the source format with `sourceFormat`. The default is `markdown`.

Markdown and AsciiDoc escape feature text so markup characters render as literal text. Code blocks and tables stay inside step lists.

### Combined output and per-feature output

By default, all feature files go into one document. The combined document starts with a linked table of contents that lists each feature.

With per-feature output, each feature file gets its own document. Each file is named after the feature file, for example `login.feature` becomes `login.md`. The feature name is the document title, and the title is not repeated as a heading. Per-feature output has no table of contents.

## Command line tool

Build the runnable JAR:

```bash
./mvnw package
```

Run it:

```bash
java -jar cli/target/test-plans-cli-1.0-SNAPSHOT.jar [options]
```

Options:

| Option | Description |
| --- | --- |
| `-i`, `--input <path>` | Feature file or directory. You can repeat it. The default is the current directory. |
| `-o`, `--output <file or dir>` | Output file. With `--per-feature`, this is the output directory. With several formats, this is the base path and the extension is added for each format. The default is standard output. |
| `-f`, `--format <format>` | `markdown`, `asciidoc`, `html` or `pdf`, or a comma-separated list. You can repeat it. If you omit it and `-o` has a known extension (`.md`, `.adoc`, `.html`, `.pdf`), the CLI uses that format. For a combined output file with an unknown extension or no extension, you must set `-f`. Standard output and per-feature output use `markdown` unless you set `-f`. |
| `-s`, `--source-format <format>` | Source for `html` or `pdf`: `markdown` or `asciidoc`. The default is `markdown`. |
| `-t`, `--title <title>` | Document title for combined output. The default is `Test Plan`. |
| `-p`, `--per-feature` | Write one file per feature into the output directory. |
| `-I`, `--include-tags <expression>` | Cucumber tag expression to include. You can repeat it. |
| `-E`, `--exclude-tags <expression>` | Cucumber tag expression to exclude. You can repeat it. |
| `-h`, `--help` | Show help. |

Long options also accept the `--option=value` form. An explicit `-f` wins over the output file extension. Per-feature output is a directory, so it uses `markdown` unless you set `-f`.

Examples:

```bash
# Markdown test plan for all features in a directory
java -jar cli/target/test-plans-cli-1.0-SNAPSHOT.jar \
  -i src/test/resources/features -o build/test-plan.md

# PDF test plan from AsciiDoc
java -jar cli/target/test-plans-cli-1.0-SNAPSHOT.jar \
  -i src/test/resources/features -f pdf -s asciidoc -o build/test-plan.pdf

# Several formats in one run: writes build/test-plan.md and build/test-plan.pdf
java -jar cli/target/test-plans-cli-1.0-SNAPSHOT.jar \
  -i src/test/resources/features -f markdown,pdf -o build/test-plan

# One Markdown file per feature
java -jar cli/target/test-plans-cli-1.0-SNAPSHOT.jar \
  -i src/test/resources/features -o build/test-plans -p
```

PDF output needs an output file (`-o`). You cannot write PDF to standard output.

## Maven plugin

Install the modules to your local repository:

```bash
./mvnw install
```

Add the plugin to the `pom.xml` of your project:

```xml
<build>
  <plugins>
    <plugin>
      <groupId>com.github.whittlec</groupId>
      <artifactId>test-plans-maven-plugin</artifactId>
      <version>1.0-SNAPSHOT</version>
      <executions>
        <execution>
          <id>test-plan</id>
          <phase>verify</phase>
          <goals>
            <goal>generate</goal>
          </goals>
          <configuration>
            <features>${project.basedir}/src/test/resources</features>
            <outputDirectory>${project.build.directory}/test-plans</outputDirectory>
            <format>markdown,asciidoc,html,pdf</format>
            <sourceFormat>asciidoc</sourceFormat>
          </configuration>
        </execution>
      </executions>
    </plugin>
  </plugins>
</build>
```

Then run:

```bash
./mvnw verify
```

Or run the goal directly:

```bash
./mvnw test-plans:generate
```

The goal is `test-plans:generate`. Its default phase is `process-test-resources`.

Parameters:

| Parameter | Property | Default | Description |
| --- | --- | --- | --- |
| `features` | `testPlans.features` | `${project.basedir}/src/test/resources` | Feature file or directory to read. |
| `outputDirectory` | `testPlans.outputDirectory` | `${project.build.directory}/test-plans` | Directory for the test plan files. |
| `fileName` | `testPlans.fileName` | `test-plan` | Base file name for combined output. A known extension can set `format` when `format` is not set. |
| `format` | `testPlans.format` | From `fileName` extension, or `markdown` if `fileName` has no extension | One format or a comma-separated list: `markdown`, `asciidoc`, `html`, `pdf`. |
| `sourceFormat` | `testPlans.sourceFormat` | `markdown` | Source format for `html` and `pdf`: `markdown` or `asciidoc`. |
| `title` | `testPlans.title` | Project name, then artifactId | Title for combined output. |
| `perFeature` | `testPlans.perFeature` | `false` | Write one file per feature instead of one combined file. |
| `includeTags` | `testPlans.includeTags` | | Cucumber tag expression to include. |
| `excludeTags` | `testPlans.excludeTags` | | Cucumber tag expression to exclude. |
| `skip` | `testPlans.skip` | `false` | Skip the generation. |

Notes:

- `format` can list several formats in one run, for example `<format>markdown,pdf</format>`. All formats use the same inputs and settings.
- If `format` is not set and `fileName` has a known extension (`.md`, `.adoc`, `.html`, `.pdf`), the plugin uses that format and writes to that file name. An unknown `fileName` extension is an error and requires an explicit `format`. A `fileName` without an extension uses `markdown`. An explicit `format` wins. Per-feature output does not use `fileName`, so it uses `markdown` unless you set `format`.
- In combined output, the title is the project `<name>`. If `<name>` is missing, it uses the `<artifactId>`. If you set `title`, that value wins.
- In per-feature output, `fileName` and `title` are not used. Each file uses the feature name as its title.
- If `format` contains an unknown value, the goal fails before it writes any file.

## Filter by tag

The CLI, the Maven plugin and `core` can include or exclude features and scenarios by Gherkin tag. Include and exclude values are Cucumber tag expressions with `and`, `or`, `not` and parentheses. Write tags with or without a leading `@`. A comma-separated list is treated as `or`.

- With an include expression, a scenario is kept only when the expression is true for its tags. Tags on a feature or rule apply to all scenarios in it.
- Scenarios that match an exclude expression are always removed, even when they also match the include expression.
- A feature or rule with no kept scenarios is left out. With per-feature output, no file is written for it.
- If an expression is invalid, generation fails with an error.
- If no feature matches the filter, generation fails with an error.

Examples:

```bash
# Include scenarios with smoke and without slow
java -jar cli/target/test-plans-cli-1.0-SNAPSHOT.jar \
  -i src/test/resources/features -I "smoke and not slow"

# Exclude the wip and slow tags (comma-separated list)
java -jar cli/target/test-plans-cli-1.0-SNAPSHOT.jar \
  -i src/test/resources/features -E wip,slow

# Include scenarios matching a grouped expression
java -jar cli/target/test-plans-cli-1.0-SNAPSHOT.jar \
  -i src/test/resources/features -I "(smoke or fast) and not slow"
```

## Core library

Add `test-plans-core` as a dependency:

```xml
<dependency>
  <groupId>com.github.whittlec</groupId>
  <artifactId>test-plans-core</artifactId>
  <version>1.0-SNAPSHOT</version>
</dependency>
```

Example:

```java
import com.github.whittlec.testplans.core.OutputFormat;
import com.github.whittlec.testplans.core.TagFilter;
import com.github.whittlec.testplans.core.TestPlanGenerator;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

List<Path> features = TestPlanGenerator.findFeatureFiles(Paths.get("src/test/resources/features"));
OutputFormat format = OutputFormat.parse("markdown");

TestPlanGenerator generator = new TestPlanGenerator();

// Return the document as text
String plan = generator.generate(features, format, "My Test Plan");

// Write one combined file
generator.write(features, format, "My Test Plan", OutputFormat.MARKDOWN,
        Paths.get("target/test-plans/test-plan.md"));

// Write one file per feature
generator.writePerFeature(features, format, OutputFormat.MARKDOWN,
        Paths.get("target/test-plans"));

// Filter by tag
TagFilter filter = TagFilter.of("smoke and not fast", "slow or wip");
String filtered = generator.generate(features, format, "My Test Plan",
        OutputFormat.MARKDOWN, filter);
```

`generateBytes(...)` returns bytes for any format, including PDF. `DocumentConverter` converts an existing Markdown or AsciiDoc document to HTML or PDF.

## License

This project is licensed under the Apache License 2.0. See `LICENSE`.

Third-party dependency notices and license information are in `THIRD-PARTY-NOTICES.md`, with license texts in `licenses/`. Built JARs include the project license and these notices under `META-INF/`.

The copied Gherkin test data under `core/src/test/resources/gherkin-testdata` stays under the MIT License. See its existing `LICENSE` file in that directory, and `core/src/test/resources/gherkin-testdata/README.md` for the source.
