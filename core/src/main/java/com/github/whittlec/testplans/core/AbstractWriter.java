package com.github.whittlec.testplans.core;

import java.util.List;

/**
 * Shared logic for the document writers. It keeps consecutive steps in one list.
 */
abstract class AbstractWriter implements DocumentWriter {

    protected final StringBuilder out = new StringBuilder();
    private boolean inSteps;
    private boolean stepContinuation;

    protected final boolean isStepContinuation() {
        return stepContinuation;
    }

    private void closeSteps() {
        if (inSteps) {
            out.append('\n');
            inSteps = false;
        }
    }

    @Override
    public final void title(String text) {
        closeSteps();
        writeTitle(text);
    }

    @Override
    public final void heading(int level, String text) {
        closeSteps();
        writeHeading(level, text);
    }

    @Override
    public final void paragraph(String text) {
        closeSteps();
        String trimmed = text == null ? "" : text.trim();
        if (!trimmed.isEmpty()) {
            writeParagraph(trimmed);
        }
    }

    @Override
    public final void step(String keyword, String text) {
        inSteps = true;
        writeStep(keyword, text);
    }

    @Override
    public final void codeBlock(String content) {
        stepContinuation = inSteps;
        closeSteps();
        writeCodeBlock(content);
        stepContinuation = false;
    }

    @Override
    public final void table(List<String> header, List<List<String>> rows) {
        stepContinuation = inSteps;
        closeSteps();
        writeTable(header, rows);
        stepContinuation = false;
    }

    @Override
    public final void anchor(String id) {
        closeSteps();
        writeAnchor(id);
    }

    @Override
    public final void toc(List<String> anchors, List<String> labels) {
        closeSteps();
        writeToc(anchors, labels);
    }

    @Override
    public final String finish() {
        closeSteps();
        return out.toString();
    }

    protected abstract void writeTitle(String text);

    protected abstract void writeHeading(int level, String text);

    protected abstract void writeParagraph(String text);

    protected abstract void writeStep(String keyword, String text);

    protected abstract void writeCodeBlock(String content);

    protected abstract void writeTable(List<String> header, List<List<String>> rows);

    protected abstract void writeAnchor(String id);

    protected abstract void writeToc(List<String> anchors, List<String> labels);
}
