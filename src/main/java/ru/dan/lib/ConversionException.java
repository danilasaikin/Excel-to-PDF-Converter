package ru.dan.lib;

/**
 * Custom exception for errors that occur during the Excel to PDF conversion process.
 * <p>
 * [RU] Пользовательское исключение для ошибок, возникающих в процессе конвертации Excel в PDF.
 */
public class ConversionException extends Exception {

    /**
     * Constructs a new ConversionException with the specified detail message.
     * <p>
     * [RU] Создает новое исключение ConversionException с указанным сообщением.
     * @param message The detail message. / [RU] Детальное сообщение.
     */
    public ConversionException(String message) {
        super(message);
    }

    /**
     * Constructs a new ConversionException with the specified detail message and cause.
     * <p>
     * [RU] Создает новое исключение ConversionException с указанным сообщением и причиной.
     * @param message The detail message. / [RU] Детальное сообщение.
     * @param cause The cause. / [RU] Причина.
     */
    public ConversionException(String message, Throwable cause) {
        super(message, cause);
    }
}
