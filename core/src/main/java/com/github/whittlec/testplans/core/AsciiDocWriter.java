package com.github.whittlec.testplans.core;

import java.util.List;

final class AsciiDocWriter extends AbstractWriter {

    @Override
    protected void writeTitle(String text) {
        out.append("= ").append(escapeText(text)).append("\n\n");
    }

    @Override
    protected void writeHeading(int level, String text) {
        for (int i = 0; i < level; i++) {
            out.append('=');
        }
        out.append(' ').append(escapeText(text)).append("\n\n");
    }

    @Override
    protected void writeParagraph(String text) {
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            out.append(escapeLineStart(escapeText(lines[i])));
            if (i < lines.length - 1) {
                out.append(" +\n");
            }
        }
        out.append("\n\n");
    }

    @Override
    protected void writeStep(String keyword, String text) {
        out.append("* *").append(escapeText(keyword)).append('*');
        if (!text.isEmpty()) {
            out.append(' ').append(escapeText(text));
        }
        out.append('\n');
    }

    @Override
    protected void writeCodeBlock(String content) {
        if (isStepContinuation()) {
            out.append("+\n");
        }
        String delimiter = "....";
        while (content.contains(delimiter)) {
            delimiter = delimiter + ".";
        }
        out.append(delimiter).append('\n')
                .append(content).append('\n')
                .append(delimiter).append("\n\n");
    }

    @Override
    protected void writeTable(List<String> header, List<List<String>> rows) {
        if (isStepContinuation()) {
            out.append("+\n");
        }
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
                out.append(escapeCell(cells.get(i)));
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
                    .append(escapeText(labels.get(i))).append(">>\n");
        }
        out.append('\n');
    }

    private static String escapeCell(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.replace("\r\n", " ").replace("\n", " ").trim();
        return escapeText(normalized);
    }

    private static String escapeLineStart(String line) {
        if (line.isEmpty()) {
            return line;
        }
        char first = line.charAt(0);
        if (first == '=' || first == '.' || first == ':' || first == '-') {
            return "&#" + (int) first + ";" + line.substring(1);
        }
        if (first == '/' && line.startsWith("//")) {
            return "&#47;" + line.substring(1);
        }
        if (Character.isDigit(first)) {
            int index = 0;
            while (index < line.length() && Character.isDigit(line.charAt(index))) {
                index++;
            }
            if (index < line.length() && line.charAt(index) == '.'
                    && index + 1 < line.length()
                    && Character.isWhitespace(line.charAt(index + 1))) {
                return "&#" + (int) first + ";" + line.substring(1);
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
                    result.append("&#38;");
                    break;
                case '<':
                    result.append("&#60;");
                    break;
                case '>':
                    result.append("&#62;");
                    break;
                case '*':
                    result.append("&#42;");
                    break;
                case '_':
                    result.append("&#95;");
                    break;
                case '`':
                    result.append("&#96;");
                    break;
                case '#':
                    result.append("&#35;");
                    break;
                case '^':
                    result.append("&#94;");
                    break;
                case '~':
                    result.append("&#126;");
                    break;
                case '+':
                    result.append("&#43;");
                    break;
                case '{':
                    result.append("&#123;");
                    break;
                case '}':
                    result.append("&#125;");
                    break;
                case '[':
                    result.append("&#91;");
                    break;
                case ']':
                    result.append("&#93;");
                    break;
                case '|':
                    result.append("&#124;");
                    break;
                case '\\':
                    result.append("&#92;");
                    break;
                case ':':
                    if (i + 2 < text.length()
                            && text.charAt(i + 1) == '/'
                            && text.charAt(i + 2) == '/') {
                        result.append("&#58;");
                    } else {
                        result.append(current);
                    }
                    break;
                default:
                    result.append(current);
                    break;
            }
        }
        return result.toString();
    }
}
