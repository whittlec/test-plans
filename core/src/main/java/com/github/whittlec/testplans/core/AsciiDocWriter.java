package com.github.whittlec.testplans.core;

import java.util.List;

final class AsciiDocWriter extends AbstractWriter {

    @Override
    protected void writeTitle(String text) {
        out.append("= ").append(text).append("\n\n");
    }

    @Override
    protected void writeHeading(int level, String text) {
        for (int i = 0; i < level; i++) {
            out.append('=');
        }
        out.append(' ').append(text).append("\n\n");
    }

    @Override
    protected void writeParagraph(String text) {
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            out.append(lines[i]);
            if (i < lines.length - 1) {
                out.append(" +\n");
            }
        }
        out.append("\n\n");
    }

    @Override
    protected void writeStep(String keyword, String text) {
        out.append("* *").append(keyword).append('*');
        if (!text.isEmpty()) {
            out.append(' ').append(text);
        }
        out.append('\n');
    }

    @Override
    protected void writeCodeBlock(String content) {
        out.append("....\n")
                .append(content).append('\n')
                .append("....\n\n");
    }

    @Override
    protected void writeTable(List<String> header, List<List<String>> rows) {
        out.append("[%header]\n|===\n");
        appendRow(header, header.size());
        for (List<String> row : rows) {
            appendRow(row, header.size());
        }
        out.append("|===\n\n");
    }

    private void appendRow(List<String> cells, int columns) {
        for (int i = 0; i < columns; i++) {
            out.append("| ");
            if (i < cells.size()) {
                out.append(DocumentWriter.escapeCell(cells.get(i)));
            }
            if (i < columns - 1) {
                out.append(' ');
            }
        }
        out.append('\n');
    }

    @Override
    protected void writeAnchor(String id) {
        out.append("[[").append(id).append("]]\n");
    }

    @Override
    protected void writeToc(List<String> anchors, List<String> labels) {
        for (int i = 0; i < anchors.size(); i++) {
            out.append("* <<").append(anchors.get(i)).append(',')
                    .append(labels.get(i)).append(">>\n");
        }
        out.append('\n');
    }
}
