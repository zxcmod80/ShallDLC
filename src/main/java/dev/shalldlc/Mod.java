package dev.shalldlc;

public enum Mod {
    ISLAND("Dynamic Island"), TARGET_HUD("Target HUD"), TARGET_ESP("Target ESP"),
    CROSSHAIR("Crosshair"), ARMOR("Armor HUD"), HIT_PARTICLES("Hit Particles"),
    KILL_EFFECT("Kill Effect"), CHINA_HAT("China Hat"), ZOOM("Zoom (C)"), FULLBRIGHT("Fullbright");

    public final String title;
    public boolean on = true;
    Mod(String title) { this.title = title; }

    public static final int[] COLORS = {0xA970FF, 0xFF6B9A, 0x3DD6FF, 0x30D158, 0xFF9F0A};
    public static final String[] THEMES = {"Фиолет", "Сакура", "Лёд", "Изумруд", "Закат"};
    public static int theme = 0;
    public static int rgb() { return COLORS[theme]; }
    public static int argb() { return 0xFF000000 | rgb(); }
}
