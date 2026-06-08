package com.mahdi.aisample.prompt;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PromptTemplateRendererTest {
    @Test
    void rendersClasspathTemplatesWithVariables() {
        var renderer = new PromptTemplateRenderer(new DefaultResourceLoader());

        String rendered = renderer.render("test-template.st", Map.of("name", "NovaPay", "tool", "Spring AI"));

        assertThat(rendered).isEqualTo("Hello NovaPay, use Spring AI.\n");
    }
}
