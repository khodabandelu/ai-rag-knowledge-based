package com.mahdi.aisample.docs;

import java.nio.file.Path;

public record RawDocument(String sourceId, Path path, String content) {
}
