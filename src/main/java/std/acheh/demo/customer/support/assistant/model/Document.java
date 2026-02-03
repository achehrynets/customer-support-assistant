package std.acheh.demo.customer.support.assistant.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "vector_store")
public class Document {

  @Id
  private UUID id;
  private String content;
  @JdbcTypeCode(SqlTypes.JSON)
  private Map<String, Object> metadata;

  public Document() {
  }

  public Document(UUID id, Map<String, Object> metadata) {
    this.id = id;
    this.metadata = metadata;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public Map<String, Object> getMetadata() {
    return metadata;
  }

  public void setMetadata(Map<String, Object> metadata) {
    this.metadata = metadata;
  }

  public String getFileName() {
    return metadata.getOrDefault("source", "").toString();
  }

  public String getFileSize() {
    return metadata.getOrDefault("size", "0").toString();
  }

  public String getContentHash() {
    return metadata.getOrDefault("contentHash", "").toString();
  }

  public String getChunkIndex() {
    return metadata.getOrDefault("chunk_index", "-1L").toString();
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) return false;
    Document document = (Document) o;
    return Objects.equals(id, document.id);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }
}
