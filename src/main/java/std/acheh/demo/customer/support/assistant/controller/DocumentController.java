package std.acheh.demo.customer.support.assistant.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import std.acheh.demo.customer.support.assistant.dto.DocumentDto;
import std.acheh.demo.customer.support.assistant.service.DocumentService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

  private final DocumentService documentService;

  public DocumentController(DocumentService documentService) {
    this.documentService = documentService;
  }

  @GetMapping
  public ResponseEntity<Page<DocumentDto>> getDocuments(@RequestParam int page, @RequestParam int size) {

    return ResponseEntity.ok(documentService.getDocuments(PageRequest.of(page, size)));
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<List<DocumentDto>> uploadDocument(@RequestParam("file") MultipartFile file) {
    return ResponseEntity.created(URI.create("/api/v1/documents"))
        .body(documentService.addDocument(file));
  }

}
