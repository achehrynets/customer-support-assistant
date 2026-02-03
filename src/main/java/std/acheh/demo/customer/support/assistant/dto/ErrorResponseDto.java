package std.acheh.demo.customer.support.assistant.dto;

import java.time.Instant;

public record ErrorResponseDto(String timestamp, int status, String error, String message) {
}
