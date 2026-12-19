Feature: Generate test plans with the Maven plugin
  As a Maven user
  I want the test-plans plugin to generate test plan documents during my build
  So that my project has a readable test plan

  Background:
    Given a temporary project directory with feature file "login.feature" containing:
      """
      @feature-tag
      Feature: Login
        Scenario: Valid login
          Given the system is running
      """

  Scenario: Generate a Markdown test plan with default settings
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.md" contains "# Demo Project"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "## Contents"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "* [Login](#feature-1)"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "<a id=\"feature-1\"></a>"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "## Login"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "Tags: @feature-tag"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "* **Given** the system is running"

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
    And the plugin parameter "features" is set to "${tmp}/src/test/resources/rules.feature"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.md" contains "## Rules and backgrounds"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "### Background"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "### Rule: First rule"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "#### Background"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "#### Rule scenario"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "* **Given** the system is ready"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "* **Given** the rule is ready"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "* **When** the rule runs"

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
    And the plugin parameter "features" is set to "${tmp}/src/test/resources/rules.feature"
    And the plugin parameter "format" is set to "asciidoc"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.adoc" contains "== Rules and backgrounds"
    And the file "${tmp}/target/test-plans/test-plan.adoc" contains "=== Background"
    And the file "${tmp}/target/test-plans/test-plan.adoc" contains "=== Rule: First rule"
    And the file "${tmp}/target/test-plans/test-plan.adoc" contains "==== Background"
    And the file "${tmp}/target/test-plans/test-plan.adoc" contains "==== Rule scenario"
    And the file "${tmp}/target/test-plans/test-plan.adoc" contains "* *Given* the system is ready"
    And the file "${tmp}/target/test-plans/test-plan.adoc" contains "* *Given* the rule is ready"
    And the file "${tmp}/target/test-plans/test-plan.adoc" contains "* *When* the rule runs"

  Scenario: Generate an AsciiDoc test plan in a custom directory
    Given the plugin parameter "format" is set to "asciidoc"
    And the plugin parameter "fileName" is set to "plan"
    And the plugin parameter "outputDirectory" is set to "${tmp}/docs"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/docs/plan.adoc" contains "= Demo Project"
    And the file "${tmp}/docs/plan.adoc" contains "== Contents"
    And the file "${tmp}/docs/plan.adoc" contains "== Login"
    And the file "${tmp}/docs/plan.adoc" contains "* *Given* the system is running"

  Scenario: Infer the AsciiDoc format from the fileName extension
    Given the plugin parameter "fileName" is set to "plan.adoc"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/plan.adoc" contains "= Demo Project"
    And the file "${tmp}/target/test-plans/plan.adoc" contains "== Login"
    And the file "${tmp}/target/test-plans/plan.adoc" contains "* *Given* the system is running"
    And the file "${tmp}/target/test-plans/plan.adoc.adoc" does not exist

  Scenario: Infer the HTML format from the fileName extension
    Given the plugin parameter "fileName" is set to "plan.html"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/plan.html" starts with "<!DOCTYPE html>"
    And the file "${tmp}/target/test-plans/plan.html" contains "<h1>Demo Project</h1>"
    And the file "${tmp}/target/test-plans/plan.html" contains "<strong>Given</strong> the system is running"

  Scenario: Infer the PDF format from the fileName extension
    Given the plugin parameter "fileName" is set to "plan.pdf"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/plan.pdf" starts with "%PDF-"
    And the PDF file "${tmp}/target/test-plans/plan.pdf" contains text "Demo Project"
    And the PDF file "${tmp}/target/test-plans/plan.pdf" contains text "Login"

  Scenario: Reject an unknown fileName extension
    Given the plugin parameter "fileName" is set to "plan.txt"
    When I run the plugin goal
    Then the plugin fails with an error
    And the error message mentions "Specify a format"
    And the file "${tmp}/target/test-plans/plan.txt.md" does not exist
    And the file "${tmp}/target/test-plans/plan.txt" does not exist

  Scenario: Prefer an explicit format over the fileName extension
    Given the plugin parameter "format" is set to "markdown"
    And the plugin parameter "fileName" is set to "plan.adoc"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/plan.adoc.md" starts with "# Demo Project"
    And the file "${tmp}/target/test-plans/plan.adoc.md" contains "## Login"

  Scenario: Do not infer format from fileName with per-feature output
    Given the plugin parameter "perFeature" is set to "true"
    And the plugin parameter "fileName" is set to "plan.adoc"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/login.md" starts with "# Login"
    And the file "${tmp}/target/test-plans/plan.adoc" does not exist

  Scenario: Use the Maven project name as the test plan title
    Given the Maven project has name "Payment Service Tests" and artifactId "payment-service"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.md" starts with "# Payment Service Tests"

  Scenario: Use the Maven project artifactId as the title when the name is missing
    Given the Maven project has no name and artifactId "payment-service"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.md" starts with "# payment-service"

  Scenario: Use a custom document title
    Given the plugin parameter "title" is set to "Release Test Plan"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.md" contains "# Release Test Plan"

  Scenario: Skip the test plan generation
    Given the plugin parameter "skip" is set to "true"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.md" does not exist
    And the build log contains "skipped"

  Scenario: Generate test plans from a custom feature directory
    Given a feature file "extra.feature" containing:
      """
      Feature: Extra
        Scenario: Extra scenario
          Given an extra step
      """
    And the plugin parameter "features" is set to "${tmp}/src/test/resources"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.md" contains "* [Extra](#feature-1)"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "* [Login](#feature-2)"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "## Login"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "## Extra"

  Scenario: Generate several formats in one run with shared settings
    Given the plugin parameter "format" is set to "markdown,pdf"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.md" contains "## Contents"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "## Login"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "* **Given** the system is running"
    And the file "${tmp}/target/test-plans/test-plan.pdf" starts with "%PDF-"
    And the PDF file "${tmp}/target/test-plans/test-plan.pdf" contains text "Contents"
    And the PDF file "${tmp}/target/test-plans/test-plan.pdf" contains text "Login"
    And the build log contains "Wrote test plan with 1 feature file(s) to ${tmp}/target/test-plans/test-plan.md"
    And the build log contains "Wrote test plan with 1 feature file(s) to ${tmp}/target/test-plans/test-plan.pdf"

  Scenario: Generate several formats with a shared file name and source format
    Given the plugin parameter "format" is set to "asciidoc, html, pdf"
    And the plugin parameter "sourceFormat" is set to "asciidoc"
    And the plugin parameter "fileName" is set to "release"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/release.adoc" contains "= Demo Project"
    And the file "${tmp}/target/test-plans/release.adoc" contains "== Contents"
    And the file "${tmp}/target/test-plans/release.adoc" contains "* *Given* the system is running"
    And the file "${tmp}/target/test-plans/release.html" starts with "<!DOCTYPE html>"
    And the file "${tmp}/target/test-plans/release.html" contains "<h1>Demo Project</h1>"
    And the file "${tmp}/target/test-plans/release.html" contains ">Contents</h2>"
    And the file "${tmp}/target/test-plans/release.pdf" starts with "%PDF-"
    And the PDF file "${tmp}/target/test-plans/release.pdf" contains text "Demo Project"
    And the PDF file "${tmp}/target/test-plans/release.pdf" contains text "Contents"
    And the PDF file "${tmp}/target/test-plans/release.pdf" contains text "Login"

  Scenario: Do not write any output when one format is unknown
    Given the plugin parameter "format" is set to "markdown,xml"
    When I run the plugin goal
    Then the plugin fails with an error
    And the error message mentions "Unknown format"
    And the file "${tmp}/target/test-plans/test-plan.md" does not exist
    And the file "${tmp}/target/test-plans/test-plan.pdf" does not exist

  Scenario: Generate one Markdown test plan file per feature
    Given a feature file "extra.feature" containing:
      """
      Feature: Extra
        Scenario: Extra scenario
          Given an extra step
      """
    And the plugin parameter "perFeature" is set to "true"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/login.md" starts with "# Login"
    And the file "${tmp}/target/test-plans/login.md" does not contain the line "## Contents"
    And the file "${tmp}/target/test-plans/login.md" does not contain "<a id="
    And the file "${tmp}/target/test-plans/login.md" does not contain the line "## Login"
    And the file "${tmp}/target/test-plans/login.md" contains "### Valid login"
    And the file "${tmp}/target/test-plans/login.md" does not contain "Extra"
    And the file "${tmp}/target/test-plans/extra.md" starts with "# Extra"
    And the file "${tmp}/target/test-plans/extra.md" does not contain the line "## Extra"
    And the file "${tmp}/target/test-plans/extra.md" does not contain "Login"
    And the file "${tmp}/target/test-plans/test-plan.md" does not exist
    And the build log contains "Wrote 2 test plan file(s) to ${tmp}/target/test-plans"

  Scenario: Generate one file per feature for several formats
    Given the plugin parameter "perFeature" is set to "true"
    And the plugin parameter "format" is set to "markdown,pdf"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/login.md" starts with "# Login"
    And the file "${tmp}/target/test-plans/login.md" does not contain the line "## Contents"
    And the file "${tmp}/target/test-plans/login.md" does not contain the line "## Login"
    And the file "${tmp}/target/test-plans/login.pdf" starts with "%PDF-"
    And the PDF file "${tmp}/target/test-plans/login.pdf" contains text "Login"

  Scenario: Generate an HTML test plan from Markdown
    Given the plugin parameter "format" is set to "html"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.html" starts with "<!DOCTYPE html>"
    And the file "${tmp}/target/test-plans/test-plan.html" contains "<h1>Demo Project</h1>"
    And the file "${tmp}/target/test-plans/test-plan.html" contains "<h2>Contents</h2>"
    And the file "${tmp}/target/test-plans/test-plan.html" contains "<h2>Login</h2>"
    And the file "${tmp}/target/test-plans/test-plan.html" contains "<strong>Given</strong> the system is running"

  Scenario: Generate a PDF test plan from AsciiDoc
    Given the plugin parameter "format" is set to "pdf"
    And the plugin parameter "sourceFormat" is set to "asciidoc"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.pdf" starts with "%PDF-"
    And the PDF file "${tmp}/target/test-plans/test-plan.pdf" contains text "Demo Project"
    And the PDF file "${tmp}/target/test-plans/test-plan.pdf" contains text "Contents"
    And the PDF file "${tmp}/target/test-plans/test-plan.pdf" contains text "Login"
    And the PDF file "${tmp}/target/test-plans/test-plan.pdf" contains text "Given the system is running"

  Scenario: Reject a source format that is not markup
    Given the plugin parameter "format" is set to "html"
    And the plugin parameter "sourceFormat" is set to "html"
    When I run the plugin goal
    Then the plugin fails with an error
    And the error message mentions "Source format must be markdown or asciidoc"
    And the file "${tmp}/target/test-plans/test-plan.html" does not exist

  Scenario: Reject an unknown output format
    Given the plugin parameter "format" is set to "xml"
    When I run the plugin goal
    Then the plugin fails with an error
    And the error message mentions "Unknown format"
    And the file "${tmp}/target/test-plans/test-plan.md" does not exist

  Scenario: Reject a missing feature directory
    Given the plugin parameter "features" is set to "${tmp}/missing"
    When I run the plugin goal
    Then the plugin fails with an error
    And the error message mentions "Input does not exist"
    And the file "${tmp}/target/test-plans/test-plan.md" does not exist

  Scenario: Warn when there are no feature files
    Given an empty directory "empty"
    And the plugin parameter "features" is set to "${tmp}/empty"
    When I run the plugin goal
    Then the plugin succeeds
    And the build log contains "No .feature files found"
    And the file "${tmp}/target/test-plans/test-plan.md" does not exist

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
    And the plugin parameter "includeTags" is set to "smoke"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.md" contains "### Smoke scenario"
    And the file "${tmp}/target/test-plans/test-plan.md" does not contain "Slow scenario"
    And the file "${tmp}/target/test-plans/test-plan.md" does not contain "Valid login"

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
    And the plugin parameter "excludeTags" is set to "@slow"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.md" contains "## Login"
    And the file "${tmp}/target/test-plans/test-plan.md" contains "### Smoke scenario"
    And the file "${tmp}/target/test-plans/test-plan.md" does not contain "Slow scenario"

  Scenario: Filter per-feature output by tag
    Given a feature file "keep.feature" containing:
      """
      @keep
      Feature: Keep
        Scenario: Keep scenario
          Given keep step
      """
    And a feature file "skip.feature" containing:
      """
      @skip
      Feature: Skip
        Scenario: Skip scenario
          Given skip step
      """
    And the plugin parameter "perFeature" is set to "true"
    And the plugin parameter "excludeTags" is set to "skip"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/keep.md" contains "### Keep scenario"
    And the file "${tmp}/target/test-plans/skip.md" does not exist

  Scenario: Fail when no feature matches the tag filter
    Given the plugin parameter "includeTags" is set to "missing"
    When I run the plugin goal
    Then the plugin fails with an error
    And the error message mentions "No features match the tag filter."
    And the file "${tmp}/target/test-plans/test-plan.md" does not exist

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
      """
    And the plugin parameter "includeTags" is set to "smoke and not slow"
    When I run the plugin goal
    Then the plugin succeeds
    And the file "${tmp}/target/test-plans/test-plan.md" contains "### Fast smoke"
    And the file "${tmp}/target/test-plans/test-plan.md" does not contain "Slow smoke"
    And the file "${tmp}/target/test-plans/test-plan.md" does not contain "Slow only"
    And the file "${tmp}/target/test-plans/test-plan.md" does not contain "Valid login"

  Scenario: Reject an invalid tag expression in the Maven plugin
    Given the plugin parameter "includeTags" is set to "smoke and"
    When I run the plugin goal
    Then the plugin fails with an error
    And the error message mentions "Invalid tag expression"
    And the file "${tmp}/target/test-plans/test-plan.md" does not exist

  Scenario: Reject invalid Gherkin
    Given a feature file "broken.feature" containing:
      """
      Featur: Broken
      """
    When I run the plugin goal
    Then the plugin fails with an error
    And the error message mentions "Invalid Gherkin"
    And the file "${tmp}/target/test-plans/test-plan.md" does not exist
