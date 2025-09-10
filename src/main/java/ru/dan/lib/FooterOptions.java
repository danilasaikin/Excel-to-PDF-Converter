package ru.dan.lib;

/**
 * Represents the configuration for PDF footers.
 * Use the nested {@link Builder} class to create instances.
 * Supports dynamic placeholders: {{currentPage}} and {{totalPages}}.
 * <p>
 * [RU] Класс для хранения настроек колонтитула PDF.
 * Используйте вложенный класс {@link Builder} для создания экземпляров.
 * Поддерживает динамические плейсхолдеры: {{currentPage}} и {{totalPages}}.
 */
public class FooterOptions {

    private final String leftText;
    private final String centerText;
    private final String rightText;
    private final String fontPath;
    private final int fontSize;
    private final double marginCm;

    private FooterOptions(Builder builder) {
        this.leftText = builder.leftText;
        this.centerText = builder.centerText;
        this.rightText = builder.rightText;
        this.fontPath = builder.fontPath;
        this.fontSize = builder.fontSize;
        this.marginCm = builder.marginCm;
    }

    public String getLeftText() { return leftText; }
    public String getCenterText() { return centerText; }
    public String getRightText() { return rightText; }
    public String getFontPath() { return fontPath; }
    public int getFontSize() { return fontSize; }
    public double getMarginCm() { return marginCm; }

    /**
     * Builder for creating {@link FooterOptions} instances.
     * <p>
     * [RU] Builder для создания экземпляров {@link FooterOptions}.
     */
    public static class Builder {
        private String leftText;
        private String centerText;
        private String rightText;
        private String fontPath;
        private int fontSize = 8;
        private double marginCm = 1.0;

        /**
         * Sets the text to be displayed on the left side of the footer.
         * <p>
         * [RU] Устанавливает текст для левой части колонтитула.
         */
        public Builder leftText(String text) {
            this.leftText = text;
            return this;
        }

        /**
         * Sets the text to be displayed in the center of the footer.
         * <p>
         * [RU] Устанавливает текст для центральной части колонтитула.
         */
        public Builder centerText(String text) {
            this.centerText = text;
            return this;
        }

        /**
         * Sets the text to be displayed on the right side of the footer.
         * <p>
         * [RU] Устанавливает текст для правой части колонтитула.
         */
        public Builder rightText(String text) {
            this.rightText = text;
            return this;
        }

        /**
         * Sets the path to the .ttf font file to be used for the footer text. This is mandatory.
         * <p>
         * [RU] Устанавливает путь к файлу шрифта .ttf для текста колонтитула. Это обязательный параметр.
         */
        public Builder fontPath(String fontPath) {
            this.fontPath = fontPath;
            return this;
        }

        /**
         * Sets the font size for the footer text. Default is 8.
         * <p>
         * [RU] Устанавливает размер шрифта для текста колонтитула. По умолчанию 8.
         */
        public Builder fontSize(int fontSize) {
            this.fontSize = fontSize;
            return this;
        }

        /**
         * Sets the margin from the bottom of the page in centimeters. Default is 1.0 cm.
         * <p>
         * [RU] Устанавливает отступ от нижнего края страницы в сантиметрах. По умолчанию 1.0 см.
         */
        public Builder marginCm(double marginCm) {
            this.marginCm = marginCm;
            return this;
        }

        /**
         * Builds and returns the {@link FooterOptions} instance.
         * <p>
         * [RU] Собирает и возвращает экземпляр {@link FooterOptions}.
         *
         * @return A new {@link FooterOptions} instance. / [RU] Новый экземпляр {@link FooterOptions}.
         * @throws IllegalStateException if the font path is not set. / [RU] если не указан путь к шрифту.
         */
        public FooterOptions build() {
            if (fontPath == null || fontPath.isEmpty()) {
                throw new IllegalStateException("Font path must be specified for the footer.");
            }
            return new FooterOptions(this);
        }
    }
}
