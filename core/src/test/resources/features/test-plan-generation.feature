Feature: Generate a test plan from Gherkin feature files
  As a user of the core library
  I want to turn Gherkin feature files into test plan documents
  So that I can review the tests in a readable form

  Background:
    Given a temporary directory for test files

  Scenario: Generate a Markdown test plan from a feature file
    Given a feature file "login.feature" with content:
      """
      @feature-tag
      Feature: Login
        Users can log in to the system.

        Background:
          Given the system is running

        @smoke
        Scenario: Valid login
          When the user enters "alice" and "secret"
          Then the user sees the dashboard
      """
    When I generate a test plan in "markdown" format
    Then the test plan starts with "# Test Plan"
    And the test plan contains "## Contents"
    And the test plan contains "* [Login](#feature-1)"
    And the test plan contains "<a id=\"feature-1\"></a>"
    And the test plan contains "## Login"
    And the test plan contains "Tags: @feature-tag"
    And the test plan contains "### Background"
    And the test plan contains "* **Given** the system is running"
    And the test plan contains "### Valid login"
    And the test plan contains "Tags: @smoke"
    And the test plan contains "* **When** the user enters \"alice\" and \"secret\""
    And the test plan contains "* **Then** the user sees the dashboard"

  Scenario: Generate an AsciiDoc test plan from a feature file
    Given a feature file "login.feature" with content:
      """
      Feature: Login
        Scenario: Valid login
          Given the system is running
      """
    When I generate a test plan in "asciidoc" format
    Then the test plan starts with "= Test Plan"
    And the test plan contains "== Contents"
    And the test plan contains "* <<feature-1,Login>>"
    And the test plan contains "[[feature-1]]"
    And the test plan contains "== Login"
    And the test plan contains "=== Valid login"
    And the test plan contains "* *Given* the system is running"

  Scenario: Include scenario outlines, examples, doc strings and data tables
    Given a feature file "outline.feature" with content:
      """
      Feature: Outline
        Scenario Outline: Add items
          Given the cart has <count> items
            \"\"\"
            a cart doc
            \"\"\"
          And the cart contains:
            | item | count |
            | book | 2     |
          Then the total is <total>

          Examples:
            | count | total |
            | 1     | 10    |
      """
    When I generate a test plan in "markdown" format
    Then the test plan contains "### Add items"
    And the test plan contains "#### Examples"
    And the test plan contains "| count | total |"
    And the test plan contains "| --- | --- |"
    And the test plan contains "| 1 | 10 |"
    And the test plan contains this block:
      """
        ```
        a cart doc
        ```
      """
    And the test plan contains "| item | count |"
    And the test plan contains "| book | 2 |"

  Scenario: Escape markup in Markdown output
    Given a feature file "markup.feature" with content:
      """
      Feature: Markup *feature* _name_
        Description with *bold* _em_ `code` <<xref>> {attr} and http://example.com
        = equals line
        . dot line
        // comment line
        : colon line

        Scenario: Markup scenario
          Given the value is *bold* _em_ `code` <<xref>> {attr} and a | pipe
          And the value is [link](http://example.com) and #hash
      """
    When I generate a test plan in "html" format from "markdown"
    Then the rendered test plan text contains "*bold* _em_ `code` <<xref>> {attr} and a | pipe"
    And the rendered test plan text contains "[link](http://example.com) and #hash"
    And the rendered test plan text contains "= equals line"
    And the rendered test plan text contains ". dot line"
    And the rendered test plan text contains "// comment line"
    And the rendered test plan text contains ": colon line"
    And the rendered test plan text contains "http://example.com"

  Scenario: Escape markup in AsciiDoc output
    Given a feature file "markup.feature" with content:
      """
      Feature: Markup *feature* _name_
        Description with *bold* _em_ `code` <<xref>> {attr} and http://example.com
        = equals line
        . dot line
        // comment line
        : colon line

        Scenario: Markup scenario
          Given the value is *bold* _em_ `code` <<xref>> {attr} and a | pipe
          And the value is [link](http://example.com) and #hash
      """
    When I generate a test plan in "html" format from "asciidoc"
    Then the rendered test plan text contains "*bold* _em_ `code` <<xref>> {attr} and a | pipe"
    And the rendered test plan text contains "[link](http://example.com) and #hash"
    And the rendered test plan text contains "= equals line"
    And the rendered test plan text contains ". dot line"
    And the rendered test plan text contains "// comment line"
    And the rendered test plan text contains ": colon line"
    And the rendered test plan text contains "http://example.com"
    And the test plan does not contain "href=\"http://example.com\""

  Scenario: Keep Markdown step lists together around code blocks and tables
    Given a feature file "layout.feature" with content:
      """
      Feature: Layout
        Scenario: Steps with blocks
          Given a table:
            | field | value |
            | user  | alice |
          When I run:
            \"\"\"
            hello
            \"\"\"
          Then done
      """
    When I generate a test plan in "markdown" format
    Then the test plan contains this block:
      """
      * **Given** a table:

        | field | value |
        | --- | --- |
        | user | alice |

      * **When** I run:

        ```
        hello
        ```

      * **Then** done
      """
    When I generate a test plan in "html" format from "markdown"
    Then the rendered test plan has list items with a table and a code block

  Scenario: Keep AsciiDoc step lists together around code blocks and tables
    Given a feature file "layout.feature" with content:
      """
      Feature: Layout
        Scenario: Steps with blocks
          Given a table:
            | field | value |
            | user  | alice |
          When I run:
            \"\"\"
            hello
            \"\"\"
          Then done
      """
    When I generate a test plan in "asciidoc" format
    Then the test plan contains "* *Given* a table:"
    And the test plan contains this block:
      """
      +
      [%header]
      """
    And the test plan contains this block:
      """
      +
      ....
      """
    And the test plan contains "* *Then* done"

  Scenario: Render rules and backgrounds in AsciiDoc
    Given a feature file "rules.feature" with content:
      """
      Feature: Rules
        Rule: First rule
          Background:
            Given the system is ready

          Scenario: Rule scenario
            When the rule runs
            Then the rule passes
      """
    When I generate a test plan in "asciidoc" format
    Then the test plan contains "=== Rule: First rule"
    And the test plan contains "==== Background"
    And the test plan contains "==== Rule scenario"
    And the test plan contains "* *When* the rule runs"

  Scenario: Combine multiple feature files in one document
    Given a feature file "first.feature" with content:
      """
      Feature: First
        Scenario: One
          Given step one
      """
    And a feature file "second.feature" with content:
      """
      Feature: Second
        Scenario: Two
          Given step two
      """
    When I generate a test plan for all feature files in "markdown" format
    Then the test plan contains "* [First](#feature-1)"
    And the test plan contains "* [Second](#feature-2)"
    And the test plan contains "## First"
    And the test plan contains "### One"
    And the test plan contains "## Second"
    And the test plan contains "### Two"

  Scenario: Write one Markdown test plan file per feature
    Given a feature file "first.feature" with content:
      """
      Feature: First
        Scenario: One
          Given step one
      """
    And a feature file "second.feature" with content:
      """
      Feature: Second
        Scenario: Two
          Given step two
      """
    When I write a test plan per feature in "markdown" format from "markdown" to the directory "plans"
    Then the output file "plans/first.md" starts with "# First"
    And the output file "plans/first.md" does not contain the line "## Contents"
    And the output file "plans/first.md" does not contain "<a id="
    And the output file "plans/first.md" does not contain the line "## First"
    And the output file "plans/first.md" contains "### One"
    And the output file "plans/first.md" does not contain "Second"
    And the output file "plans/second.md" starts with "# Second"
    And the output file "plans/second.md" does not contain the line "## Second"
    And the output file "plans/second.md" contains "### Two"
    And the output file "plans/second.md" does not contain "First"

  Scenario: Write one HTML test plan file per feature from AsciiDoc
    Given a feature file "first.feature" with content:
      """
      Feature: First
        Scenario: One
          Given step one
      """
    When I write a test plan per feature in "html" format from "asciidoc" to the directory "plans"
    Then the output file "plans/first.html" starts with "<!DOCTYPE html>"
    And the output file "plans/first.html" contains "<h1>First</h1>"
    And the output file "plans/first.html" does not contain "<h2"
    And the output file "plans/first.html" does not contain "First</h2>"
    And the output file "plans/first.html" contains "One</h3>"

  Scenario: Escape HTML and keep line breaks in Markdown
    Given a feature file "escape.feature" with content:
      """
      Feature: Escape
        First line
        Second line

        Scenario: Escape text
          Given the value is <b>bold</b> & more
      """
    When I generate a test plan in "markdown" format
    Then the test plan contains "* **Given** the value is &lt;b&gt;bold&lt;/b&gt; &amp; more"
    And the test plan contains "First line  "
    And the test plan contains "Second line"

  Scenario: Include scenarios by tag
    Given a feature file "login.feature" with content:
      """
      Feature: Login
        @smoke
        Scenario: Smoke login
          Given smoke step

        @slow
        Scenario: Slow login
          Given slow step

        Scenario: Plain login
          Given plain step
      """
    When I generate a test plan in "markdown" format including tags "smoke" and excluding tags ""
    Then the test plan contains "### Smoke login"
    And the test plan does not contain "### Slow login"
    And the test plan does not contain "### Plain login"

  Scenario: Exclude features and scenarios by tag
    Given a feature file "wip.feature" with content:
      """
      @wip
      Feature: Wip Feature
        Scenario: Lost
          Given lost step
      """
    And a feature file "kept.feature" with content:
      """
      Feature: Kept Feature
        Scenario: Visible
          Given visible step

        @wip
        Scenario: Hidden
          Given hidden step
      """
    When I generate a test plan for all feature files in "markdown" format including tags "" and excluding tags "@wip"
    Then the test plan contains "## Kept Feature"
    And the test plan contains "### Visible"
    And the test plan does not contain "Wip Feature"
    And the test plan does not contain "Lost"
    And the test plan does not contain "Hidden"

  Scenario: Include a feature by its tag
    Given a feature file "smoke.feature" with content:
      """
      @smoke
      Feature: Smoke Feature
        Scenario: One
          Given step one

        Scenario: Two
          Given step two
      """
    And a feature file "other.feature" with content:
      """
      Feature: Other Feature
        Scenario: Three
          Given step three
      """
    When I generate a test plan for all feature files in "markdown" format including tags "smoke" and excluding tags ""
    Then the test plan contains "## Smoke Feature"
    And the test plan contains "### One"
    And the test plan contains "### Two"
    And the test plan does not contain "Other Feature"
    And the test plan does not contain "Three"

  Scenario: Exclude wins over include for a scenario
    Given a feature file "mixed.feature" with content:
      """
      Feature: Mixed
        @smoke @slow
        Scenario: Both
          Given step one

        @smoke
        Scenario: Smoke only
          Given step two
      """
    When I generate a test plan in "markdown" format including tags "smoke" and excluding tags "slow"
    Then the test plan contains "### Smoke only"
    And the test plan does not contain "### Both"

  Scenario: Filter scenarios in a rule by tag
    Given a feature file "rules.feature" with content:
      """
      Feature: Rules
        Rule: Tagged rule
          @slow
          Scenario: Slow rule scenario
            Given slow step

          @fast
          Scenario: Fast rule scenario
            Given fast step
      """
    When I generate a test plan in "markdown" format including tags "fast" and excluding tags ""
    Then the test plan contains "### Rule: Tagged rule"
    And the test plan contains "Fast rule scenario"
    And the test plan does not contain "Slow rule scenario"

  Scenario: Filter per-feature output by tag
    Given a feature file "keep.feature" with content:
      """
      @keep
      Feature: Keep
        Scenario: Keep scenario
          Given keep step
      """
    And a feature file "skip.feature" with content:
      """
      @skip
      Feature: Skip
        Scenario: Skip scenario
          Given skip step
      """
    When I write a test plan per feature in "markdown" format from "markdown" to the directory "plans" including tags "" and excluding tags "skip"
    Then the output file "plans/keep.md" contains "### Keep scenario"
    And the output file "plans/skip.md" does not exist

  Scenario: Fail when no feature matches the tag filter
    Given a feature file "login.feature" with content:
      """
      Feature: Login
        @slow
        Scenario: Slow login
          Given slow step
      """
    When I try to generate a test plan in "markdown" format including tags "smoke" and excluding tags ""
    Then generation fails with an error
    And the error message mentions "No features match the tag filter."

  Scenario: Filter scenarios by tag expression with and and not
    Given a feature file "expressions.feature" with content:
      """
      Feature: Expressions
        @smoke @fast
        Scenario: Fast smoke
          Given fast step

        @smoke @slow
        Scenario: Slow smoke
          Given slow smoke step

        @smoke
        Scenario: Plain smoke
          Given plain smoke step

        @fast
        Scenario: Fast only
          Given fast only step

        @slow
        Scenario: Slow only
          Given slow only step
      """
    When I generate a test plan in "markdown" format including tags "smoke and not slow" and excluding tags ""
    Then the test plan contains "### Fast smoke"
    And the test plan contains "### Plain smoke"
    And the test plan does not contain "Slow smoke"
    And the test plan does not contain "Fast only"
    And the test plan does not contain "Slow only"

  Scenario: Filter scenarios by tag expression with or and parentheses
    Given a feature file "expressions.feature" with content:
      """
      Feature: Expressions
        @smoke @fast
        Scenario: Fast smoke
          Given fast step

        @smoke @slow
        Scenario: Slow smoke
          Given slow smoke step

        @smoke
        Scenario: Plain smoke
          Given plain smoke step

        @fast
        Scenario: Fast only
          Given fast only step

        @slow
        Scenario: Slow only
          Given slow only step
      """
    When I generate a test plan in "markdown" format including tags "(smoke or fast) and not slow" and excluding tags ""
    Then the test plan contains "### Fast smoke"
    And the test plan contains "### Plain smoke"
    And the test plan contains "### Fast only"
    And the test plan does not contain "Slow smoke"
    And the test plan does not contain "Slow only"

  Scenario: Filter scenarios by exclude tag expression
    Given a feature file "expressions.feature" with content:
      """
      Feature: Expressions
        @smoke @slow
        Scenario: Slow smoke
          Given slow smoke step

        @slow
        Scenario: Slow only
          Given slow only step

        @wip
        Scenario: Wip scenario
          Given wip step

        Scenario: Plain scenario
          Given plain step
      """
    When I generate a test plan in "markdown" format including tags "" and excluding tags "slow or wip"
    Then the test plan contains "### Plain scenario"
    And the test plan does not contain "Slow smoke"
    And the test plan does not contain "Slow only"
    And the test plan does not contain "Wip scenario"

  Scenario: Apply tag expressions to inherited feature tags
    Given a feature file "tagged.feature" with content:
      """
      @smoke
      Feature: Tagged feature
        @slow
        Scenario: Slow tagged
          Given slow step

        Scenario: Plain tagged
          Given plain step
      """
    When I generate a test plan in "markdown" format including tags "smoke and not slow" and excluding tags ""
    Then the test plan contains "## Tagged feature"
    And the test plan contains "### Plain tagged"
    And the test plan does not contain "Slow tagged"

  Scenario: Accept comma-separated tags in a tag expression
    Given a feature file "commas.feature" with content:
      """
      Feature: Commas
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
    When I generate a test plan in "markdown" format including tags "smoke, slow" and excluding tags ""
    Then the test plan contains "### Smoke"
    And the test plan contains "### Slow"
    And the test plan does not contain "### Other"

  Scenario: Reject an invalid tag expression
    Given a feature file "login.feature" with content:
      """
      Feature: Login
        Scenario: Valid login
          Given the system is running
      """
    When I try to generate a test plan in "markdown" format including tags "smoke and" and excluding tags ""
    Then an error is reported
    And the error message mentions "Invalid tag expression"

  Scenario: Use a custom document title
    Given a feature file "login.feature" with content:
      """
      Feature: Login
        Scenario: Valid login
          Given the system is running
      """
    When I generate a test plan in "markdown" format with title "Release Test Plan"
    Then the test plan starts with "# Release Test Plan"

  Scenario: Reject invalid Gherkin
    Given a feature file "broken.feature" with content:
      """
      Featur: Broken
      """
    When I try to generate a test plan in "markdown" format
    Then generation fails with an error
    And the error message mentions "Invalid Gherkin"

  Scenario: Reject an unknown output format
    When I try to parse the output format "xml"
    Then an error is reported
    And the error message mentions "Unknown format"

  Scenario: Infer an output format from a file extension
    When I parse the output format from file name "plan.adoc"
    Then the parsed output format is "asciidoc"
    When I parse the output format from file name "PLAN.HTML"
    Then the parsed output format is "html"
    When I parse the output format from file name "plan.pdf"
    Then the parsed output format is "pdf"
    When I parse the output format from file name "plan.md"
    Then the parsed output format is "markdown"
    When I parse the output format from file name "plan.txt"
    Then no output format is inferred
    When I get the output file extension of "plan.txt"
    Then the output file extension is "txt"
    When I get the output file extension of "folder/plan"
    Then there is no output file extension

  Scenario: Find feature files in a directory
    Given a feature file "sub/first.feature" with content:
      """
      Feature: First
        Scenario: One
          Given step one
      """
    And a file "sub/notes.txt" with content:
      """
      not a feature
      """
    When I search for feature files in the temporary directory
    Then the feature file list contains "first.feature"
    And the feature file list does not contain "notes.txt"
