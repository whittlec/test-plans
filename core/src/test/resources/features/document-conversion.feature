Feature: Convert test plans to HTML and PDF
  As a user of the core library
  I want HTML and PDF versions of my test plan
  So that I can share the test plan or open it in other tools

  Background:
    Given a temporary directory for test files

  Scenario: Convert a Markdown test plan to HTML
    Given a feature file "login.feature" with content:
      """
      Feature: Login
        Scenario: Valid login
          Given the system is running
          And the response contains:
            | field | value |
            | user  | alice |
          Then the user sees:
            \"\"\"
            Welcome
            \"\"\"
      """
    When I generate a test plan in "html" format from "markdown"
    Then the test plan starts with "<!DOCTYPE html>"
    And the test plan contains "<h1>Test Plan</h1>"
    And the test plan contains "<h2>Contents</h2>"
    And the test plan contains "href=\"#feature-1\""
    And the test plan contains "<h2>Login</h2>"
    And the test plan contains "<strong>Given</strong> the system is running"
    And the test plan contains "<table>"
    And the test plan contains "<th>field</th>"
    And the test plan contains "<td>alice</td>"
    And the test plan contains "<pre><code>Welcome"

  Scenario: Convert an AsciiDoc test plan to HTML
    Given a feature file "login.feature" with content:
      """
      Feature: Login
        Scenario: Valid login
          Given the system is running
      """
    When I generate a test plan in "html" format from "asciidoc"
    Then the test plan starts with "<!DOCTYPE html>"
    And the test plan contains "<h1>Test Plan</h1>"
    And the test plan contains "Contents"
    And the test plan contains "href=\"#feature-1\""
    And the test plan contains "Login</h2>"
    And the test plan contains "<strong>Given</strong> the system is running"

  Scenario: Convert a Markdown test plan to PDF
    Given a feature file "login.feature" with content:
      """
      Feature: Login
        Scenario: Valid login
          Given the system is running
      """
    When I write a test plan in "pdf" format from "markdown" to "plan.pdf"
    Then the output file "plan.pdf" starts with "%PDF-"
    And the output file "plan.pdf" contains PDF text "Test Plan"
    And the output file "plan.pdf" contains PDF text "Contents"
    And the output file "plan.pdf" contains PDF text "Login"
    And the output file "plan.pdf" contains PDF text "Given the system is running"

  Scenario: Convert an AsciiDoc test plan to PDF
    Given a feature file "login.feature" with content:
      """
      Feature: Login
        Scenario: Valid login
          Given the system is running
      """
    When I write a test plan in "pdf" format from "asciidoc" to "plan.pdf"
    Then the output file "plan.pdf" starts with "%PDF-"
    And the output file "plan.pdf" contains PDF text "Test Plan"
    And the output file "plan.pdf" contains PDF text "Contents"
    And the output file "plan.pdf" contains PDF text "Given the system is running"

  Scenario: Reject a source format that is not markup
    Given a feature file "login.feature" with content:
      """
      Feature: Login
        Scenario: Valid login
          Given the system is running
      """
    When I try to generate a test plan in "html" format from "html"
    Then an error is reported
    And the error message mentions "Source format"
