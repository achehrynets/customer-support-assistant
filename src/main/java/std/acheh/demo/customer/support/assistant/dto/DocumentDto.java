package std.acheh.demo.customer.support.assistant.dto;

import java.util.UUID;

public record DocumentDto(UUID id, String content, String fileName, String contentHash, String size, String chunkIndex) {
}
