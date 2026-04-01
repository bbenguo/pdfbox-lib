package com.mude.pdf.core.base;

public class Rectangle {

    private static final float POINTS_PER_INCH = 72;

    public static final float POINTS_PER_MM = 1 / (10 * 2.54f) * POINTS_PER_INCH;

    public static float getPointsFromMm(float mm) {
        return mm * POINTS_PER_MM;
    }

    public static float getMmFromPoints(float points) {
        return points / POINTS_PER_MM;
    }

    public static float getPointsFromInch(float inch) {
        return inch * POINTS_PER_INCH;
    }
}
