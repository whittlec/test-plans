# AGENTS.md

Guidance for AI agents that work on this repository. Follow it to keep changes
consistent with the project's existing style and conventions.

## Communication

- Write to the user in simple English. Use short sentences, common words and the
  active voice.
- Be brief and direct. Do not explain each tool call.
- Give recommendations when asked. Do not start work on suggestions until the
  user asks for it.
- Report only what you checked. State clearly what you could not check.

## Project layout

- `core` (`test-plans-core`): all generation and conversion logic. The other
  modules must stay thin and delegate to `core`.
- `cli` (`test-plans-cli`): command line wrapper around `core`.
- `maven` (`test-plans-maven-plugin`): Maven plugin wrapper around `core`.
- `report` (`test-plans-report`): renders this project's own Gherkin test files.
  It unpacks `features/**` from the test JARs and runs `test-plans:generate` at
  `verify`.

## Java and Maven

- Keep Java 8 compatibility (`maven.compiler.release` is 8). Avoid Java 9+ APIs
  and pick Java 8 compatible dependencies.
- Use the Maven wrapper (`./mvnw`). Do not require a local Maven install.
- Use an `exec` fork or subprocess for commands that may call `System.exit`.
- Keep dependency and plugin versions in parent POM properties or
  `pluginManagement`. Do not hardcode versions in multiple modules.
- Do not commit build output (`target/`), `dependency-reduced-pom.xml` or IDE
  folders such as `.openidea/`.

## Testing

- Every behaviour change gets Gherkin tests in the affected module(s). Each
  module has a `RunCucumberTest` suite, feature files under
  `src/test/resources/features`, and step definitions in the module's test
  package.
- Keep one feature file per area. Use scenarios that show the user-visible
  behaviour, with clear assertions.
- Use temporary folders for files and delete them after each scenario.
- Assert real results:
  - Read generated text files with UTF-8.
  - Check PDFs with PDFBox text extraction, not only the `%PDF-` header, when
    content matters.
  - Use a line-based check when a substring check can match inside another line
    (for example `## Extra` inside `### Extra scenario`).
  - Check that invalid operations do not create output files.
- For new CLI or plugin options, add tests in both `cli` and `maven` features,
  plus a core scenario where the behaviour lives in `core`.
- The project test JARs are attached by `maven-jar-plugin` (`test-jar`). The
  `report` module must get feature files from those test JARs, not from source
  paths.

## Product conventions

- Formats: `markdown` (`.md`), `asciidoc` (`.adoc`), `html` (`.html`) and
  `pdf` (`.pdf`). HTML and PDF are converted from Markdown or AsciiDoc via
  `sourceFormat` (default `markdown`).
- Combined output:
  - Starts with a linked `Contents` section listing every feature about.
  - Uses `feature-1`, `feature-2`, ... anchors.
  - Maven plugin title is the project `<name>`, then `<artifactId>` if the name
    is missing. An explicit `title` wins. CLI default is `Test Plan`.
  - HTML and PDF conversion must not depend on network access. Keep external
    stylesheet links and `@import` rules removed.
- Per-feature output:
  - One file per feature, named after the source feature file.
  - Title is the feature name. Do not repeat it as a section heading.
  - No table of contents or anchors.
  - `title` and `fileName` do not apply.
- Markdown writer:
  - Escape `&`, `<` and `>` in text (titles, headings, paragraphs, steps, table
    cells, contents labels). Do not escape inside fenced code blocks.
  - Use two trailing spaces for line breaks in multi-line paragraphs.
- AsciiDoc writer uses a trailing ` +` for line breaks in multi-line
  paragraphs.
- Maven plugin parameters:
  - `format` accepts one format or a comma-separated list (for example
    `markdown,pdf`) with one shared configuration. When `format` is not set,
    infer it from a known `fileName` extension (`.md`, `.adoc`, `.html`,
    `.pdf`). Reject an unknown `fileName` extension and require `format`. Use
    `markdown` when `fileName` has no extension. An explicit `format` wins.
    Per-feature output does not use `fileName`, so it uses `markdown` unless
    `format` is set.
  - Validate all formats before writing any file.
  - Keep property names under `testPlans.*` (`testPlans.skip`,
    `testPlans.perFeature`, and so on).
  - Skip work when `testPlans.skip` is true.
- CLI exit codes: `0` success, `1` processing or input error, `2` unknown
  option. Do not write PDF to standard output.
- When CLI `-f` is omitted and `-o` is a combined output file, infer the format
  from a known extension (`.md`, `.adoc`, `.html`, `.pdf`). Reject an unknown
  or missing output file extension and require `-f`. An explicit `-f` wins.
  Standard output and per-feature output use `markdown` unless `-f` is set.
- Keep output naming and option names the same across CLI and Maven plugin.
- Tag filters use `TagFilter` in `core` and Cucumber tag expressions (`and`,
  `or`, `not`, parentheses) via `io.cucumber:tag-expressions`. CLI options are
  `--include-tags` and `--exclude-tags`; Maven parameters are `includeTags` and
  `excludeTags` (`testPlans.includeTags`, `testPlans.excludeTags`). Tag names
  accept an optional `@`, a comma-separated list means `or`, feature/rule tags
  apply to their scenarios, and exclude wins over include. Invalid expressions
  fail with `Invalid tag expression`. When no feature matches, fail with
  `No features match the tag filter.`
- The CLI and Maven plugin accept comma-separated lists of formats. With
  several formats in combined output, CLI `-o` is the base path without an
  extension (a known extension is stripped). Per-feature `-o` is a directory.
  A multi-format run needs `-o`.

## Checks and commits

- Run the smallest useful check for a change. For cross-module or option
  changes, run `./mvnw verify` (or `./mvnw test` when the report is not
  affected).
- If runtime dependencies change, update `THIRD-PARTY-NOTICES.md` and run
  `./scripts/check-third-party-notices.sh`. CI runs `verify` on Java 8, 11, 17
  and 21, checks the notices and uploads the report as an artifact. CI also
  checks reproducible JARs with `./scripts/check-reproducible-builds.sh` and
  runs the CLI tests on Windows and macOS. On pushes to `main`, CI deploys the
  HTML report to GitHub Pages. The release workflow is manual
  (`workflow_dispatch`) and uses the Maven Release Plugin to update POM
  versions, commit, tag, and build the GitHub release from the tag.
- Do not weaken or skip tests to make a build pass. Fix the cause.
- Update `README.md` when user-facing options, defaults or modules change.
- Commit only when the user asks. Stage only files for the requested change.
- Use an imperative commit subject, then 1 or 2 sentences that explain why.
- Do not push unless the user asks.
