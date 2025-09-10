package ru.dan.lib;

/**
 * Represents the metadata for a PDF document.
 * <p>
 * [RU] Класс для хранения метаданных PDF-документа.
 */
public class PdfMetadata {
    private final String title;
    private final String author;
    private final String subject;

    /**
     * Creates a new metadata configuration.
     * <p>
     * [RU] Создает новую конфигурацию метаданных.
     * @param title The document title. / [RU] Заголовок документа.
     * @param author The document author. / [RU] Автор документа.
     * @param subject The document subject. / [RU] Тема документа.
     */
    public PdfMetadata(String title, String author, String subject) {
        this.title = title;
        this.author = author;
        this.subject = subject;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getSubject() { return subject; }
}
