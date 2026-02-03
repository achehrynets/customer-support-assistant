package std.acheh.demo.customer.support.assistant.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import std.acheh.demo.customer.support.assistant.dto.DocumentDto;
import std.acheh.demo.customer.support.assistant.exception.DocumentAlreadyExistsException;
import std.acheh.demo.customer.support.assistant.exception.DocumentUploadException;
import std.acheh.demo.customer.support.assistant.repository.DocumentRepository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class DocumentService {

  private static final Logger logger = LoggerFactory.getLogger(DocumentService.class);

  private final VectorStore vectorStore;
  private final TokenTextSplitter textSplitter;
  private final DocumentRepository documentRepository;

  public DocumentService(VectorStore vectorStore,
                         DocumentRepository documentRepository) {
    this.vectorStore = vectorStore;
    this.textSplitter =new TokenTextSplitter();
    this.documentRepository = documentRepository;
  }

  public Page<DocumentDto> getDocuments(Pageable pageable) {
    return documentRepository.findAll(pageable)
        .map(this::documentDto);
  }

  public List<DocumentDto> addDocument(MultipartFile file) {
    try {
      return processDocument(
          file.getInputStream(),
          file.getOriginalFilename(),
          file.getContentType(),
          file.getSize()
      );
    } catch (IOException e) {
      logger.error("Failed to upload document: {}", e.getMessage(), e);
      throw new DocumentUploadException(e.getMessage());
    }
  }

  public List<DocumentDto> addDocument(InputStream inputStream, String fileName, String contentType, long size) {
    try {
      return processDocument(inputStream, fileName, contentType, size);
    } catch (IOException e) {
      logger.error("Failed to process document: {}", e.getMessage(), e);
      throw new DocumentUploadException(e.getMessage());
    }
  }

  private List<DocumentDto> processDocument(InputStream inputStream, String fileName, String contentType, long size) throws IOException {
    if (fileName == null || (!fileName.endsWith(".md") && !fileName.endsWith(".txt"))) {
      throw new DocumentUploadException("Only .md and .txt files are supported");
    }

    final var content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    final var contentHash = calculateHash(content);
    if (existsByContentHash(contentHash)) {
      throw new DocumentAlreadyExistsException("Document with the same content already exists");
    }

    final Map<String, Object> metadata = Map.of(
        "source", fileName,
        "contentType", Objects.requireNonNull(contentType),
        "size", size,
        "uploadedAt", Instant.now().toString(),
        "contentHash", contentHash
    );

    final var document = new Document(content, metadata);
    final var chunks = textSplitter.apply(List.of(document));
    vectorStore.add(chunks);

    return chunks.stream().map(this::toDocumentDto).toList();
  }

  private DocumentDto documentDto(std.acheh.demo.customer.support.assistant.model.Document document) {
    return new DocumentDto(
        document.getId(),
        document.getContent(),
        document.getFileName(),
        document.getContentHash(),
        document.getFileSize(),
        document.getChunkIndex()
    );
  }

  private DocumentDto toDocumentDto(Document document) {
    final var metadata = document.getMetadata();
    return new DocumentDto(
        UUID.fromString((String) metadata.getOrDefault("id", UUID.randomUUID().toString())),
        document.getText(),
        (String) metadata.getOrDefault("source", "unknown"),
        (String) metadata.getOrDefault("contentHash", ""),
        String.valueOf(metadata.getOrDefault("size", "0")),
        String.valueOf(metadata.getOrDefault("chunkIndex", "0"))
    );
  }

  public boolean existsByContentHash(String contentHash) {
    final var checksumFilterExpression = new FilterExpressionBuilder().eq("contentHash", contentHash).build();
    final var request = SearchRequest.builder()
        .query("")
        .filterExpression(checksumFilterExpression)
        .topK(1)
        .build();

    final var results = vectorStore.similaritySearch(request);
    return !CollectionUtils.isEmpty(results);
  }

  private String calculateHash(String content) {
    try {
      final var sha256Digest = MessageDigest.getInstance("SHA-256");
      final var hash = sha256Digest.digest(content.getBytes(StandardCharsets.UTF_8));
      return Base64.getEncoder().encodeToString(hash);
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException("SHA-256 algorithm not found", e);
    }
  }

}
