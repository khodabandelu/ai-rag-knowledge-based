package com.mahdi.aisample.docs.title;

import java.nio.file.Path;

public interface DocumentTitleResolver {
    String resolveTitle(Path path, String extractedText);
}
