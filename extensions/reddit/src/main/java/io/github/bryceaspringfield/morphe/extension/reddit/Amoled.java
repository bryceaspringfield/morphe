package io.github.bryceaspringfield.morphe.extension.reddit;

import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.AMOLED;
import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.getBoolean;

@SuppressWarnings("unused")
public final class Amoled {

    private Amoled() {
    }

    public static long background(long value) {
        return darken(value);
    }

    public static long surface(long value) {
        return darken(value);
    }

    private static long darken(long value) {
        if (!getBoolean(AMOLED)) return value;
        int red = (int) (value >>> 16 & 0xFFL);
        int green = (int) (value >>> 8 & 0xFFL);
        int blue = (int) (value & 0xFFL);
        return (red + green + blue) / 3 < 128 ? value & 0xFF00000000L : value;
    }
}
