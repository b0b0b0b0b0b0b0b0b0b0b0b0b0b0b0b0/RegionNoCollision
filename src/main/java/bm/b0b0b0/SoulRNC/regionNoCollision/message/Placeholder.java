package bm.b0b0b0.SoulRNC.regionNoCollision.message;

public record Placeholder(String key, String value) {

    public static Placeholder player(String name) {
        return new Placeholder("player", name);
    }

    public static Placeholder label(String label) {
        return new Placeholder("label", label);
    }

    String apply(String text) {
        return text.replace("{" + key + "}", value);
    }
}
