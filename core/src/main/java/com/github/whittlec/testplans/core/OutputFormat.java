package com.github.whittlec.testplans.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The document formats that a test plan can be written in.
 */
public enum OutputFormat {
    MARKDOWN("md"),
    ASCIIDOC("adoc"),
    HTML("html"),
    PDF("pdf");

    private static final String FORMAT_HINT = "Use markdown, asciidoc, html or pdf.";

    private final String extension;

    OutputFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    /**
     * Returns true if the format is a markup format that can be converted to HTML or PDF.
     */
    public boolean isMarkup() {
        return this == MARKDOWN || this == ASCIIDOC;
    }

    /**
     * Parses a format name or a common alias, ignoring case.
     *
     * @throws IllegalArgumentException if the value is not a known format
     */
    public static OutputFormat parse(String value) {
        if (value == null) {
            throw new IllegalArgumentException("No format given. " + FORMAT_HINT);
        }
        String key = value.trim().toLowerCase(Locale.ROOT);
        switch (key) {
            case "markdown":
            case "md":
                return MARKDOWN;
            case "asciidoc":
            case "ascii":
            case "adoc":
                return ASCIIDOC;
            case "html":
            case "htm":
                return HTML;
            case "pdf":
                return PDF;
            default:
                throw new IllegalArgumentException("Unknown format '" + value
                        + "'. " + FORMAT_HINT);
        }
    }

    /**
     * Returns the format for a file name with a known extension, ignoring case.
     * Returns null when the file name has no known extension.
     */
    public static OutputFormat fromFileName(String fileName) {
        if (fileName == null) {
            return null;
        }
        String lower = fileName.toLowerCase(Locale.ROOT);
        for (OutputFormat format : values()) {
            if (lower.endsWith("." + format.extension)) {
                return format;
            }
        }
        return null;
    }

    /**
     * Returns the lower-case extension of a file name without the leading dot,
     * or null when the file name has no extension.
     */
    public static String extensionOf(String fileName) {
        if (fileName == null) {
            return null;
        }
        String lower = fileName.toLowerCase(Locale.ROOT);
        int separator = Math.max(lower.lastIndexOf('/'), lower.lastIndexOf('\\'));
        int dot = lower.lastIndexOf('.');
        if (dot <= separator || dot == lower.length() - 1) {
            return null;
        }
        return lower.substring(dot + 1);
    }

    /**
     * Parses a comma-separated list of format names or aliases, ignoring case.
     *
     * @throws IllegalArgumentException if any value is not a known format
     */
    public static List<OutputFormat> parseList(String value) {
        if (value == null) {
            throw new IllegalArgumentException("No format given. " + FORMAT_HINT);
        }
        List<OutputFormat> formats = new ArrayList<>();
        for (String part : value.split(",")) {
            formats.add(parse(part));
        }
        return formats;
    }

    DocumentWriter createWriter() {
        switch (this) {
            case MARKDOWN:
                return new MarkdownWriter();
            case ASCIIDOC:
                return new AsciiDocWriter();
            default:
                throw new IllegalStateException("Not a markup format: " + this);
        }
    }
}
