package com.mahdi.aisample.docs;

import com.mahdi.aisample.docs.title.DocumentTitleResolver;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.BaseStream;
import java.util.stream.Stream;

@Component
public class ClasspathKnowledgeBase implements KnowledgeBase {
    private final List<KnowledgeDocument> documents;

    public ClasspathKnowledgeBase(
            TikaDocumentTextExtractor textExtractor,
            DocumentTitleResolver titleResolver,
            DocumentChunker chunker
    ) {
        this.documents = loadDocuments(textExtractor, titleResolver, chunker);
    }

    @Override
    public List<KnowledgeDocument> documents() {
        return documents;
    }

    private List<KnowledgeDocument> loadDocuments(
            TikaDocumentTextExtractor textExtractor,
            DocumentTitleResolver titleResolver,
            DocumentChunker chunker
    ) {
        Path docsDirectory = Path.of("docs");
        Flux<RawDocument> rawDocuments = Files.isDirectory(docsDirectory)
                ? fileSystemDocuments(docsDirectory, textExtractor)
                : classpathDocuments(textExtractor);

        return rawDocuments
                .sort(Comparator.comparing(RawDocument::sourceId))
                .flatMap(rawDocument -> chunk(rawDocument, titleResolver, chunker))
                .collectList()
                .blockOptional()
                .orElse(List.of());
    }

    private Flux<RawDocument> fileSystemDocuments(Path docsDirectory, TikaDocumentTextExtractor textExtractor) {
        return Flux.using(
                        () -> Files.walk(docsDirectory),
                        Flux::fromStream,
                        BaseStream::close
                )
                .filter(Files::isRegularFile)
                .filter(path -> !path.getFileName().toString().startsWith("."))
                .map(path -> new RawDocument(sourceId(docsDirectory, path), path, textExtractor.extract(path)))
                .filter(rawDocument -> !rawDocument.content().isBlank());
    }

    private Flux<RawDocument> classpathDocuments(TikaDocumentTextExtractor textExtractor) {
        try {
            Resource[] resources = new PathMatchingResourcePatternResolver().getResources("classpath:/docs/*");
            return Flux.fromArray(resources)
                    .filter(Resource::isReadable)
                    .map(resource -> new RawDocument(resource.getFilename(), Path.of(resource.getFilename()), textExtractor.extract(resource)))
                    .filter(rawDocument -> !rawDocument.content().isBlank());
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load classpath knowledge documents", exception);
        }
    }

    private Flux<KnowledgeDocument> chunk(
            RawDocument rawDocument,
            DocumentTitleResolver titleResolver,
            DocumentChunker chunker
    ) {
        String title = titleResolver.resolveTitle(rawDocument.path(), rawDocument.content());
        return Flux.fromIterable(chunker.chunk(rawDocument.content()))
                .index()
                .map(indexedChunk -> new KnowledgeDocument(
                        rawDocument.sourceId() + "#chunk-" + indexedChunk.getT1(),
                        rawDocument.sourceId(),
                        title,
                        indexedChunk.getT2(),
                        indexedChunk.getT1().intValue()
                ));
    }

    private String sourceId(Path root, Path path) {
        return root.relativize(path).toString().replace(path.getFileSystem().getSeparator(), "/");
    }
}
