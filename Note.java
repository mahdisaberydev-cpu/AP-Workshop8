import java.io.Serializable;
import java.time.LocalDate;

public final class Note implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String title;
    private final String content;
    private final LocalDate createdAt;

    public Note(String title, String content, LocalDate createdAt) {
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }
}
