package com.github.whittlec.testplans.core;

import io.cucumber.gherkin.GherkinParser;
import io.cucumber.messages.types.Envelope;
import io.cucumber.messages.types.GherkinDocument;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Generates test plan documents from Gherkin feature files.
 */
public class TestPlanGenerator {

    public static final String DEFAULT_TITLE = "Test Plan";
    private static final OutputFormat DEFAULT_SOURCE_FORMAT = OutputFormat.MARKDOWN;

    public String generate(List<Path> featureFiles, OutputFormat format) {
        return generate(featureFiles, format, DEFAULT_TITLE, DEFAULT_SOURCE_FORMAT);
    }

    public String generate(List<Path> featureFiles, OutputFormat format, String title) {
        return generate(featureFiles, format, title, DEFAULT_SOURCE_FORMAT);
    }

    public String generate(List<Path> featureFiles, OutputFormat format, String title,
                           OutputFormat sourceFormat) {
        return generate(featureFiles, format, title, sourceFormat, null);
    }

    public String generate(List<Path> featureFiles, OutputFormat format, String title,
                           OutputFormat sourceFormat, TagFilter tagFilter) {
        if (format == OutputFormat.PDF) {
            throw new IllegalArgumentException(
                    "PDF output is binary. Use generateBytes or write.");
        }
        return new String(generateBytes(featureFiles, format, title, sourceFormat, tagFilter),
                StandardCharsets.UTF_8);
    }

    /**
     * Generates a test plan document. Markdown and AsciiDoc output are written in the
     * requested format. HTML and PDF output are converted from the given source format
     * (Markdown or AsciiDoc).
     */
    public byte[] generateBytes(List<Path> featureFiles, OutputFormat format, String title,
                                OutputFormat sourceFormat) {
        return generateBytes(featureFiles, format, title, sourceFormat, null);
    }

    public byte[] generateBytes(List<Path> featureFiles, OutputFormat format, String title,
                                OutputFormat sourceFormat, TagFilter tagFilter) {
        if (format == null) {
            throw new IllegalArgumentException("A format is required.");
        }
        if (featureFiles == null || featureFiles.isEmpty()) {
            throw new TestPlanException("No feature files to process.");
        }

        OutputFormat markupFormat = markupFormatFor(format, sourceFormat);

        List<GherkinDocument> documents = parseAndFilter(featureFiles, tagFilter);
        return render(documents, format, markupFormat, title, true);
    }

    public void write(List<Path> featureFiles, OutputFormat format, String title,
                      OutputFormat sourceFormat, Path outputFile) {
        write(featureFiles, format, title, sourceFormat, outputFile, null);
    }

    public void write(List<Path> featureFiles, OutputFormat format, String title,
                      OutputFormat sourceFormat, Path outputFile, TagFilter tagFilter) {
        writeFile(outputFile,
                generateBytes(featureFiles, format, title, sourceFormat, tagFilter));
    }

    /**
     * Writes one test plan file per feature file into the output directory.
     * Each file is named after its feature file, with the output format extension,
     * and uses the feature name as its title.
     *
     * @return the written files
     */
    public List<Path> writePerFeature(List<Path> featureFiles, OutputFormat format,
                                      OutputFormat sourceFormat, Path outputDirectory) {
        return writePerFeature(featureFiles, format, sourceFormat, outputDirectory, null);
    }

    public List<Path> writePerFeature(List<Path> featureFiles, OutputFormat format,
                                      OutputFormat sourceFormat, Path outputDirectory,
                                      TagFilter tagFilter) {
        if (format == null) {
            throw new IllegalArgumentException("A format is required.");
        }
        if (featureFiles == null || featureFiles.isEmpty()) {
            throw new TestPlanException("No feature files to process.");
        }
        OutputFormat markupFormat = markupFormatFor(format, sourceFormat);

        List<Path> matchedFiles = new ArrayList<>();
        List<GherkinDocument> matchedDocuments = new ArrayList<>();
        for (Path featureFile : featureFiles) {
            GherkinDocument document = parse(featureFile);
            if (tagFilter != null) {
                java.util.Optional<GherkinDocument> filtered = tagFilter.filter(document);
                if (!filtered.isPresent()) {
                    continue;
                }
                document = filtered.get();
            }
            matchedFiles.add(featureFile);
            matchedDocuments.add(document);
        }
        if (matchedDocuments.isEmpty() && tagFilter != null && tagFilter.isActive()) {
            throw new TestPlanException("No features match the tag filter.");
        }

        List<Path> written = new ArrayList<>();
        for (int i = 0; i < matchedDocuments.size(); i++) {
            Path featureFile = matchedFiles.get(i);
            GherkinDocument document = matchedDocuments.get(i);
            String featureTitle = document.getFeature().get().getName();
            if (featureTitle == null || featureTitle.trim().isEmpty()) {
                featureTitle = DEFAULT_TITLE;
            }
            String name = featureFile.getFileName().toString();
            if (name.endsWith(".feature")) {
                name = name.substring(0, name.length() - ".feature".length());
            }
            Path outputFile = outputDirectory.resolve(name + "." + format.getExtension());
            writeFile(outputFile, render(Collections.singletonList(document), format, markupFormat, featureTitle, false));
            written.add(outputFile);
        }
        return written;
    }

    private List<GherkinDocument> parseAndFilter(List<Path> featureFiles, TagFilter tagFilter) {
        List<GherkinDocument> documents = new ArrayList<>();
        for (Path featureFile : featureFiles) {
            GherkinDocument document = parse(featureFile);
            if (tagFilter != null) {
                java.util.Optional<GherkinDocument> filtered = tagFilter.filter(document);
                if (!filtered.isPresent()) {
                    continue;
                }
                document = filtered.get();
            }
            documents.add(document);
        }
        if (documents.isEmpty() && tagFilter != null && tagFilter.isActive()) {
            throw new TestPlanException("No features match the tag filter.");
        }
        return documents;
    }

    private static OutputFormat markupFormatFor(OutputFormat format, OutputFormat sourceFormat) {
        if (format.isMarkup()) {
            return format;
        }
        if (sourceFormat == null || !sourceFormat.isMarkup()) {
            throw new IllegalArgumentException(
                    "Source format must be markdown or asciidoc.");
        }
        return sourceFormat;
    }

    private static byte[] render(List<GherkinDocument> documents, OutputFormat format,
                                 OutputFormat markupFormat, String title,
                                 boolean includeFeatureHeadings) {
        String markup = new TestPlanRenderer().render(documents, markupFormat, title,
                includeFeatureHeadings);

        DocumentConverter converter = new DocumentConverter();
        if (format == OutputFormat.HTML) {
            return converter.toHtml(markup, markupFormat).getBytes(StandardCharsets.UTF_8);
        }
        if (format == OutputFormat.PDF) {
            return converter.toPdf(markup, markupFormat);
        }
        return markup.getBytes(StandardCharsets.UTF_8);
    }

    private static void writeFile(Path outputFile, byte[] content) {
        try {
            Path parent = outputFile.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(outputFile, content);
        } catch (IOException e) {
            throw new TestPlanException("Cannot write " + outputFile + ": " + e.getMessage(), e);
        }
    }

    /**
     * Returns the feature files for the given input. A directory is searched for
     * files that end with {@code .feature}. The result is sorted.
     */
    public static List<Path> findFeatureFiles(Path input) {
        if (input == null || !Files.exists(input)) {
            throw new TestPlanException("Input does not exist: " + input);
        }
        if (!Files.isDirectory(input)) {
            return Collections.singletonList(input);
        }
        try (Stream<Path> paths = Files.walk(input)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".feature"))
                    .sorted(Comparator.comparing(Path::toString))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new TestPlanException("Cannot read directory " + input + ": " + e.getMessage(), e);
        }
    }

    private GherkinDocument parse(Path featureFile) {
        GherkinParser parser = GherkinParser.builder()
                .includeSource(false)
                .includePickles(false)
                .includeGherkinDocument(true)
                .build();

        List<Envelope> envelopes;
        try (Stream<Envelope> stream = parser.parse(featureFile)) {
            envelopes = stream.collect(Collectors.toList());
        } catch (IOException e) {
            throw new TestPlanException("Cannot read " + featureFile + ": " + e.getMessage(), e);
        }

        List<String> errors = new ArrayList<>();
        GherkinDocument document = null;
        for (Envelope envelope : envelopes) {
            if (envelope.getParseError().isPresent()) {
                errors.add(envelope.getParseError().get().getMessage());
            }
            if (envelope.getGherkinDocument().isPresent()) {
                document = envelope.getGherkinDocument().get();
            }
        }
        if (!errors.isEmpty()) {
            throw new TestPlanException("Invalid Gherkin in " + featureFile + ":\n"
                    + String.join("\n", errors));
        }
        if (document == null || !document.getFeature().isPresent()) {
            throw new TestPlanException("No feature found in " + featureFile);
        }
        return document;
    }
}
