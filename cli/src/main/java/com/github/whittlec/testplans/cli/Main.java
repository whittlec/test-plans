package com.github.whittlec.testplans.cli;

import com.github.whittlec.testplans.core.OutputFormat;
import com.github.whittlec.testplans.core.TagFilter;
import com.github.whittlec.testplans.core.TestPlanException;
import com.github.whittlec.testplans.core.TestPlanGenerator;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Command line entry point for the test plan generator.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        int status = run(args, System.out, System.err);
        if (status != 0) {
            System.exit(status);
        }
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        List<Path> inputs = new ArrayList<>();
        String output = null;
        List<OutputFormat> formats = new ArrayList<>();
        OutputFormat sourceFormat = OutputFormat.MARKDOWN;
        String title = TestPlanGenerator.DEFAULT_TITLE;
        boolean perFeature = false;
        List<String> includeTags = new ArrayList<>();
        List<String> excludeTags = new ArrayList<>();

        try {
            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                String value = null;
                int equals = arg.indexOf('=');
                if (arg.startsWith("--") && equals > 0) {
                    value = arg.substring(equals + 1);
                    arg = arg.substring(0, equals);
                }
                switch (arg) {
                    case "-h":
                    case "--help":
                        printUsage(out);
                        return 0;
                    case "-i":
                    case "--input":
                        inputs.add(Paths.get(value != null ? value : nextValue(args, ++i, arg)));
                        break;
                    case "-o":
                    case "--output":
                        output = value != null ? value : nextValue(args, ++i, arg);
                        break;
                    case "-f":
                    case "--format":
                        formats.addAll(OutputFormat.parseList(
                                value != null ? value : nextValue(args, ++i, arg)));
                        break;
                    case "-s":
                    case "--source-format":
                        sourceFormat = parseSourceFormat(value != null ? value : nextValue(args, ++i, arg));
                        break;
                    case "-t":
                    case "--title":
                        title = value != null ? value : nextValue(args, ++i, arg);
                        break;
                    case "-p":
                    case "--per-feature":
                        perFeature = true;
                        break;
                    case "-I":
                    case "--include-tags":
                        includeTags.add(value != null ? value : nextValue(args, ++i, arg));
                        break;
                    case "-E":
                    case "--exclude-tags":
                        excludeTags.add(value != null ? value : nextValue(args, ++i, arg));
                        break;
                    default:
                        err.println("Unknown option: " + args[i]);
                        printUsage(err);
                        return 2;
                }
            }

            if (inputs.isEmpty()) {
                inputs.add(Paths.get("."));
            }
            if (formats.isEmpty()) {
                if (perFeature || output == null) {
                    formats.add(OutputFormat.MARKDOWN);
                } else {
                    OutputFormat inferred = OutputFormat.fromFileName(output);
                    if (inferred == null) {
                        throw new IllegalArgumentException(
                                "Cannot infer format from output file '" + output
                                        + "'. Specify a format with -f or --format.");
                    }
                    formats.add(inferred);
                }
            }

            List<Path> features = new ArrayList<>();
            for (Path input : inputs) {
                features.addAll(TestPlanGenerator.findFeatureFiles(input));
            }
            if (features.isEmpty()) {
                err.println("No .feature files found.");
                return 1;
            }

            TagFilter tagFilter = TagFilter.of(includeTags, excludeTags);
            TestPlanGenerator generator = new TestPlanGenerator();
            if (perFeature) {
                if (output == null) {
                    throw new IllegalArgumentException(
                            "Per-feature output requires an output directory (-o).");
                }
                for (OutputFormat format : formats) {
                    generator.writePerFeature(features, format, sourceFormat,
                            Paths.get(output), tagFilter);
                }
                return 0;
            }

            if (formats.size() > 1) {
                if (output == null) {
                    throw new IllegalArgumentException(
                            "Several formats require an output file (-o).");
                }
                String base = stripKnownExtension(output);
                for (OutputFormat format : formats) {
                    byte[] content = generator.generateBytes(features, format, title,
                            sourceFormat, tagFilter);
                    writeOutput(Paths.get(base + "." + format.getExtension()), content);
                }
                return 0;
            }

            OutputFormat format = formats.get(0);
            byte[] content = generator.generateBytes(features, format, title, sourceFormat,
                    tagFilter);

            if (output == null) {
                if (format == OutputFormat.PDF) {
                    throw new IllegalArgumentException("PDF output requires an output file (-o).");
                }
                out.print(new String(content, StandardCharsets.UTF_8));
            } else {
                writeOutput(Paths.get(output), content);
            }
            return 0;
        } catch (IllegalArgumentException | TestPlanException e) {
            err.println("Error: " + e.getMessage());
            return 1;
        } catch (IOException e) {
            err.println("Error: cannot write output: " + e.getMessage());
            return 1;
        }
    }

    private static OutputFormat parseSourceFormat(String value) {
        OutputFormat sourceFormat = OutputFormat.parse(value);
        if (!sourceFormat.isMarkup()) {
            throw new IllegalArgumentException("Source format must be markdown or asciidoc.");
        }
        return sourceFormat;
    }

    private static String stripKnownExtension(String path) {
        String lower = path.toLowerCase(java.util.Locale.ROOT);
        for (OutputFormat format : OutputFormat.values()) {
            String suffix = "." + format.getExtension();
            if (lower.endsWith(suffix)) {
                return path.substring(0, path.length() - suffix.length());
            }
        }
        return path;
    }

    private static String nextValue(String[] args, int index, String option) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Missing value for " + option);
        }
        return args[index];
    }

    private static void writeOutput(Path output, byte[] content) throws IOException {
        Path parent = output.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(output, content);
    }

    private static void printUsage(PrintStream stream) {
        stream.println("Usage: test-plan [options]");
        stream.println();
        stream.println("Writes a readable test plan document from Gherkin feature files.");
        stream.println();
        stream.println("Options:");
        stream.println("  -i, --input <path>          Feature file or directory (repeatable; default: .)");
        stream.println("  -o, --output <file or dir>  Output file, or base path for several formats");
        stream.println("                              (default: standard output)");
        stream.println("  -f, --format <format>       markdown, asciidoc, html or pdf; comma-separated list");
        stream.println("                              (default: from output file extension; markdown for stdout or per-feature)");
        stream.println("  -s, --source-format <fmt>   Source for html or pdf: markdown or asciidoc (default: markdown)");
        stream.println("  -t, --title <title>         Document title (default: Test Plan)");
        stream.println("  -p, --per-feature           Write one file per feature into the output directory");
        stream.println("  -I, --include-tags <expr>   Tag expression to include (repeatable)");
        stream.println("  -E, --exclude-tags <expr>   Tag expression to exclude (repeatable)");
        stream.println("  -h, --help                  Show this help");
    }
}
