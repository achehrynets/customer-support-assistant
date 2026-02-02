package std.acheh.demo.customer.support.assistant.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import std.acheh.demo.customer.support.assistant.service.DocumentService;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

  private final DocumentService documentService;

  public DocumentController(DocumentService documentService) {
    this.documentService = documentService;
  }

  @PostMapping
  public ResponseEntity<String> uploadDocument(@RequestParam("file") MultipartFile file) {
    return ResponseEntity.ok("File uploaded and processed successfully: " + documentService.addDocument(file));
  }

}
