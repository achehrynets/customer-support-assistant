package std.acheh.demo.customer.support.assistant.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import std.acheh.demo.customer.support.assistant.exception.FileUploadException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class DocumentService {

  private static final Logger logger = LoggerFactory.getLogger(DocumentService.class);

  private final VectorStore vectorStore;
  private final TokenTextSplitter textSplitter;

  public DocumentService(VectorStore vectorStore) {
    this.vectorStore = vectorStore;
    this.textSplitter = new TokenTextSplitter();
  }


  public String addDocument(MultipartFile file) {
    try {
      return processDocument(
          file.getInputStream(),
          file.getOriginalFilename(),
          file.getContentType(),
          file.getSize()
      );
    } catch (IOException e) {
      logger.error("Failed to upload document: {}", e.getMessage(), e);
      throw new FileUploadException(e.getMessage());
    }
  }

  public String addDocument(InputStream inputStream, String fileName, String contentType, long size) {
    try {
      return processDocument(inputStream, fileName, contentType, size);
    } catch (IOException e) {
      logger.error("Failed to process document: {}", e.getMessage(), e);
      throw new FileUploadException(e.getMessage());
    }
  }

  private String processDocument(InputStream inputStream, String fileName, String contentType, long size) throws IOException {
    if (fileName == null || (!fileName.endsWith(".md") && !fileName.endsWith(".txt"))) {
      throw new FileUploadException("Only .md and .txt files are supported");
    }

    final var content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

    final Map<String, Object> metadata = Map.of(
        "source", Objects.requireNonNull(fileName),
        "contentType", Objects.requireNonNull(contentType),
        "size", size,
        "uploadedAt", Instant.now().toString()
    );

    final var document = new Document(content, metadata);
    final var chunks = textSplitter.apply(List.of(document));
    vectorStore.add(chunks);

    return fileName;
  }

}
