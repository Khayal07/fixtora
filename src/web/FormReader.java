package web;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Reads the data of a request, for example "match=3&home=2&away=1". */
class FormReader {

    // Our requests are very short. The limit protects the server from huge ones.
    private static final int MAX_BYTES = 10_000;

    private final Map<String, String> fields = new HashMap<>();

    FormReader(InputStream body) throws IOException {
        byte[] bytes = body.readNBytes(MAX_BYTES + 1);
        if (bytes.length > MAX_BYTES) {
            throw new IllegalArgumentException("The request is too long");
        }
        String text = new String(bytes, StandardCharsets.UTF_8);
        for (String pair : text.split("&")) {
            int equals = pair.indexOf('=');
            if (equals > 0) {
                fields.put(decode(pair.substring(0, equals)), decode(pair.substring(equals + 1)));
            }
        }
    }

    private String decode(String text) {
        return URLDecoder.decode(text, StandardCharsets.UTF_8);
    }

    boolean has(String name) {
        return fields.containsKey(name);
    }

    String getText(String name) {
        if (!has(name)) {
            throw new IllegalArgumentException("Missing field: " + name);
        }
        return fields.get(name);
    }

    int getNumber(String name) {
        try {
            return Integer.parseInt(getText(name).trim());
        } catch (NumberFormatException e) {
            // The message of NumberFormatException is not friendly for users.
            throw new IllegalArgumentException("Please enter a whole number");
        }
    }
}
