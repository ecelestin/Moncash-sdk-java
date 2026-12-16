package com.digicelgroup.moncash.payments;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Test credentials, read in this order:
 * 1. environment variables MONCASH_CLIENT_ID / MONCASH_CLIENT_SECRET
 * 2. the local .env file at the project root (ignored by git, see .env.example)
 */
public class CredentialTest {

    private static final Map<String, String> DOT_ENV = loadDotEnv(new File(".env"));

    public static final String CLIENT_ID = require("MONCASH_CLIENT_ID");

    public static final String CLIENT_SECRET = require("MONCASH_CLIENT_SECRET");

    private static String require(String key) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            value = DOT_ENV.get(key);
        }
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(key + " is missing: set it as an environment variable "
                    + "or in a .env file at the project root (copy .env.example)");
        }
        return value.trim();
    }

    private static Map<String, String> loadDotEnv(File file) {
        Map<String, String> values = new HashMap<String, String>();
        if (!file.isFile()) {
            return values;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                int idx = line.indexOf('=');
                String key = line.substring(0, idx).trim();
                String value = line.substring(idx + 1).trim();
                if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"")
                        || value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                values.put(key, value);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file.getAbsolutePath(), e);
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (IOException ignored) { }
            }
        }
        return values;
    }
}
