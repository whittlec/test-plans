package com.github.whittlec.testplans.core;

import java.util.List;

final class MarkdownWriter extends AbstractWriter {

    @Override
    protected void writeTitle(String text) {
        out.append("# ").append(text).append("\n\n");
    }

    @Override
    protected void writeHeading(int level, String text) {
        for (int i = 0; i < level; i++) {
            out.append('#');
        }
        out.append(' ').append(text).append("\n\n");
    }

    @Override
    protected void writeParagraph(String text) {
        out.append(text).append("\n\n");
    }

    @Override
    protected void writeStep(String keyword, String text) {
        out.append("* **").append(keyword).append("**");
        if (!text.isEmpty()) {
            out.append(' ').append(text);
        }
        out.append('\n');
    }

    @Override
    protected void writeCodeBlock(String content) {
        String fence = "```";
        while (content.contains(fence)) {
            fence = fence + "`";
        }
        out.append(fence).append('\n')
                .append(content).append('\n')
                .append(fence).append("\n\n");
    }

    @Override
    protected void writeTable(List<String> header, List<List<String>> rows) {
        out.append("| ");
        for (int i = 0; i < header.size(); i++) {
            if (i > 0) {
                out.append(" | ");
            }
            out.append(DocumentWriter.escapeCell(header.get(i)));
        }
        out.append(" |\n|");
        for (int i = 0; i < header.size(); i++) {
            out.append(" --- |");
        }
        out.append('\n');
        for (List<String> row : rows) {
            out.append("| ");
            for (int i = 0; i < header.size(); i++) {
                if (i > 0) {
                    out.append(" | ");
                }
                out.append(i < row.size() ? DocumentWriter.escapeCell(row.get(i)) : "");
            }
            out.append(" |\n");
        }
        out.append('\n');
    }

    @Override
    protected void writeAnchor(String id) {
        out.append("<a id=\"").append(id).append("\"></a>\n\n");
    }

    @Override
    protected void writeToc(List<String> anchors, List<String> labels) {
        for (int i = 0; i < anchors.size(); i++) {
            out.append("* [").append(labels.get(i)).append("](#")
                    .append(anchors.get(i)).append(")\n");
        }
        out.append('\n');
    }
}
