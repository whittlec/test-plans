package com.github.whittlec.testplans.core;

import java.util.List;

final class MarkdownWriter extends AbstractWriter {

    @Override
    protected void writeTitle(String text) {
        out.append("# ").append(escapeText(text)).append("\n\n");
    }

    @Override
    protected void writeHeading(int level, String text) {
        for (int i = 0; i < level; i++) {
            out.append('#');
        }
        out.append(' ').append(escapeText(text)).append("\n\n");
    }

    @Override
    protected void writeParagraph(String text) {
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            out.append(escapeLineStart(escapeText(lines[i])));
            if (i < lines.length - 1) {
                out.append("  \n");
            }
        }
        out.append("\n\n");
    }

    @Override
    protected void writeStep(String keyword, String text) {
        out.append("* **").append(escapeText(keyword)).append("**");
        if (!text.isEmpty()) {
            out.append(' ').append(escapeText(text));
        }
        out.append('\n');
    }

    @Override
    protected void writeCodeBlock(String content) {
        String indent = isStepContinuation() ? "  " : "";
        String fence = "```";
        while (content.contains(fence)) {
            fence = fence + "`";
        }
        out.append(indent).append(fence).append('\n');
        String normalized = content.replace("\r\n", "\n");
        for (String line : normalized.split("\n", -1)) {
            if (line.isEmpty()) {
                out.append('\n');
            } else {
                out.append(indent).append(line).append('\n');
            }
        }
        out.append(indent).append(fence).append("\n\n");
    }

    @Override
    protected void writeTable(List<String> header, List<List<String>> rows) {
        String indent = isStepContinuation() ? "  " : "";
        out.append(indent).append("| ");
        for (int i = 0; i < header.size(); i++) {
            if (i > 0) {
                out.append(" | ");
            }
            out.append(escapeCell(header.get(i)));
        }
        out.append(" |\n").append(indent).append("|");
        for (int i = 0; i < header.size(); i++) {
            out.append(" --- |");
        }
        out.append('\n');
        for (List<String> row : rows) {
            out.append(indent).append("| ");
            for (int i = 0; i < header.size(); i++) {
                if (i > 0) {
                    out.append(" | ");
                }
                out.append(i < row.size() ? escapeCell(row.get(i)) : "");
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
            out.append("* [").append(escapeText(labels.get(i))).append("](#")
                    .append(anchors.get(i)).append(")\n");
        }
        out.append('\n');
    }

    private static String escapeCell(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.replace("\r\n", " ").replace("\n", " ").trim();
        return escapeText(normalized).replace("|", "\\|");
    }

    private static String escapeLineStart(String line) {
        if (line.isEmpty()) {
            return line;
        }
        char first = line.charAt(0);
        if (first == '-' || first == '+' || first == '=') {
            return "\\" + line;
        }
        if (Character.isDigit(first)) {
            int index = 0;
            while (index < line.length() && Character.isDigit(line.charAt(index))) {
                index++;
            }
            if (index < line.length()
                    && (line.charAt(index) == '.' || line.charAt(index) == ')')
                    && index + 1 < line.length()
                    && Character.isWhitespace(line.charAt(index + 1))) {
                return line.substring(0, index) + "\\" + line.substring(index);
            }
        }
        return line;
    }

    private static String escapeText(String text) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);
            switch (current) {
                case '&':
                    result.append("&amp;");
                    break;
                case '<':
                    result.append("&lt;");
                    break;
                case '>':
                    result.append("&gt;");
                    break;
                case '\\':
                    result.append("\\\\");
                    break;
                case '*':
                    result.append("\\*");
                    break;
                case '_':
                    result.append("\\_");
                    break;
                case '`':
                    result.append("\\`");
                    break;
                case '[':
                    result.append("\\[");
                    break;
                case ']':
                    result.append("\\]");
                    break;
                case '#':
                    result.append("\\#");
                    break;
                case '~':
                    result.append("\\~");
                    break;
                default:
                    result.append(current);
                    break;
            }
        }
        return result.toString();
    }
}
