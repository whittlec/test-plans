package com.github.whittlec.testplans.core;

import io.cucumber.messages.types.Background;
import io.cucumber.messages.types.Examples;
import io.cucumber.messages.types.Feature;
import io.cucumber.messages.types.FeatureChild;
import io.cucumber.messages.types.GherkinDocument;
import io.cucumber.messages.types.Rule;
import io.cucumber.messages.types.RuleChild;
import io.cucumber.messages.types.Scenario;
import io.cucumber.messages.types.Step;
import io.cucumber.messages.types.TableCell;
import io.cucumber.messages.types.TableRow;
import io.cucumber.messages.types.Tag;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Renders parsed Gherkin documents into a test plan document.
 */
final class TestPlanRenderer {

    String render(List<GherkinDocument> documents, OutputFormat format, String title) {
        return render(documents, format, title, true);
    }

    String render(List<GherkinDocument> documents, OutputFormat format, String title,
                  boolean includeFeatureHeadings) {
        DocumentWriter writer = format.createWriter();
        writer.title(title);

        List<Feature> features = new ArrayList<>();
        for (GherkinDocument document : documents) {
            Optional<Feature> feature = document.getFeature();
            if (feature.isPresent()) {
                features.add(feature.get());
            }
        }

        if (includeFeatureHeadings && !features.isEmpty()) {
            List<String> anchors = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < features.size(); i++) {
                anchors.add("feature-" + (i + 1));
                labels.add(features.get(i).getName());
            }
            writer.heading(2, "Contents");
            writer.toc(anchors, labels);
            for (int i = 0; i < features.size(); i++) {
                writer.anchor(anchors.get(i));
                renderFeature(writer, features.get(i), true);
            }
        } else {
            for (Feature feature : features) {
                renderFeature(writer, feature, includeFeatureHeadings);
            }
        }
        return writer.finish();
    }

    private void renderFeature(DocumentWriter writer, Feature feature, boolean includeHeading) {
        if (includeHeading) {
            writer.heading(2, feature.getName());
        }
        renderTags(writer, feature.getTags());
        writer.paragraph(feature.getDescription());
        for (FeatureChild child : feature.getChildren()) {
            if (child.getBackground().isPresent()) {
                renderBackground(writer, 3, child.getBackground().get());
            } else if (child.getScenario().isPresent()) {
                renderScenario(writer, 3, child.getScenario().get());
            } else if (child.getRule().isPresent()) {
                renderRule(writer, child.getRule().get());
            }
        }
    }

    private void renderRule(DocumentWriter writer, Rule rule) {
        writer.heading(3, "Rule: " + rule.getName());
        renderTags(writer, rule.getTags());
        writer.paragraph(rule.getDescription());
        for (RuleChild child : rule.getChildren()) {
            if (child.getBackground().isPresent()) {
                renderBackground(writer, 4, child.getBackground().get());
            } else if (child.getScenario().isPresent()) {
                renderScenario(writer, 4, child.getScenario().get());
            }
        }
    }

    private void renderBackground(DocumentWriter writer, int level, Background background) {
        String name = background.getName();
        String heading = name == null || name.trim().isEmpty()
                ? "Background"
                : "Background: " + name.trim();
        writer.heading(level, heading);
        writer.paragraph(background.getDescription());
        renderSteps(writer, background.getSteps());
    }

    private void renderScenario(DocumentWriter writer, int level, Scenario scenario) {
        String name = scenario.getName();
        String heading = name == null || name.trim().isEmpty()
                ? scenario.getKeyword()
                : name.trim();
        writer.heading(level, heading);
        renderTags(writer, scenario.getTags());
        writer.paragraph(scenario.getDescription());
        renderSteps(writer, scenario.getSteps());
        for (Examples examples : scenario.getExamples()) {
            renderExamples(writer, level + 1, examples);
        }
    }

    private void renderExamples(DocumentWriter writer, int level, Examples examples) {
        String name = examples.getName();
        String heading = name == null || name.trim().isEmpty()
                ? "Examples"
                : "Examples: " + name.trim();
        writer.heading(level, heading);
        renderTags(writer, examples.getTags());
        writer.paragraph(examples.getDescription());
        Optional<TableRow> header = examples.getTableHeader();
        if (header.isPresent()) {
            writer.table(cells(header.get()), rows(examples.getTableBody()));
        }
    }

    private void renderSteps(DocumentWriter writer, List<Step> steps) {
        for (Step step : steps) {
            writer.step(step.getKeyword().trim(), step.getText());
            if (step.getDocString().isPresent()) {
                writer.codeBlock(step.getDocString().get().getContent());
            }
            if (step.getDataTable().isPresent()) {
                List<TableRow> rows = step.getDataTable().get().getRows();
                if (!rows.isEmpty()) {
                    List<TableRow> body = rows.subList(1, rows.size());
                    writer.table(cells(rows.get(0)), rows(body));
                }
            }
        }
    }

    private void renderTags(DocumentWriter writer, List<Tag> tags) {
        if (tags == null || tags.isEmpty()) {
            return;
        }
        String joined = tags.stream()
                .map(Tag::getName)
                .collect(Collectors.joining(", "));
        writer.paragraph("Tags: " + joined);
    }

    private List<String> cells(TableRow row) {
        List<String> values = new ArrayList<>();
        for (TableCell cell : row.getCells()) {
            values.add(cell.getValue());
        }
        return values;
    }

    private List<List<String>> rows(List<TableRow> tableRows) {
        List<List<String>> values = new ArrayList<>();
        for (TableRow row : tableRows) {
            values.add(cells(row));
        }
        return values;
    }
}
