package com.github.whittlec.testplans.cli;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CliSteps {

    private Path tempDir;
    private int exitCode;
    private String standardOut;
    private String standardError;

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

    @Given("a temporary working directory with feature file {string} containing:")
    public void aTemporaryWorkingDirectoryWithFeatureFile(String name, String content) throws IOException {
        tempDir = Files.createTempDirectory("test-plans-cli");
        aFeatureFileContaining(name, content);
    }

    @Given("a feature file {string} containing:")
    public void aFeatureFileContaining(String name, String content) throws IOException {
        writeFile(tempDir.resolve(name), content);
    }

    @Given("an empty directory {string}")
    public void anEmptyDirectory(String name) throws IOException {
        Files.createDirectories(tempDir.resolve(name));
    }

    private void writeFile(Path path, String content) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(path, content.getBytes(StandardCharsets.UTF_8));
    }

    @When("I run the CLI with arguments:")
    public void runCli(DataTable dataTable) throws IOException {
        List<String> args = new ArrayList<>();
        for (List<String> row : dataTable.asLists()) {
            for (String cell : row) {
                String value = cell == null ? "" : cell.trim();
                if (!value.isEmpty()) {
                    args.add(resolve(value));
                }
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        PrintStream outStream = new PrintStream(out, true, StandardCharsets.UTF_8.name());
        PrintStream errStream = new PrintStream(err, true, StandardCharsets.UTF_8.name());

        exitCode = Main.run(args.toArray(new String[0]), outStream, errStream);
        standardOut = new String(out.toByteArray(), StandardCharsets.UTF_8);
        standardError = new String(err.toByteArray(), StandardCharsets.UTF_8);
    }

    private String resolve(String value) {
        return value.replace("${tmp}", tempDir.toString());
    }

    @Then("the exit code is {int}")
    public void theExitCodeIs(int expected) {
        assertEquals(expected, exitCode,
                "stdout: " + standardOut + "\nstderr: " + standardError);
    }

    @Then("standard output starts with {string}")
    public void standardOutputStartsWith(String expected) {
        assertTrue(standardOut.startsWith(expected),
                "Standard output did not start with: " + expected + "\nActual:\n" + standardOut);
    }

    @Then("standard output contains {string}")
    public void standardOutputContains(String expected) {
        assertTrue(standardOut.contains(expected),
                "Standard output did not contain: " + expected + "\nActual:\n" + standardOut);
    }

    @Then("standard output does not contain {string}")
    public void standardOutputDoesNotContain(String unexpected) {
        assertFalse(standardOut.contains(unexpected),
                "Standard output did not expect: " + unexpected + "\nActual:\n" + standardOut);
    }

    @Then("standard error contains {string}")
    public void standardErrorContains(String expected) {
        assertTrue(standardError.contains(expected),
                "Standard error did not contain: " + expected + "\nActual:\n" + standardError);
    }

    @Then("the file {string} contains {string}")
    public void theFileContains(String path, String expected) throws IOException {
        Path file = Paths.get(resolve(path));
        assertTrue(Files.isRegularFile(file), "Expected file to exist: " + file);
        String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        assertTrue(content.contains(expected),
                "File " + file + " did not contain: " + expected + "\nActual:\n" + content);
    }

    @Then("the file {string} does not contain {string}")
    public void theFileDoesNotContain(String path, String unexpected) throws IOException {
        Path file = Paths.get(resolve(path));
        assertTrue(Files.isRegularFile(file), "Expected file to exist: " + file);
        String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        assertTrue(!content.contains(unexpected),
                "File " + file + " did not expect: " + unexpected);
    }

    @Then("the file {string} does not contain the line {string}")
    public void theFileDoesNotContainLine(String path, String unexpected) throws IOException {
        Path file = Paths.get(resolve(path));
        assertTrue(Files.isRegularFile(file), "Expected file to exist: " + file);
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            assertTrue(!line.equals(unexpected),
                    "File " + file + " did not expect line: " + unexpected);
        }
    }

    @Then("the file {string} does not exist")
    public void theFileDoesNotExist(String path) {
        Path file = Paths.get(resolve(path));
        assertFalse(Files.exists(file), "Expected file not to exist: " + file);
    }

    @Then("the file {string} starts with {string}")
    public void theFileStartsWith(String path, String expected) throws IOException {
        Path file = Paths.get(resolve(path));
        assertTrue(Files.isRegularFile(file), "Expected file to exist: " + file);
        String content = new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1);
        assertTrue(content.startsWith(expected),
                "File " + file + " did not start with: " + expected);
    }

    @Then("the PDF file {string} contains text {string}")
    public void thePdfFileContainsText(String path, String expected) throws IOException {
        Path file = Paths.get(resolve(path));
        assertTrue(Files.isRegularFile(file), "Expected file to exist: " + file);
        try (PDDocument document = PDDocument.load(file.toFile())) {
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains(expected),
                    "PDF text did not contain: " + expected + "\nActual:\n" + text);
        }
    }
}
