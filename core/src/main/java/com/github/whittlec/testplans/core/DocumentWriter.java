package com.github.whittlec.testplans.core;

import java.util.List;

/**
 * Writes the parts of a test plan document in a specific markup format.
 */
interface DocumentWriter {

    void title(String text);

    void heading(int level, String text);

    void paragraph(String text);

    void step(String keyword, String text);

    void codeBlock(String content);

    /**
     * Writes a table. The header is the first row. The rows can be empty.
     */
    void table(List<String> header, List<List<String>> rows);

    String finish();

    static String escapeCell(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("|", "\\|").replace("\r\n", " ").replace("\n", " ").trim();
    }
}
