package com.mahdi.aisample.prompt;

import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class PromptTemplateRenderer {
    private final ResourceLoader resourceLoader;
    private final ConcurrentMap<String, String> templates = new ConcurrentHashMap<>();

    public PromptTemplateRenderer(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    public String render(String templateName, Map<String, String> variables) {
        String template = templates.computeIfAbsent(templateName, this::loadTemplate);
        String rendered = template;
        for (Map.Entry<String, String> variable : variables.entrySet()) {
            rendered = rendered.replace("{{" + variable.getKey() + "}}", variable.getValue());
        }
        return rendered;
    }

    private String loadTemplate(String templateName) {
        try {
            return resourceLoader.getResource("classpath:/prompts/" + templateName)
                    .getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load prompt template " + templateName, exception);
        }
    }
}
