package web;

/** Builds JSON text step by step. It adds commas and escapes special characters. */
class JsonWriter {

    private final StringBuilder out = new StringBuilder();

    // True if the next name or value needs a comma before it.
    private boolean needsComma;

    void beginObject() {
        open('{');
    }

    void endObject() {
        close('}');
    }

    void beginArray() {
        open('[');
    }

    void endArray() {
        close(']');
    }

    void name(String name) {
        addCommaIfNeeded();
        addQuoted(name);
        out.append(':');
        needsComma = false;
    }

    void value(String value) {
        addCommaIfNeeded();
        if (value == null) {
            out.append("null");
        } else {
            addQuoted(value);
        }
        needsComma = true;
    }

    void value(int value) {
        addCommaIfNeeded();
        out.append(value);
        needsComma = true;
    }

    void value(boolean value) {
        addCommaIfNeeded();
        out.append(value);
        needsComma = true;
    }

    void field(String name, String value) {
        name(name);
        value(value);
    }

    void field(String name, int value) {
        name(name);
        value(value);
    }

    void field(String name, boolean value) {
        name(name);
        value(value);
    }

    private void open(char bracket) {
        addCommaIfNeeded();
        out.append(bracket);
        needsComma = false;
    }

    private void close(char bracket) {
        out.append(bracket);
        needsComma = true;
    }

    private void addCommaIfNeeded() {
        if (needsComma) {
            out.append(',');
        }
    }

    /** A team name can contain quotes or a backslash, which would break the JSON. */
    private void addQuoted(String text) {
        out.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"' || c == '\\') {
                out.append('\\').append(c);
            } else if (c < ' ') {
                out.append(String.format("\\u%04x", (int) c));
            } else {
                out.append(c);
            }
        }
        out.append('"');
    }

    @Override
    public String toString() {
        return out.toString();
    }
}
