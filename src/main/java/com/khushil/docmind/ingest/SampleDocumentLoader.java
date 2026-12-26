package com.khushil.docmind.ingest;

import com.khushil.docmind.config.DocMindProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

/** Loads the bundled sample documents on startup. Safe to run on every start because ingestion is idempotent. */
@Component
public class SampleDocumentLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleDocumentLoader.class);

    private final IngestionService ingestionService;
    private final DocMindProperties properties;

    public SampleDocumentLoader(IngestionService ingestionService, DocMindProperties properties) {
        this.ingestionService = ingestionService;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!properties.ingest().loadSamplesOnStartup()) {
            return;
        }
        Resource[] samples = new PathMatchingResourcePatternResolver().getResources("classpath:sample-docs/*");
        for (Resource sample : samples) {
            IngestResult result = ingestionService.ingest(sample.getFilename(), sample.getContentAsByteArray());
            log.info("Sample {} -> {}", sample.getFilename(), result.skippedAsDuplicate() ? "already present" : result.chunks() + " chunks");
        }
    }
}
