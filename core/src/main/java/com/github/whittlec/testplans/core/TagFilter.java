package com.github.whittlec.testplans.core;

import io.cucumber.messages.types.Feature;
import io.cucumber.messages.types.FeatureChild;
import io.cucumber.messages.types.GherkinDocument;
import io.cucumber.messages.types.Rule;
import io.cucumber.messages.types.RuleChild;
import io.cucumber.messages.types.Scenario;
import io.cucumber.messages.types.Tag;
import io.cucumber.tagexpressions.Expression;
import io.cucumber.tagexpressions.TagExpressionException;
import io.cucumber.tagexpressions.TagExpressionParser;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Selects features and scenarios by Gherkin tag. Include and exclude values are
 * Cucumber tag expressions with {@code and}, {@code or}, {@code not} and
 * parentheses. Tags can be written with or without a leading {@code @}, and a
 * comma-separated list is treated as {@code or}. Tags on a feature or rule
 * apply to all scenarios in it.
 */
public final class TagFilter {

    private final List<Expression> includeExpressions;
    private final List<Expression> excludeExpressions;

    private TagFilter(List<Expression> includeExpressions,
                      List<Expression> excludeExpressions) {
        this.includeExpressions = includeExpressions;
        this.excludeExpressions = excludeExpressions;
    }

    public static TagFilter of(String includeTags, String excludeTags) {
        return of(Collections.singletonList(includeTags), Collections.singletonList(excludeTags));
    }

    public static TagFilter of(Collection<String> includeTags, Collection<String> excludeTags) {
        return new TagFilter(parseExpressions(includeTags), parseExpressions(excludeTags));
    }

    public boolean isActive() {
        return !includeExpressions.isEmpty() || !excludeExpressions.isEmpty();
    }

    Optional<GherkinDocument> filter(GherkinDocument document) {
        if (!isActive()) {
            return Optional.of(document);
        }
        Optional<Feature> featureOption = document.getFeature();
        if (!featureOption.isPresent()) {
            return Optional.empty();
        }
        Feature feature = featureOption.get();
        List<String> featureTags = tagNames(feature.getTags());

        List<FeatureChild> keptChildren = new ArrayList<>();
        int keptScenarios = 0;
        for (FeatureChild child : feature.getChildren()) {
            if (child.getBackground().isPresent()) {
                keptChildren.add(child);
            } else if (child.getScenario().isPresent()) {
                if (matchesScenario(featureTags, child.getScenario().get())) {
                    keptChildren.add(child);
                    keptScenarios++;
                }
            } else if (child.getRule().isPresent()) {
                Rule rule = child.getRule().get();
                List<String> ruleTags = new ArrayList<>(featureTags);
                ruleTags.addAll(tagNames(rule.getTags()));
                List<RuleChild> keptRuleChildren = new ArrayList<>();
                int ruleScenarios = 0;
                for (RuleChild ruleChild : rule.getChildren()) {
                    if (ruleChild.getBackground().isPresent()) {
                        keptRuleChildren.add(ruleChild);
                    } else if (ruleChild.getScenario().isPresent()) {
                        if (matchesScenario(ruleTags, ruleChild.getScenario().get())) {
                            keptRuleChildren.add(ruleChild);
                            ruleScenarios++;
                        }
                    }
                }
                if (ruleScenarios > 0) {
                    Rule filteredRule = new Rule(rule.getLocation(), rule.getTags(),
                            rule.getKeyword(), rule.getName(), rule.getDescription(),
                            keptRuleChildren, rule.getId());
                    keptChildren.add(FeatureChild.of(filteredRule));
                    keptScenarios += ruleScenarios;
                }
            }
        }
        if (keptScenarios == 0) {
            return Optional.empty();
        }
        Feature filteredFeature = new Feature(feature.getLocation(), feature.getTags(),
                feature.getLanguage(), feature.getKeyword(), feature.getName(),
                feature.getDescription(), keptChildren);
        return Optional.of(new GherkinDocument(document.getUri().orElse(null),
                filteredFeature, document.getComments()));
    }

    private boolean matchesScenario(List<String> inheritedTags, Scenario scenario) {
        List<String> tags = new ArrayList<>(inheritedTags);
        tags.addAll(tagNames(scenario.getTags()));
        return matches(tags);
    }

    private boolean matches(List<String> tags) {
        if (isExcluded(tags)) {
            return false;
        }
        if (includeExpressions.isEmpty()) {
            return true;
        }
        for (Expression expression : includeExpressions) {
            if (expression.evaluate(tags)) {
                return true;
            }
        }
        return false;
    }

    private boolean isExcluded(List<String> tags) {
        for (Expression expression : excludeExpressions) {
            if (expression.evaluate(tags)) {
                return true;
            }
        }
        return false;
    }

    private static List<String> tagNames(List<Tag> tags) {
        List<String> names = new ArrayList<>();
        if (tags != null) {
            for (Tag tag : tags) {
                String name = tag.getName();
                names.add(name.startsWith("@") ? name : "@" + name);
            }
        }
        return names;
    }

    private static List<Expression> parseExpressions(Collection<String> values) {
        List<Expression> expressions = new ArrayList<>();
        if (values == null) {
            return expressions;
        }
        for (String value : values) {
            if (value == null) {
                continue;
            }
            String normalized = normalizeExpression(value);
            if (normalized.isEmpty()) {
                continue;
            }
            try {
                expressions.add(TagExpressionParser.parse(normalized));
            } catch (TagExpressionException e) {
                throw new IllegalArgumentException(
                        "Invalid tag expression '" + value + "': " + e.getMessage(), e);
            }
        }
        return expressions;
    }

    private static String normalizeExpression(String value) {
        String input = value.replace(",", " or ").trim();
        if (input.isEmpty()) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        int index = 0;
        while (index < input.length()) {
            char current = input.charAt(index);
            if (Character.isWhitespace(current) || current == '(' || current == ')') {
                result.append(current);
                index++;
                continue;
            }
            int start = index;
            while (index < input.length()) {
                char next = input.charAt(index);
                if (Character.isWhitespace(next) || next == '(' || next == ')') {
                    break;
                }
                index++;
            }
            String token = input.substring(start, index);
            if (token.equals("and") || token.equals("or") || token.equals("not")) {
                result.append(token);
            } else if (token.startsWith("@")) {
                result.append(token);
            } else {
                result.append('@').append(token);
            }
        }
        return result.toString();
    }
}
