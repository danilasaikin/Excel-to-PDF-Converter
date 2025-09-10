package ru.dan.lib;

import ru.dan.lib.Constants;

/**
 * Represents page margins in centimeters.
 * <p>
 * [RU] Класс для хранения настроек полей страницы в сантиметрах.
 */
public class Margins {

    private final double top;
    private final double bottom;
    private final double left;
    private final double right;

    private Margins(double top, double bottom, double left, double right) {
        this.top = top;
        this.bottom = bottom;
        this.left = left;
        this.right = right;
    }

    /**
     * Creates a new Margins object.
     * <p>
     * [RU] Создает новый объект Margins.
     *
     * @param top    Top margin in centimeters. / [RU] Верхнее поле в сантиметрах.
     * @param bottom Bottom margin in centimeters. / [RU] Нижнее поле в сантиметрах.
     * @param left   Left margin in centimeters. / [RU] Левое поле в сантиметрах.
     * @param right  Right margin in centimeters. / [RU] Правое поле в сантиметрах.
     * @return A new {@link Margins} instance. / [RU] Новый экземпляр {@link Margins}.
     */
    public static Margins of(double top, double bottom, double left, double right) {
        return new Margins(top, bottom, left, right);
    }

    public double getTopInInches() { return top / Constants.CM_TO_INCH_FACTOR; }
    public double getBottomInInches() { return bottom / Constants.CM_TO_INCH_FACTOR; }
    public double getLeftInInches() { return left / Constants.CM_TO_INCH_FACTOR; }
    public double getRightInInches() { return right / Constants.CM_TO_INCH_FACTOR; }
}
