package org.example.netflux.movie.util;

public final class LikePatternUtils {

    private LikePatternUtils() {
    }

    public static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
