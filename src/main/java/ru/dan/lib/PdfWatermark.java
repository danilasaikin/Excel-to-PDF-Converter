package ru.dan.lib;

import java.awt.Color;

/**
 * Represents the configuration for a PDF watermark.
 * Use the nested {@link Builder} class to create instances.
 * <p>
 * [RU] Класс для хранения настроек водяного знака PDF.
 * Используйте вложенный класс {@link Builder} для создания экземпляров.
 */
public class PdfWatermark {
    private final String text;
    private final String fontPath;
    private final int fontSize;
    private final Color color;
    private final float opacity;
    private final int rotationDegrees;

    private PdfWatermark(Builder builder) {
        this.text = builder.text;
        this.fontPath = builder.fontPath;
        this.fontSize = builder.fontSize;
        this.color = builder.color;
        this.opacity = builder.opacity;
        this.rotationDegrees = builder.rotationDegrees;
    }

    // Getters
    public String getText() { return text; }
    public String getFontPath() { return fontPath; }
    public int getFontSize() { return fontSize; }
    public Color getColor() { return color; }
    public float getOpacity() { return opacity; }
    public int getRotationDegrees() { return rotationDegrees; }

    /**
     * Builder for creating {@link PdfWatermark} instances.
     * <p>
     * [RU] Builder для создания экземпляров {@link PdfWatermark}.
     */
    public static class Builder {
        private final String text;
        private String fontPath;
        private int fontSize = 50;
        private Color color = Color.LIGHT_GRAY;
        private float opacity = 0.5f;
        private int rotationDegrees = 45;

        /**
         * Creates a builder for a watermark with the specified text.
         * <p>
         * [RU] Создает builder для водяного знака с указанным текстом.
         * @param text The text to display. / [RU] Текст для отображения.
         */
        public Builder(String text) {
            this.text = text;
        }

        /**
         * Sets the path to the .ttf font file to be used. This is mandatory.
         * <p>
         * [RU] Устанавливает путь к файлу шрифта .ttf. Это обязательный параметр.
         */
        public Builder fontPath(String fontPath) {
            this.fontPath = fontPath;
            return this;
        }

        /**
         * Sets the font size. Default is 50.
         * <p>
         * [RU] Устанавливает размер шрифта. По умолчанию 50.
         */
        public Builder fontSize(int fontSize) {
            this.fontSize = fontSize;
            return this;
        }

        /**
         * Sets the text color. Default is `Color.LIGHT_GRAY`.
         * <p>
         * [RU] Устанавливает цвет текста. По умолчанию `Color.LIGHT_GRAY`.
         */
        public Builder color(Color color) {
            this.color = color;
            return this;
        }

        /**
         * Sets the opacity (0.0f to 1.0f). Default is 0.5f.
         * <p>
         * [RU] Устанавливает прозрачность (от 0.0f до 1.0f). По умолчанию 0.5f.
         */
        public Builder opacity(float opacity) {
            this.opacity = Math.max(0.0f, Math.min(1.0f, opacity));
            return this;
        }

        /**
         * Sets the rotation angle in degrees. Default is 45.
         * <p>
         * [RU] Устанавливает угол поворота в градусах. По умолчанию 45.
         */
        public Builder rotationDegrees(int degrees) {
            this.rotationDegrees = degrees;
            return this;
        }

        /**
         * Builds and returns the {@link PdfWatermark} instance.
         * <p>
         * [RU] Собирает и возвращает экземпляр {@link PdfWatermark}.
         *
         * @return A new {@link PdfWatermark} instance. / [RU] Новый экземпляр {@link PdfWatermark}.
         * @throws IllegalStateException if the font path is not set. / [RU] если не указан путь к шрифту.
         */
        public PdfWatermark build() {
            if (fontPath == null || fontPath.isEmpty()) {
                throw new IllegalStateException("Font path must be specified for the watermark.");
            }
            return new PdfWatermark(this);
        }
    }
}
