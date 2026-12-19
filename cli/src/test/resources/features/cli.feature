Feature: Generate test plans from the command line
  As a user
  I want to run the test plan generator from the command line
  So that I can create test plan documents from my feature files

  Background:
    Given a temporary working directory with feature file "login.feature" containing:
      """
      @feature-tag
      Feature: Login
        Scenario: Valid login
          Given the system is running
      """

  Scenario: Write a Markdown test plan to standard output by default
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
    Then the exit code is 0
    And standard output starts with "# Test Plan"
    And standard output contains "## Contents"
    And standard output contains "* [Login](#feature-1)"
    And standard output contains "## Login"
    And standard output contains "* **Given** the system is running"

  Scenario: Write an AsciiDoc test plan to a file
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -o | ${tmp}/out/plan.adoc |
    Then the exit code is 0
    And the file "${tmp}/out/plan.adoc" contains "= Test Plan"
    And the file "${tmp}/out/plan.adoc" contains "== Contents"
    And the file "${tmp}/out/plan.adoc" contains "* <<feature-1,Login>>"
    And the file "${tmp}/out/plan.adoc" contains "== Login"
    And the file "${tmp}/out/plan.adoc" contains "* *Given* the system is running"

  Scenario: Reject an unknown output file extension
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -o | ${tmp}/plan.txt |
    Then the exit code is 1
    And standard error contains "Specify a format"
    And the file "${tmp}/plan.txt" does not exist

  Scenario: Reject an output file without an extension
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -o | ${tmp}/plan |
    Then the exit code is 1
    And standard error contains "Specify a format"
    And the file "${tmp}/plan" does not exist

  Scenario: Prefer an explicit format over the output file extension
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -o | ${tmp}/plan.adoc |
      | -f | markdown |
    Then the exit code is 0
    And the file "${tmp}/plan.adoc" starts with "# Test Plan"
    And the file "${tmp}/plan.adoc" contains "## Login"

  Scenario: Do not infer format from a per-feature output directory
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -o | ${tmp}/plans.adoc |
      | --per-feature | |
    Then the exit code is 0
    And the file "${tmp}/plans.adoc/login.md" starts with "# Login"

  Scenario: Include backgrounds and rules in an AsciiDoc test plan
    Given a feature file "rules.feature" containing:
      """
      Feature: Rules and backgrounds
        Background:
          Given the system is ready

        Rule: First rule
          Background:
            Given the rule is ready

          Scenario: Rule scenario
            When the rule runs
            Then the rule passes
      """
    When I run the CLI with arguments:
      | -i | ${tmp}/rules.feature |
      | -f | asciidoc |
    Then the exit code is 0
    And standard output contains "== Rules and backgrounds"
    And standard output contains "=== Background"
    And standard output contains "=== Rule: First rule"
    And standard output contains "==== Background"
    And standard output contains "==== Rule scenario"
    And standard output contains "* *Given* the system is ready"
    And standard output contains "* *Given* the rule is ready"
    And standard output contains "* *When* the rule runs"

  Scenario: Include backgrounds and rules in a Markdown test plan
    Given a feature file "rules.feature" containing:
      """
      Feature: Rules and backgrounds
        Background:
          Given the system is ready

        Rule: First rule
          Background:
            Given the rule is ready

          Scenario: Rule scenario
            When the rule runs
            Then the rule passes
      """
    When I run the CLI with arguments:
      | -i | ${tmp}/rules.feature |
    Then the exit code is 0
    And standard output contains "## Rules and backgrounds"
    And standard output contains "### Background"
    And standard output contains "### Rule: First rule"
    And standard output contains "#### Background"
    And standard output contains "#### Rule scenario"
    And standard output contains "* **Given** the system is ready"
    And standard output contains "* **Given** the rule is ready"
    And standard output contains "* **When** the rule runs"

  Scenario: Use long options with equals signs
    When I run the CLI with arguments:
      | --input=${tmp}/login.feature |
      | --output=${tmp}/plan.adoc |
      | --format=asciidoc |
    Then the exit code is 0
    And the file "${tmp}/plan.adoc" contains "= Test Plan"
    And the file "${tmp}/plan.adoc" contains "== Login"

  Scenario: Use a custom document title
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -t | Release Test Plan |
    Then the exit code is 0
    And standard output starts with "# Release Test Plan"

  Scenario: Read all feature files from a directory
    Given a feature file "extra.feature" containing:
      """
      Feature: Extra
        Scenario: Extra scenario
          Given an extra step
      """
    When I run the CLI with arguments:
      | -i | ${tmp} |
    Then the exit code is 0
    And standard output contains "* [Extra](#feature-1)"
    And standard output contains "* [Login](#feature-2)"
    And standard output contains "## Login"
    And standard output contains "## Extra"

  Scenario: Read feature files from multiple inputs
    Given a feature file "extra.feature" containing:
      """
      Feature: Extra
        Scenario: Extra scenario
          Given an extra step
      """
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -i | ${tmp}/extra.feature |
    Then the exit code is 0
    And standard output contains "* [Login](#feature-1)"
    And standard output contains "* [Extra](#feature-2)"
    And standard output contains "## Login"
    And standard output contains "## Extra"

  Scenario: Write one Markdown test plan file per feature
    Given a feature file "extra.feature" containing:
      """
      Feature: Extra
        Scenario: Extra scenario
          Given an extra step
      """
    When I run the CLI with arguments:
      | -i | ${tmp} |
      | -o | ${tmp}/plans |
      | -f | markdown |
      | --per-feature | |
    Then the exit code is 0
    And the file "${tmp}/plans/login.md" starts with "# Login"
    And the file "${tmp}/plans/login.md" does not contain the line "## Contents"
    And the file "${tmp}/plans/login.md" does not contain "<a id="
    And the file "${tmp}/plans/login.md" does not contain the line "## Login"
    And the file "${tmp}/plans/login.md" contains "### Valid login"
    And the file "${tmp}/plans/login.md" does not contain "Extra"
    And the file "${tmp}/plans/extra.md" starts with "# Extra"
    And the file "${tmp}/plans/extra.md" does not contain the line "## Extra"
    And the file "${tmp}/plans/extra.md" does not contain "Login"

  Scenario: Write one HTML test plan file per feature from AsciiDoc
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -o | ${tmp}/plans |
      | -f | html |
      | -s | asciidoc |
      | -p | |
    Then the exit code is 0
    And the file "${tmp}/plans/login.html" starts with "<!DOCTYPE html>"
    And the file "${tmp}/plans/login.html" contains "<h1>Login</h1>"
    And the file "${tmp}/plans/login.html" does not contain "<h2"
    And the file "${tmp}/plans/login.html" does not contain "Login</h2>"
    And the file "${tmp}/plans/login.html" contains "Valid login"

  Scenario: Reject per-feature output without an output directory
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | --per-feature | |
    Then the exit code is 1
    And standard error contains "Per-feature output requires an output directory"

  Scenario: Show help
    When I run the CLI with arguments:
      | --help |
    Then the exit code is 0
    And standard output contains "Usage: test-plan"
    And standard output contains "Options:"

  Scenario: Reject an unknown option
    When I run the CLI with arguments:
      | --unknown |
    Then the exit code is 2
    And standard error contains "Unknown option"

  Scenario: Reject a missing option value
    When I run the CLI with arguments:
      | -i |
    Then the exit code is 1
    And standard error contains "Missing value"

  Scenario: Reject an unknown output format
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -f | xml |
    Then the exit code is 1
    And standard error contains "Unknown format"

  Scenario: Reject a missing input path
    When I run the CLI with arguments:
      | -i | ${tmp}/missing.feature |
    Then the exit code is 1
    And standard error contains "Input does not exist"

  Scenario: Report a directory without feature files
    Given an empty directory "empty"
    When I run the CLI with arguments:
      | -i | ${tmp}/empty |
    Then the exit code is 1
    And standard error contains "No .feature files found"

  Scenario: Report invalid Gherkin
    Given a feature file "broken.feature" containing:
      """
      Featur: Broken
      """
    When I run the CLI with arguments:
      | -i | ${tmp}/broken.feature |
    Then the exit code is 1
    And standard error contains "Invalid Gherkin"

  Scenario: Do not write an output file when the input is invalid
    Given a feature file "broken.feature" containing:
      """
      Featur: Broken
      """
    When I run the CLI with arguments:
      | -i | ${tmp}/broken.feature |
      | -o | ${tmp}/plan.md |
    Then the exit code is 1
    And standard error contains "Invalid Gherkin"
    And the file "${tmp}/plan.md" does not exist

  Scenario: Write an HTML test plan from Markdown to a file
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -o | ${tmp}/plan.html |
    Then the exit code is 0
    And the file "${tmp}/plan.html" starts with "<!DOCTYPE html>"
    And the file "${tmp}/plan.html" contains "<h1>Test Plan</h1>"
    And the file "${tmp}/plan.html" contains "<h2>Contents</h2>"
    And the file "${tmp}/plan.html" contains "href=\"#feature-1\""
    And the file "${tmp}/plan.html" contains "<h2>Login</h2>"
    And the file "${tmp}/plan.html" contains "<strong>Given</strong> the system is running"

  Scenario: Write an HTML test plan from AsciiDoc to standard output
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -f | html |
      | -s | asciidoc |
    Then the exit code is 0
    And standard output starts with "<!DOCTYPE html>"
    And standard output contains "<h1>Test Plan</h1>"
    And standard output contains "Contents"
    And standard output contains "href=\"#feature-1\""
    And standard output contains "Login</h2>"

  Scenario: Write a PDF test plan from Markdown to a file
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -o | ${tmp}/plan.pdf |
    Then the exit code is 0
    And the file "${tmp}/plan.pdf" starts with "%PDF-"
    And the PDF file "${tmp}/plan.pdf" contains text "Test Plan"
    And the PDF file "${tmp}/plan.pdf" contains text "Contents"
    And the PDF file "${tmp}/plan.pdf" contains text "Login"
    And the PDF file "${tmp}/plan.pdf" contains text "Given the system is running"

  Scenario: Write a PDF test plan from AsciiDoc to a file
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -o | ${tmp}/plan.pdf |
      | -f | pdf |
      | --source-format | asciidoc |
    Then the exit code is 0
    And the file "${tmp}/plan.pdf" starts with "%PDF-"
    And the PDF file "${tmp}/plan.pdf" contains text "Test Plan"
    And the PDF file "${tmp}/plan.pdf" contains text "Login"

  Scenario: Reject PDF output without an output file
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -f | pdf |
    Then the exit code is 1
    And standard error contains "PDF output requires an output file"

  Scenario: Reject a source format that is not markup
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -f | html |
      | -s | html |
    Then the exit code is 1
    And standard error contains "Source format must be markdown or asciidoc"

  Scenario: Include scenarios by tag
    Given a feature file "tags.feature" containing:
      """
      Feature: Tagged
        @smoke
        Scenario: Smoke scenario
          Given smoke step

        @slow
        Scenario: Slow scenario
          Given slow step
      """
    When I run the CLI with arguments:
      | -i | ${tmp}/tags.feature |
      | --include-tags | smoke |
    Then the exit code is 0
    And standard output contains "### Smoke scenario"
    And standard output does not contain "Slow scenario"

  Scenario: Exclude scenarios by tag
    Given a feature file "tags.feature" containing:
      """
      Feature: Tagged
        @smoke
        Scenario: Smoke scenario
          Given smoke step

        @slow
        Scenario: Slow scenario
          Given slow step
      """
    When I run the CLI with arguments:
      | -i | ${tmp}/tags.feature |
      | --exclude-tags | @slow |
    Then the exit code is 0
    And standard output contains "### Smoke scenario"
    And standard output does not contain "Slow scenario"

  Scenario: Fail when no feature matches the tag filter
    Given a feature file "tags.feature" containing:
      """
      Feature: Tagged
        @slow
        Scenario: Slow scenario
          Given slow step
      """
    When I run the CLI with arguments:
      | -i | ${tmp}/tags.feature |
      | -I | smoke |
    Then the exit code is 1
    And standard error contains "No features match the tag filter."

  Scenario: Filter scenarios by tag expression
    Given a feature file "expressions.feature" containing:
      """
      Feature: Expressions
        @smoke @fast
        Scenario: Fast smoke
          Given fast step

        @smoke @slow
        Scenario: Slow smoke
          Given slow smoke step

        @slow
        Scenario: Slow only
          Given slow only step

        @smoke
        Scenario: Plain smoke
          Given plain smoke step
      """
    When I run the CLI with arguments:
      | -i | ${tmp}/expressions.feature |
      | -I | smoke and not slow |
    Then the exit code is 0
    And standard output contains "### Fast smoke"
    And standard output contains "### Plain smoke"
    And standard output does not contain "Slow smoke"
    And standard output does not contain "Slow only"

  Scenario: Accept comma-separated tags in the CLI
    Given a feature file "expressions.feature" containing:
      """
      Feature: Expressions
        @smoke
        Scenario: Smoke
          Given smoke step

        @slow
        Scenario: Slow
          Given slow step

        @other
        Scenario: Other
          Given other step
      """
    When I run the CLI with arguments:
      | -i | ${tmp}/expressions.feature |
      | -I | smoke, slow |
    Then the exit code is 0
    And standard output contains "### Smoke"
    And standard output contains "### Slow"
    And standard output does not contain "### Other"

  Scenario: Reject an invalid tag expression in the CLI
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -I | smoke and |
    Then the exit code is 1
    And standard error contains "Invalid tag expression"

  Scenario: Write several formats in one CLI run
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -o | ${tmp}/plan.md |
      | -f | markdown,html,pdf |
    Then the exit code is 0
    And the file "${tmp}/plan.md" starts with "# Test Plan"
    And the file "${tmp}/plan.html" starts with "<!DOCTYPE html>"
    And the file "${tmp}/plan.html" contains "<h1>Test Plan</h1>"
    And the file "${tmp}/plan.pdf" starts with "%PDF-"
    And the PDF file "${tmp}/plan.pdf" contains text "Login"
    And the file "${tmp}/plan.md.md" does not exist

  Scenario: Write several formats per feature in one CLI run
    Given a feature file "extra.feature" containing:
      """
      Feature: Extra
        Scenario: Extra scenario
          Given an extra step
      """
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -i | ${tmp}/extra.feature |
      | -o | ${tmp}/plans |
      | -f | markdown,html |
      | -p | |
    Then the exit code is 0
    And the file "${tmp}/plans/login.md" starts with "# Login"
    And the file "${tmp}/plans/login.html" starts with "<!DOCTYPE html>"
    And the file "${tmp}/plans/login.html" contains "<h1>Login</h1>"
    And the file "${tmp}/plans/extra.md" starts with "# Extra"
    And the file "${tmp}/plans/extra.html" contains "<h1>Extra</h1>"

  Scenario: Reject several formats without an output file
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -f | markdown,pdf |
    Then the exit code is 1
    And standard error contains "Several formats require an output file"

  Scenario: Report a write error for the output file
    When I run the CLI with arguments:
      | -i | ${tmp}/login.feature |
      | -o | ${tmp} |
      | -f | markdown |
    Then the exit code is 1
    And standard error contains "Error: cannot write output"
