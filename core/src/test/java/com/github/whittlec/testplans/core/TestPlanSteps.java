package com.github.whittlec.testplans.core;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class TestPlanSteps {

    private Path tempDir;
    private Path lastFeatureFile;
    private String testPlan;
    private Path outputFile;
    private Exception error;
    private OutputFormat parsedFormat;
    private String parsedExtension;
    private List<Path> foundFiles = new ArrayList<>();

    @After
    public void cleanUp() throws IOException {
        if (tempDir != null) {
            try (Stream<Path> paths = Files.walk(tempDir)) {
                paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException ignored) {
                        // best effort cleanup
                    }
                });
            }
        }
    }

    @Given("a temporary directory for test files")
    public void aTemporaryDirectory() throws IOException {
        tempDir = Files.createTempDirectory("test-plans-core");
    }

    @Given("a feature file {string} with content:")
    public void aFeatureFileWithContent(String name, String content) throws IOException {
        lastFeatureFile = writeFile(name, content);
    }

    @Given("a file {string} with content:")
    public void aFileWithContent(String name, String content) throws IOException {
        writeFile(name, content);
    }

    private Path writeFile(String name, String content) throws IOException {
        Path path = tempDir.resolve(name);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(path, content.getBytes(StandardCharsets.UTF_8));
        return path;
    }

    @When("I generate a test plan in {string} format")
    public void generateTestPlan(String format) {
        testPlan = new TestPlanGenerator()
                .generate(Collections.singletonList(lastFeatureFile), OutputFormat.parse(format));
    }

    @When("I generate a test plan in {string} format with title {string}")
    public void generateTestPlanWithTitle(String format, String title) {
        testPlan = new TestPlanGenerator()
                .generate(Collections.singletonList(lastFeatureFile), OutputFormat.parse(format), title);
    }

    @When("I generate a test plan for all feature files in {string} format")
    public void generateTestPlanForAllFeatureFiles(String format) {
        List<Path> files = TestPlanGenerator.findFeatureFiles(tempDir);
        testPlan = new TestPlanGenerator().generate(files, OutputFormat.parse(format));
    }

    @When("I generate a test plan in {string} format including tags {string} and excluding tags {string}")
    public void generateTestPlanWithTags(String format, String includeTags, String excludeTags) {
        testPlan = new TestPlanGenerator().generate(
                Collections.singletonList(lastFeatureFile), OutputFormat.parse(format),
                TestPlanGenerator.DEFAULT_TITLE, OutputFormat.MARKDOWN,
                TagFilter.of(includeTags, excludeTags));
    }

    @When("I generate a test plan for all feature files in {string} format including tags {string} and excluding tags {string}")
    public void generateTestPlanForAllFeatureFilesWithTags(String format, String includeTags,
                                                           String excludeTags) {
        List<Path> files = TestPlanGenerator.findFeatureFiles(tempDir);
        testPlan = new TestPlanGenerator().generate(files, OutputFormat.parse(format),
                TestPlanGenerator.DEFAULT_TITLE, OutputFormat.MARKDOWN,
                TagFilter.of(includeTags, excludeTags));
    }

    @When("I try to generate a test plan in {string} format including tags {string} and excluding tags {string}")
    public void tryToGenerateTestPlanWithTags(String format, String includeTags, String excludeTags) {
        error = null;
        try {
            generateTestPlanWithTags(format, includeTags, excludeTags);
        } catch (Exception e) {
            error = e;
        }
    }

    @When("I write a test plan per feature in {string} format from {string} to the directory {string} including tags {string} and excluding tags {string}")
    public void writeTestPlanPerFeatureWithTags(String format, String sourceFormat,
                                                String directory, String includeTags,
                                                String excludeTags) {
        List<Path> files = TestPlanGenerator.findFeatureFiles(tempDir);
        new TestPlanGenerator().writePerFeature(files, OutputFormat.parse(format),
                OutputFormat.parse(sourceFormat), tempDir.resolve(directory),
                TagFilter.of(includeTags, excludeTags));
    }

    @When("I generate a test plan from the Gherkin test data in {string} format")
    public void generateTestPlanFromGherkinTestData(String format) {
        testPlan = new TestPlanGenerator()
                .generate(gherkinTestDataFiles(), OutputFormat.parse(format));
    }

    @When("I generate a test plan from the Gherkin test data in {string} format from {string}")
    public void generateTestPlanFromGherkinTestDataFrom(String format, String sourceFormat) {
        testPlan = new TestPlanGenerator().generate(gherkinTestDataFiles(),
                OutputFormat.parse(format), TestPlanGenerator.DEFAULT_TITLE,
                OutputFormat.parse(sourceFormat));
    }

    @When("I generate a test plan from the Gherkin test data in {string} format including tags {string} and excluding tags {string}")
    public void generateTestPlanFromGherkinTestDataWithTags(String format, String includeTags,
                                                            String excludeTags) {
        testPlan = new TestPlanGenerator().generate(gherkinTestDataFiles(),
                OutputFormat.parse(format), TestPlanGenerator.DEFAULT_TITLE,
                OutputFormat.MARKDOWN, TagFilter.of(includeTags, excludeTags));
    }

    @When("I write a test plan in {string} format from {string} to {string} using the Gherkin test data")
    public void writeTestPlanFromGherkinTestData(String format, String sourceFormat,
                                                 String fileName) {
        outputFile = tempDir.resolve(fileName);
        new TestPlanGenerator().write(gherkinTestDataFiles(), OutputFormat.parse(format),
                TestPlanGenerator.DEFAULT_TITLE, OutputFormat.parse(sourceFormat), outputFile);
    }

    @When("I write a test plan per feature in {string} format from {string} to the directory {string} using the Gherkin test data")
    public void writeTestPlanPerFeatureFromGherkinTestData(String format, String sourceFormat,
                                                          String directory) {
        new TestPlanGenerator().writePerFeature(gherkinTestDataFiles(),
                OutputFormat.parse(format), OutputFormat.parse(sourceFormat),
                tempDir.resolve(directory));
    }

    private static List<Path> gherkinTestDataFiles() {
        URL resource = TestPlanSteps.class.getResource("/gherkin-testdata");
        assertNotNull(resource, "Gherkin test data directory is missing");
        try {
            return TestPlanGenerator.findFeatureFiles(Paths.get(resource.toURI()));
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Cannot read Gherkin test data", e);
        }
    }

    @When("I generate a test plan in {string} format from {string}")
    public void generateTestPlanFrom(String format, String sourceFormat) {
        testPlan = new TestPlanGenerator().generate(Collections.singletonList(lastFeatureFile),
                OutputFormat.parse(format), TestPlanGenerator.DEFAULT_TITLE,
                OutputFormat.parse(sourceFormat));
    }

    @When("I write a test plan in {string} format from {string} to {string}")
    public void writeTestPlanFrom(String format, String sourceFormat, String fileName) {
        outputFile = tempDir.resolve(fileName);
        new TestPlanGenerator().write(Collections.singletonList(lastFeatureFile),
                OutputFormat.parse(format), TestPlanGenerator.DEFAULT_TITLE,
                OutputFormat.parse(sourceFormat), outputFile);
    }

    @When("I write a test plan per feature in {string} format from {string} to the directory {string}")
    public void writeTestPlanPerFeature(String format, String sourceFormat, String directory) {
        List<Path> files = TestPlanGenerator.findFeatureFiles(tempDir);
        new TestPlanGenerator().writePerFeature(files, OutputFormat.parse(format),
                OutputFormat.parse(sourceFormat), tempDir.resolve(directory));
    }

    @When("I try to generate a test plan in {string} format from {string}")
    public void tryToGenerateTestPlanFrom(String format, String sourceFormat) {
        error = null;
        try {
            generateTestPlanFrom(format, sourceFormat);
        } catch (Exception e) {
            error = e;
        }
    }

    @When("I try to generate a test plan in {string} format")
    public void tryToGenerateTestPlan(String format) {
        error = null;
        try {
            generateTestPlan(format);
        } catch (Exception e) {
            error = e;
        }
    }

    @When("I try to parse the output format {string}")
    public void tryToParseFormat(String format) {
        error = null;
        try {
            OutputFormat.parse(format);
        } catch (Exception e) {
            error = e;
        }
    }

    @When("I parse the output format from file name {string}")
    public void parseFormatFromFileName(String fileName) {
        parsedFormat = OutputFormat.fromFileName(fileName);
    }

    @Then("the parsed output format is {string}")
    public void theParsedOutputFormatIs(String expected) {
        assertNotNull(parsedFormat, "No output format was inferred");
        assertEquals(expected, parsedFormat.name().toLowerCase(java.util.Locale.ROOT));
    }

    @Then("no output format is inferred")
    public void noOutputFormatIsInferred() {
        assertNull(parsedFormat, "Expected no output format to be inferred");
    }

    @When("I get the output file extension of {string}")
    public void getOutputFileExtension(String fileName) {
        parsedExtension = OutputFormat.extensionOf(fileName);
    }

    @Then("the output file extension is {string}")
    public void theOutputFileExtensionIs(String expected) {
        assertEquals(expected, parsedExtension);
    }

    @Then("there is no output file extension")
    public void thereIsNoOutputFileExtension() {
        assertNull(parsedExtension, "Expected no output file extension");
    }

    @When("I search for feature files in the temporary directory")
    public void searchForFeatureFiles() {
        foundFiles = TestPlanGenerator.findFeatureFiles(tempDir);
    }

    @Then("the test plan starts with {string}")
    public void theTestPlanStartsWith(String expected) {
        assertNotNull(testPlan, "No test plan was generated");
        assertTrue(testPlan.startsWith(expected),
                "Test plan did not start with: " + expected + "\nActual:\n" + testPlan);
    }

    @Then("the test plan contains {string}")
    public void theTestPlanContains(String expected) {
        theTestPlanContainsBlock(expected);
    }

    @Then("the test plan does not contain {string}")
    public void theTestPlanDoesNotContain(String unexpected) {
        assertNotNull(testPlan, "No test plan was generated");
        assertTrue(!testPlan.contains(unexpected),
                "Test plan did not expect: " + unexpected + "\nActual:\n" + testPlan);
    }

    @Then("the test plan contains this block:")
    public void theTestPlanContainsBlock(String expected) {
        assertNotNull(testPlan, "No test plan was generated");
        assertTrue(testPlan.contains(expected),
                "Test plan did not contain: " + expected + "\nActual:\n" + testPlan);
    }

    @Then("the rendered test plan text contains {string}")
    public void theRenderedTestPlanTextContains(String expected) {
        assertNotNull(testPlan, "No test plan was generated");
        String text = Jsoup.parse(testPlan).text();
        assertTrue(text.contains(expected),
                "Rendered test plan text did not contain: " + expected + "\nActual:\n" + text);
    }

    @Then("the rendered test plan has list items with a table and a code block")
    public void theRenderedTestPlanHasListItemsWithTableAndCodeBlock() {
        assertNotNull(testPlan, "No test plan was generated");
        Document document = Jsoup.parse(testPlan);
        boolean found = document.select("ul").stream().anyMatch(list -> {
            org.jsoup.select.Elements items = list.children();
            boolean hasTable = items.stream().anyMatch(item ->
                    item.tagName().equals("li") && !item.select("table").isEmpty());
            boolean hasCode = items.stream().anyMatch(item ->
                    item.tagName().equals("li") && !item.select("pre code").isEmpty());
            long stepItems = items.stream().filter(item -> item.tagName().equals("li")).count();
            return stepItems >= 3 && hasTable && hasCode;
        });
        assertTrue(found,
                "Expected one list to contain a table and a code block in its items\nActual:\n" + testPlan);
    }

    @Then("generation fails with an error")
    public void generationFailsWithAnError() {
        assertNotNull(error, "Expected generation to fail");
        assertTrue(error instanceof TestPlanException,
                "Expected TestPlanException but got: " + error);
    }

    @Then("an error is reported")
    public void anErrorIsReported() {
        assertTrue(error instanceof IllegalArgumentException,
                "Expected IllegalArgumentException but got: " + error);
    }

    @Then("the error message mentions {string}")
    public void theErrorMessageMentions(String expected) {
        assertNotNull(error, "Expected an error");
        assertNotNull(error.getMessage(), "Error message is missing");
        assertTrue(error.getMessage().contains(expected),
                "Error message did not contain: " + expected + "\nActual: " + error.getMessage());
    }

    @Then("the output file {string} starts with {string}")
    public void theOutputFileStartsWith(String name, String expected) throws IOException {
        Path file = tempDir.resolve(name);
        assertTrue(Files.isRegularFile(file), "Expected file to exist: " + file);
        String content = new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1);
        assertTrue(content.startsWith(expected),
                "File " + file + " did not start with: " + expected);
    }

    @Then("the output file {string} contains {string}")
    public void theOutputFileContains(String name, String expected) throws IOException {
        Path file = tempDir.resolve(name);
        assertTrue(Files.isRegularFile(file), "Expected file to exist: " + file);
        String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        assertTrue(content.contains(expected),
                "File " + file + " did not contain: " + expected + "\nActual:\n" + content);
    }

    @Then("the output file {string} does not contain {string}")
    public void theOutputFileDoesNotContain(String name, String unexpected) throws IOException {
        Path file = tempDir.resolve(name);
        assertTrue(Files.isRegularFile(file), "Expected file to exist: " + file);
        String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        assertTrue(!content.contains(unexpected),
                "File " + file + " did not expect: " + unexpected);
    }

    @Then("the output file {string} does not contain the line {string}")
    public void theOutputFileDoesNotContainLine(String name, String unexpected) throws IOException {
        Path file = tempDir.resolve(name);
        assertTrue(Files.isRegularFile(file), "Expected file to exist: " + file);
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            assertTrue(!line.equals(unexpected),
                    "File " + file + " did not expect line: " + unexpected);
        }
    }

    @Then("the output file {string} does not exist")
    public void theOutputFileDoesNotExist(String name) {
        Path file = tempDir.resolve(name);
        assertTrue(!Files.exists(file), "Expected file not to exist: " + file);
    }

    @Then("the output file {string} contains PDF text {string}")
    public void theOutputFileContainsPdfText(String name, String expected) throws IOException {
        Path file = tempDir.resolve(name);
        assertTrue(Files.isRegularFile(file), "Expected file to exist: " + file);
        try (PDDocument document = PDDocument.load(file.toFile())) {
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains(expected),
                    "PDF text did not contain: " + expected + "\nActual:\n" + text);
        }
    }

    @Then("the feature file list contains {string}")
    public void theFeatureFileListContains(String name) {
        boolean found = foundFiles.stream()
                .anyMatch(path -> path.getFileName().toString().equals(name));
        if (!found) {
            fail("Expected feature file list to contain " + name + " but got " + foundFiles);
        }
    }

    @Then("the feature file list does not contain {string}")
    public void theFeatureFileListDoesNotContain(String name) {
        boolean found = foundFiles.stream()
                .anyMatch(path -> path.getFileName().toString().equals(name));
        if (found) {
            fail("Expected feature file list not to contain " + name + " but got " + foundFiles);
        }
    }
}
