Feature: Generate test plans from Gherkin project test data

  Background:
    Given a temporary directory for test files

  Scenario: Generate a combined Markdown test plan from the Gherkin test data
    When I generate a test plan from the Gherkin test data in "markdown" format
    Then the test plan starts with "# Test Plan"
    And the test plan contains "## Contents"
    And the test plan contains "## Background"
    And the test plan contains "### Background: a simple background"
    And the test plan contains "## Complex background"
    And the test plan contains "#### Background"
    And the test plan contains "### Rule: My Rule"
    And the test plan contains "## DataTables"
    And the test plan contains "## Descriptions everywhere"
    And the test plan contains "## DocString variations"
    And the test plan contains "DocString with alternative separator inside"
    And the test plan contains "## Escaped pipes"
    And the test plan contains "## Minimal Scenario Outline"
    And the test plan contains "## Scenario Outline with a docstring"
    And the test plan contains "## Some tagged rules"
    And the test plan contains "### Rule: Tagged rule"
    And the test plan contains "#### Scenario with feature, rule and scenario tags"
    And the test plan contains "## Tagged Examples"
    And the test plan contains "## Minimal"

  Scenario: Generate a combined AsciiDoc test plan from the Gherkin test data
    When I generate a test plan from the Gherkin test data in "asciidoc" format
    Then the test plan starts with "= Test Plan"
    And the test plan contains "== Contents"
    And the test plan contains "== Background"
    And the test plan contains "=== Background: a simple background"
    And the test plan contains "== Complex background"
    And the test plan contains "== DataTables"
    And the test plan contains "== Descriptions everywhere"
    And the test plan contains "== DocString variations"
    And the test plan contains "== Escaped pipes"
    And the test plan contains "== Scenario Outline with a docstring"
    And the test plan contains "== Some tagged rules"
    And the test plan contains "=== Rule: Tagged rule"
    And the test plan contains "DocString with alternative separator inside"
    And the test plan contains "They are the future"

  Scenario: Generate an HTML test plan from the Gherkin test data
    When I generate a test plan from the Gherkin test data in "html" format
    Then the test plan starts with "<!DOCTYPE html>"
    And the test plan contains "<h1>Test Plan</h1>"
    And the test plan contains "<h2>Contents</h2>"
    And the test plan contains "<h2>Background</h2>"
    And the test plan contains "<table>"
    And the test plan contains "<pre><code>"
    And the test plan contains "<h3>Rule: Tagged rule</h3>"
    And the test plan contains "Descriptions everywhere"

  Scenario: Generate an HTML test plan from the Gherkin test data as AsciiDoc
    When I generate a test plan from the Gherkin test data in "html" format from "asciidoc"
    Then the test plan starts with "<!DOCTYPE html>"
    And the test plan contains "<h1>Test Plan</h1>"
    And the test plan contains "Background"
    And the test plan contains "DocString variations"
    And the test plan contains "Some tagged rules"
    And the test plan contains "Escaped pipes"
    And the test plan contains "DocString with alternative separator inside"

  Scenario: Generate a PDF test plan from the Gherkin test data
    When I write a test plan in "pdf" format from "markdown" to "gherkin-testdata.pdf" using the Gherkin test data
    Then the output file "gherkin-testdata.pdf" starts with "%PDF-"
    And the output file "gherkin-testdata.pdf" contains PDF text "Contents"
    And the output file "gherkin-testdata.pdf" contains PDF text "DataTables"
    And the output file "gherkin-testdata.pdf" contains PDF text "DocString variations"
    And the output file "gherkin-testdata.pdf" contains PDF text "Some tagged rules"

  Scenario: Write one Markdown test plan file per Gherkin test data feature
    When I write a test plan per feature in "markdown" format from "markdown" to the directory "plans" using the Gherkin test data
    Then the output file "plans/background.md" starts with "# Background"
    And the output file "plans/background.md" does not contain the line "## Background"
    And the output file "plans/background.md" contains "### Background: a simple background"
    And the output file "plans/datatables.md" starts with "# DataTables"
    And the output file "plans/docstrings.md" starts with "# DocString variations"
    And the output file "plans/rule_with_tag.md" starts with "# Some tagged rules"
    And the output file "plans/rule_with_tag.md" contains "### Rule: Tagged rule"
    And the output file "plans/scenario_outline_with_docstring.md" starts with "# Scenario Outline with a docstring"
    And the output file "plans/minimal.md" contains "### minimalistic"

  Scenario: Filter the Gherkin test data by tag
    When I generate a test plan from the Gherkin test data in "markdown" format including tags "tag_scenario" and excluding tags ""
    Then the test plan contains "## Some tagged rules"
    And the test plan contains "Scenario with feature, rule and scenario tags"
    And the test plan does not contain "Scenario with only a feature tag"
    And the test plan does not contain "## DataTables"
    And the test plan does not contain "## Minimal"

  Scenario: Exclude the Gherkin test data by tag
    When I generate a test plan from the Gherkin test data in "markdown" format including tags "" and excluding tags "tag_feature"
    Then the test plan contains "## DataTables"
    And the test plan contains "## Minimal"
    And the test plan does not contain "Some tagged rules"
    And the test plan does not contain "Rule: Tagged rule"
