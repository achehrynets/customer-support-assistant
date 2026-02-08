package std.acheh.demo.customer.support.assistant.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import std.acheh.demo.customer.support.assistant.dto.CustomerSupportRequestDto;
import std.acheh.demo.customer.support.assistant.dto.CustomerSupportResponseDto;
import std.acheh.demo.customer.support.assistant.service.CustomerSupportService;

@RestController
@RequestMapping("/api/v1/assistant")
public class CustomerSupportController {

  private final CustomerSupportService customerSupportService;

  public CustomerSupportController(CustomerSupportService customerSupportService) {
    this.customerSupportService = customerSupportService;
  }

  @PostMapping("/details")
  public ResponseEntity<CustomerSupportResponseDto> assist(@RequestBody CustomerSupportRequestDto request) {
    return ResponseEntity.ok(customerSupportService.search(request));
  }

}
