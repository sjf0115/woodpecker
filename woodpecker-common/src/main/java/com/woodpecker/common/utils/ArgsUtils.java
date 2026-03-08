package com.woodpecker.common.utils;

public class ArgsUtils {

    private ArgsUtils() throws IllegalStateException {
        throw new IllegalStateException("Utility class");
    }

    public static String escape(String arg) {
        return arg.replace(" ", "\\ ").replace("\"", "\\\"").replace("'", "\\'");
    }

}
