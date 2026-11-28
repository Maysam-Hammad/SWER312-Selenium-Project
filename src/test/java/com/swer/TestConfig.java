package com.swer;

public final class TestConfig {

    private TestConfig() {
    }

    public static String resolve(String value) {

        if (value != null
                && value.startsWith("${")
                && value.endsWith("}")) {

            String variable = value.substring(
                    2, value.length() - 1
            );

            String result = System.getenv(variable);

            if (result == null || result.isBlank()) {
                throw new IllegalStateException(
                        "Missing required environment variable: "
                                + variable
                );
            }

            return result;
        }

        return value;
    }
}