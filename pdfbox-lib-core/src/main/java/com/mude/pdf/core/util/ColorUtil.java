package com.mude.pdf.core.util;

public class ColorUtil {

    public static float[] getRgbColorInFloat(String color) {
        if (color.startsWith("#")) {
            float[] result = new float[3];
            result[0] = Integer.parseInt(color.substring(1, 3), 16) / 255.0f; // R
            result[1] = Integer.parseInt(color.substring(3, 5), 16) / 255.0f; // G
            result[2] = Integer.parseInt(color.substring(5, 7), 16) / 255.0f; // B
            return result;
        }
        throw new RuntimeException("invalid color value: " + color);
    }

    public static int getRgbColorInInteger(String color) {
        if (color.startsWith("#")) {
            return Integer.parseInt(color.substring(1), 16);
        }
        throw new RuntimeException("invalid color value: " + color);
    }

    public static String getColor(float r, float g, float b) {
        return "#" +
                toHex((int) (r * 255.0f)) +
                toHex((int) (g * 255.0f)) +
                toHex((int) (b * 255.0f));
    }

    private static String toHex(int value) {
        String str = Integer.toHexString(value);
        if (str.length() % 2 == 1) {
            return "0" + str;
        }
        return str;
    }

}
