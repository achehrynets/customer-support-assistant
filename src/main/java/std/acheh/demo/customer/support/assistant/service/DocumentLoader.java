package std.acheh.demo.customer.support.assistant.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import std.acheh.demo.customer.support.assistant.exception.DocumentAlreadyExistsException;

import java.io.IOException;
import java.io.InputStream;

@Component
public class DocumentLoader implements ApplicationRunner {

  private static final Logger logger = LoggerFactory.getLogger(DocumentLoader.class);

  private final DocumentService documentService;
  private final PathMatchingResourcePatternResolver resourceResolver;

  public DocumentLoader(DocumentService documentService) {
    this.documentService = documentService;
    this.resourceResolver = new PathMatchingResourcePatternResolver();
  }

  @Override
  public void run(ApplicationArguments args) {
    logger.info("Starting data loading");

    try {
      final var txtResources = resourceResolver.getResources("classpath:data/**/*.txt");
      for (final var resource : txtResources) {
        loadDocument(resource);
      }

      final var mdResources = resourceResolver.getResources("classpath:data/**/*.md");
      for (final var resource : mdResources) {
        loadDocument(resource);
      }

      logger.info("Data loading completed. Attempted to load {} files",
          txtResources.length + mdResources.length);
    } catch (IOException e) {
      logger.error("Failed to load documents from classpath", e);
    }

    logger.info("Data loading completed");
  }

  private void loadDocument(Resource resource) {
    try (InputStream inputStream = resource.getInputStream()) {
      final var fileName = resource.getFilename();
      final var size = resource.contentLength();
      final var contentType = determineContentType(fileName);

      logger.info("Loading document: {}", fileName);
      logger.info("Successfully loaded: {} with {} chunks", fileName, documentService.addDocument(inputStream, fileName, contentType, size).size());
    } catch (DocumentAlreadyExistsException e) {
      logger.warn("Document already exists, skipping: {}", resource.getFilename());
    } catch (IOException e) {
      logger.error("Failed to load document: {}", resource.getFilename(), e);
    }
  }

  private String determineContentType(String fileName) {
    if (fileName.endsWith(".txt")) {
      return "text/plain";
    } else if (fileName.endsWith(".md")) {
      return "text/markdown";
    }
    return "application/octet-stream";
  }
}
