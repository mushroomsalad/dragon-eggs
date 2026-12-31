package salad.eggs;

import java.util.Locale;

/** Pure, integer-weighted roll shared by every supported platform. */
public final class EggOdds {
    private EggOdds() {}
    public enum Shade {
        BLACK("Dragon Egg"), AMETHYST("Amethyst Dragon Egg"), PEARL("Pearl Dragon Egg"),
        CRIMSON("Ruby Dragon Egg"), GOLDEN("Golden Dragon Egg"), NETHERITE("Netherite Dragon Egg");
        public final String title;
        Shade(String title) { this.title = title; }
        public String path() { return name().toLowerCase(Locale.ROOT) + "_egg"; }
    }
    public static Shade pick(int roll) {
        if (roll < 0 || roll >= 400) throw new IllegalArgumentException("roll must be 0–399");
        return roll < 200 ? Shade.BLACK : roll < 300 ? Shade.AMETHYST : roll < 350 ? Shade.PEARL :
            roll < 375 ? Shade.CRIMSON : roll < 391 ? Shade.GOLDEN : Shade.NETHERITE;
    }
    public static long nextGeneration(long last) { return Math.addExact(Math.max(1L, last), 1L); }
    public static String validGeneration(String generation) {
        if (generation == null || generation.equals("?")) return "?";
        try { long n = Long.parseLong(generation); return n > 0 ? Long.toString(n) : "?"; }
        catch (NumberFormatException invalid) { return "?"; }
    }
}
