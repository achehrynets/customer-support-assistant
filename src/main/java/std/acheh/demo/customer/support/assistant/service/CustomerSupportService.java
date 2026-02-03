package std.acheh.demo.customer.support.assistant.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import std.acheh.demo.customer.support.assistant.dto.CustomerSupportRequestDto;
import std.acheh.demo.customer.support.assistant.dto.CustomerSupportResponseDto;

import java.util.stream.Collectors;

@Service
public class CustomerSupportService {

  private static final Logger logger = LoggerFactory.getLogger(CustomerSupportService.class);

  private final ChatClient chatClient;
  private final VectorStore vectorStore;

  public CustomerSupportService(VectorStore vectorStore, ChatClient.Builder chatClientBuilder) {
    this.vectorStore = vectorStore;
    this.chatClient = chatClientBuilder.build();
  }

  public CustomerSupportResponseDto search(CustomerSupportRequestDto request) {
    logger.info("Received customer support request: {}", request.query());
    final var vectorStoreRequest = SearchRequest.builder()
        .query(request.query())
        .topK(2)
        .build();

    final var relevantDocs = vectorStore.similaritySearch(vectorStoreRequest);
    final String context = relevantDocs.stream()
        .map(doc -> "- " + doc.getText() + "\n")
        .collect(Collectors.joining("", "You are a customer support assistant. Use the following documents to answer the query:\n", "Query: " + request.query() + "\nAnswer:"));

    logger.trace("Constructed context for chat client: {}", context);

    final var response = chatClient.prompt()
        .system(context)
        .user(request.query())
        .call()
        .content();

    logger.info("Response for query '{}' generated successfully", request.query());
    logger.trace("Generated response: {}", response);

    return new CustomerSupportResponseDto(response);
  }

}

