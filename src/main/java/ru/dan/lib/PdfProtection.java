package ru.dan.lib;

/**
 * Represents the PDF password protection settings.
 * <p>
 * [RU] Класс для хранения настроек защиты PDF паролем.
 */
public class PdfProtection {
    private final String userPassword;
    private final String ownerPassword;

    /**
     * Creates a new protection configuration.
     * <p>
     * [RU] Создает новую конфигурацию защиты.
     *
     * @param userPassword  The password required to open the document. Can be null or empty for no open password.
     * <p>
     * [RU] Пароль, необходимый для открытия документа. Может быть null или пустым, если пароль на открытие не нужен.
     * @param ownerPassword The owner password that grants full permissions. Should be a different, non-empty string.
     * <p>
     * [RU] Пароль владельца, который предоставляет полные права. Должен быть другой, непустой строкой.
     */
    public PdfProtection(String userPassword, String ownerPassword) {
        this.userPassword = userPassword;
        this.ownerPassword = ownerPassword;
    }

    public String getUserPassword() { return userPassword; }
    public String getOwnerPassword() { return ownerPassword; }
}
