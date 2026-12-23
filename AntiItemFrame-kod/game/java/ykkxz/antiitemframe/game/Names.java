package ykkxz.antiitemframe.game;

/** Nazwy w menu sterowania. */
public final class Names {
    public static final String KEY = "key.antiitemframe.open";
    public static final String CATEGORY = "key.category.antiitemframe.main";

    private Names() {}

    public static String of(String key) {
        return switch (key) {
            case KEY -> "Ustawienia AntiItemFrame";
            case CATEGORY -> "AntiItemFrame";
            default -> null;
        };
    }
}
