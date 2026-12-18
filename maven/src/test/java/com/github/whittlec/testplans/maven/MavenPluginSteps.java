package com.github.whittlec.testplans.maven;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.maven.model.Model;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MavenPluginSteps {

    private Path tempDir;
    private GenerateTestPlanMojo mojo;
    private Exception error;
    private final List<String> logMessages = new ArrayList<>();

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

    @Given("a temporary project directory with feature file {string} containing:")
    public void aTemporaryProjectDirectoryWithFeatureFile(String name, String content) throws Exception {
        tempDir = Files.createTempDirectory("test-plans-maven");
        aFeatureFileContaining(name, content);
        mojo = new GenerateTestPlanMojo();
        mojo.setLog(new CapturingLog());
        setField("features", new File(tempDir.toFile(), "src/test/resources"));
        setField("outputDirectory", new File(tempDir.toFile(), "target/test-plans"));
        setField("fileName", "test-plan");
        setField("format", "markdown");
        setField("sourceFormat", "markdown");
        setField("title", null);
        setField("project", newProject("Demo Project", "demo"));
        setField("perFeature", false);
        setField("includeTags", null);
        setField("excludeTags", null);
        setField("skip", false);
    }

    @Given("the Maven project has name {string} and artifactId {string}")
    public void theMavenProjectHasNameAndArtifactId(String name, String artifactId) throws Exception {
        setField("project", newProject(name, artifactId));
    }

    @Given("the Maven project has no name and artifactId {string}")
    public void theMavenProjectHasNoName(String artifactId) throws Exception {
        setField("project", newProject(null, artifactId));
    }

    private static MavenProject newProject(String name, String artifactId) {
        Model model = new Model();
        model.setArtifactId(artifactId);
        model.setName(name);
        return new MavenProject(model);
    }

    @Given("a feature file {string} containing:")
    public void aFeatureFileContaining(String name, String content) throws IOException {
        Path path = tempDir.resolve("src/test/resources").resolve(name);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(path, content.getBytes(StandardCharsets.UTF_8));
    }

    @Given("an empty directory {string}")
    public void anEmptyDirectory(String name) throws IOException {
        Files.createDirectories(tempDir.resolve(name));
    }

    @Given("the plugin parameter {string} is set to {string}")
    public void setPluginParameter(String name, String value) throws Exception {
        String resolved = resolve(value);
        if ("features".equals(name) || "outputDirectory".equals(name)) {
            setField(name, new File(resolved));
        } else if ("skip".equals(name) || "perFeature".equals(name)) {
            setField(name, Boolean.parseBoolean(resolved));
        } else {
            setField(name, resolved);
        }
    }

    private void setField(String name, Object value) throws Exception {
        Field field = GenerateTestPlanMojo.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(mojo, value);
    }

    @When("I run the plugin goal")
    public void runPluginGoal() {
        error = null;
        logMessages.clear();
        try {
            mojo.execute();
        } catch (Exception e) {
            error = e;
        }
    }

    private String resolve(String value) {
        return value.replace("${tmp}", tempDir.toString());
    }

    @Then("the plugin succeeds")
    public void thePluginSucceeds() {
        assertNull(error, "Expected plugin to succeed but got: " + error);
    }

    @Then("the plugin fails with an error")
    public void thePluginFailsWithAnError() {
        assertNotNull(error, "Expected plugin to fail");
    }

    @Then("the error message mentions {string}")
    public void theErrorMessageMentions(String expected) {
        assertNotNull(error, "Expected an error");
        assertNotNull(error.getMessage(), "Error message is missing");
        assertTrue(error.getMessage().contains(expected),
                "Error message did not contain: " + expected + "\nActual: " + error.getMessage());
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

    @Then("the build log contains {string}")
    public void theBuildLogContains(String expected) {
        String resolved = resolve(expected);
        for (String message : logMessages) {
            if (message.contains(resolved)) {
                return;
            }
        }
        throw new AssertionError("Build log did not contain: " + resolved + "\nActual: " + logMessages);
    }

    private class CapturingLog implements Log {

        @Override
        public boolean isDebugEnabled() {
            return false;
        }

        @Override
        public void debug(CharSequence content) {
            logMessages.add(String.valueOf(content));
        }

        @Override
        public void debug(CharSequence content, Throwable error) {
            logMessages.add(String.valueOf(content));
        }

        @Override
        public void debug(Throwable error) {
            logMessages.add(String.valueOf(error));
        }

        @Override
        public boolean isInfoEnabled() {
            return true;
        }

        @Override
        public void info(CharSequence content) {
            logMessages.add(String.valueOf(content));
        }

        @Override
        public void info(CharSequence content, Throwable error) {
            logMessages.add(String.valueOf(content));
        }

        @Override
        public void info(Throwable error) {
            logMessages.add(String.valueOf(error));
        }

        @Override
        public boolean isWarnEnabled() {
            return true;
        }

        @Override
        public void warn(CharSequence content) {
            logMessages.add(String.valueOf(content));
        }

        @Override
        public void warn(CharSequence content, Throwable error) {
            logMessages.add(String.valueOf(content));
        }

        @Override
        public void warn(Throwable error) {
            logMessages.add(String.valueOf(error));
        }

        @Override
        public boolean isErrorEnabled() {
            return true;
        }

        @Override
        public void error(CharSequence content) {
            logMessages.add(String.valueOf(content));
        }

        @Override
        public void error(CharSequence content, Throwable error) {
            logMessages.add(String.valueOf(content));
        }

        @Override
        public void error(Throwable error) {
            logMessages.add(String.valueOf(error));
        }
    }
}
