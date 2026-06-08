package com.mahdi.aisample.docs;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

@Component
public class TikaDocumentTextExtractor {
    private final Tika tika = new Tika();

    public String extract(Path path) {
        try {
            return tika.parseToString(path).strip();
        } catch (IOException | TikaException exception) {
            throw new IllegalStateException("Unable to extract text from " + path, exception);
        }
    }

    public String extract(Resource resource) {
        try (InputStream inputStream = resource.getInputStream()) {
            return tika.parseToString(inputStream).strip();
        } catch (IOException | TikaException exception) {
            throw new IllegalStateException("Unable to extract text from " + resource.getFilename(), exception);
        }
    }
}
