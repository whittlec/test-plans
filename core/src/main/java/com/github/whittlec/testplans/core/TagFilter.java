package com.github.whittlec.testplans.core;

import io.cucumber.messages.types.Feature;
import io.cucumber.messages.types.FeatureChild;
import io.cucumber.messages.types.GherkinDocument;
import io.cucumber.messages.types.Rule;
import io.cucumber.messages.types.RuleChild;
import io.cucumber.messages.types.Scenario;
import io.cucumber.messages.types.Tag;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Selects features and scenarios by Gherkin tag. Tags can be written with or
 * without a leading {@code @}. When include tags are given, a scenario must have
 * at least one of them. Scenarios with an exclude tag are always removed. Tags
 * on a feature or rule apply to all scenarios in it.
 */
public final class TagFilter {

    private final Set<String> includeTags;
    private final Set<String> excludeTags;

    private TagFilter(Set<String> includeTags, Set<String> excludeTags) {
        this.includeTags = includeTags;
        this.excludeTags = excludeTags;
    }

    public static TagFilter of(String includeTags, String excludeTags) {
        return of(split(includeTags), split(excludeTags));
    }

    public static TagFilter of(Collection<String> includeTags, Collection<String> excludeTags) {
        return new TagFilter(parseTags(includeTags != null
                        ? includeTags : Collections.<String>emptyList()),
                parseTags(excludeTags != null ? excludeTags : Collections.<String>emptyList()));
    }

    public boolean isActive() {
        return !includeTags.isEmpty() || !excludeTags.isEmpty();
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
        if (isExcluded(featureTags)) {
            return Optional.empty();
        }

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
                if (isExcluded(ruleTags)) {
                    continue;
                }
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
        if (isExcluded(tags)) {
            return false;
        }
        if (includeTags.isEmpty()) {
            return true;
        }
        for (String tag : tags) {
            if (includeTags.contains(tag)) {
                return true;
            }
        }
        return false;
    }

    private boolean isExcluded(List<String> tags) {
        for (String tag : tags) {
            if (excludeTags.contains(tag)) {
                return true;
            }
        }
        return false;
    }

    private static List<String> tagNames(List<Tag> tags) {
        List<String> names = new ArrayList<>();
        if (tags != null) {
            for (Tag tag : tags) {
                names.add(normalize(tag.getName()));
            }
        }
        return names;
    }

    private static List<String> split(String value) {
        List<String> values = new ArrayList<>();
        if (value != null) {
            for (String part : value.split(",")) {
                values.add(part);
            }
        }
        return values;
    }

    private static Set<String> parseTags(Collection<String> values) {
        Set<String> tags = new LinkedHashSet<>();
        for (String value : values) {
            if (value == null) {
                continue;
            }
            for (String part : value.split(",")) {
                String tag = normalize(part);
                if (!tag.isEmpty()) {
                    tags.add(tag);
                }
            }
        }
        return tags;
    }

    private static String normalize(String tag) {
        String value = tag.trim();
        while (value.startsWith("@")) {
            value = value.substring(1);
        }
        return value;
    }
}
