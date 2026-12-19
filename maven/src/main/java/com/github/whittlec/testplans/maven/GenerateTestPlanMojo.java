package com.github.whittlec.testplans.maven;

import com.github.whittlec.testplans.core.OutputFormat;
import com.github.whittlec.testplans.core.TagFilter;
import com.github.whittlec.testplans.core.TestPlanGenerator;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.io.File;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

/**
 * Generates a test plan document from the Gherkin feature files of a project.
 */
@Mojo(name = "generate", defaultPhase = LifecyclePhase.PROCESS_TEST_RESOURCES, requiresProject = true)
public class GenerateTestPlanMojo extends AbstractMojo {

    /**
     * Feature file or directory to read. A directory is searched for .feature files.
     */
    @Parameter(defaultValue = "${project.basedir}/src/test/resources",
            property = "testPlans.features", required = true)
    private File features;

    /**
     * Directory for the generated document.
     */
    @Parameter(defaultValue = "${project.build.directory}/test-plans",
            property = "testPlans.outputDirectory", required = true)
    private File outputDirectory;

    /**
     * File name of the generated document, without extension.
     */
    @Parameter(defaultValue = "test-plan", property = "testPlans.fileName", required = true)
    private String fileName;

    /**
     * Output format or a comma-separated list of formats: markdown, asciidoc,
     * html or pdf. Each format writes a file with its own extension. When not
     * set, the format is inferred from a known fileName extension. An unknown
     * fileName extension is an error. A fileName without an extension uses
     * markdown.
     */
    @Parameter(property = "testPlans.format")
    private String format;

    /**
     * Source format for HTML and PDF output: markdown or asciidoc.
     */
    @Parameter(defaultValue = "markdown", property = "testPlans.sourceFormat")
    private String sourceFormat;

    /**
     * Title of the generated document. Defaults to the project name, or the
     * artifactId when the project name is missing. Not used with perFeature.
     */
    @Parameter(property = "testPlans.title")
    private String title;

    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    private MavenProject project;

    /**
     * Write one file per feature file instead of one combined file.
     */
    @Parameter(defaultValue = "false", property = "testPlans.perFeature")
    private boolean perFeature;

    /**
     * Cucumber tag expression to include, for example {@code @smoke and not @slow}.
     * Tags may be written with or without a leading @. A comma-separated list
     * is treated as {@code or}.
     */
    @Parameter(property = "testPlans.includeTags")
    private String includeTags;

    /**
     * Cucumber tag expression to exclude, for example {@code @wip or @slow}.
     * Tags may be written with or without a leading @. A comma-separated list
     * is treated as {@code or}.
     */
    @Parameter(property = "testPlans.excludeTags")
    private String excludeTags;

    /**
     * Skip the generation.
     */
    @Parameter(defaultValue = "false", property = "testPlans.skip")
    private boolean skip;

    @Override
    public void execute() throws MojoExecutionException {
        if (skip) {
            getLog().info("Test plan generation is skipped.");
            return;
        }

        try {
            boolean inferFormat = format == null || format.trim().isEmpty();
            OutputFormat inferredFormat = null;
            List<OutputFormat> outputFormats;
            if (inferFormat) {
                if (perFeature) {
                    outputFormats = Collections.singletonList(OutputFormat.MARKDOWN);
                } else {
                    inferredFormat = OutputFormat.fromFileName(fileName);
                    if (inferredFormat != null) {
                        outputFormats = Collections.singletonList(inferredFormat);
                    } else if (OutputFormat.extensionOf(fileName) != null) {
                        throw new IllegalArgumentException(
                                "Cannot infer format from fileName '" + fileName
                                        + "'. Specify a format with the format parameter.");
                    } else {
                        outputFormats = Collections.singletonList(OutputFormat.MARKDOWN);
                    }
                }
            } else {
                outputFormats = OutputFormat.parseList(format);
            }
            OutputFormat parsedSourceFormat = OutputFormat.parse(sourceFormat);
            if (!parsedSourceFormat.isMarkup()) {
                throw new IllegalArgumentException("Source format must be markdown or asciidoc.");
            }
            List<Path> featureFiles = TestPlanGenerator.findFeatureFiles(features.toPath());
            if (featureFiles.isEmpty()) {
                getLog().warn("No .feature files found in " + features);
                return;
            }

            String documentTitle = documentTitle();
            TagFilter tagFilter = TagFilter.of(includeTags, excludeTags);
            TestPlanGenerator generator = new TestPlanGenerator();
            for (OutputFormat outputFormat : outputFormats) {
                if (perFeature) {
                    List<Path> written = generator.writePerFeature(featureFiles, outputFormat,
                            parsedSourceFormat, outputDirectory.toPath(), tagFilter);
                    getLog().info("Wrote " + written.size()
                            + " test plan file(s) to " + outputDirectory);
                } else {
                    Path outputFile = inferredFormat != null
                            ? new File(outputDirectory, fileName).toPath()
                            : new File(outputDirectory,
                                    fileName + "." + outputFormat.getExtension()).toPath();
                    generator.write(featureFiles, outputFormat, documentTitle, parsedSourceFormat,
                            outputFile, tagFilter);
                    getLog().info("Wrote test plan with " + featureFiles.size()
                            + " feature file(s) to " + outputFile);
                }
            }
        } catch (RuntimeException e) {
            throw new MojoExecutionException(e.getMessage(), e);
        }
    }

    private String documentTitle() {
        if (title != null && !title.trim().isEmpty()) {
            return title;
        }
        if (project != null) {
            String name = project.getName();
            if (name != null && !name.trim().isEmpty()) {
                return name;
            }
            String artifactId = project.getArtifactId();
            if (artifactId != null && !artifactId.trim().isEmpty()) {
                return artifactId;
            }
        }
        return TestPlanGenerator.DEFAULT_TITLE;
    }
}
