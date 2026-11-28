
package com.swer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class CsvDataReader {

    private CsvDataReader() {
    }

    public record LoginData(
            String caseId,
            String email,
            String password,
            String expectedStatus,
            String expectedMessage
    ) {
    }

    public static LoginData getLoginCase(String caseId) {

        InputStream stream = CsvDataReader.class
                .getResourceAsStream(
                        "/testdata/login-data.csv"
                );

        if (stream == null) {
            throw new IllegalStateException(
                    "Cannot find login-data.csv"
            );
        }

        try (BufferedReader reader =
                     new BufferedReader(
                             new InputStreamReader(
                                     stream,
                                     StandardCharsets.UTF_8
                             )
                     )) {

            String header = reader.readLine();

            if (header == null) {
                throw new IllegalArgumentException(
                        "CSV file is empty."
                );
            }

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] values = line.split(",", -1);

                if (values.length != 5) {
                    throw new IllegalArgumentException(
                            "Invalid CSV row: " + line
                    );
                }

                if (values[0].trim().equals(caseId)) {
                        return new LoginData(
                              values[0].trim(),
                               TestConfig.resolve(values[1].trim()),
                                TestConfig.resolve(values[2].trim()),
                                values[3].trim(),
                                 TestConfig.resolve(values[4].trim())
                             );
                }
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Error reading CSV file.", e
            );
        }

        throw new IllegalArgumentException(
                "CSV case not found: " + caseId
        );
    }

    private static String resolve(String value) {

        if (value.startsWith("${")
                && value.endsWith("}")) {

            String variable = value.substring(
                    2, value.length() - 1
            );

            String result = System.getenv(variable);

            if (result == null || result.isBlank()) {
                throw new IllegalStateException(
                        "Missing environment variable: "
                                + variable
                );
            }

            return result;
        }

        return value;
    }
}