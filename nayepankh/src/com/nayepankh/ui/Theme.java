package com.nayepankh.ui;

import java.awt.*;

/** Shared visual theme constants so every panel looks consistent. */
public final class Theme {
    public static final Color BLUE = new Color(0x15, 0x65, 0xC0);
    public static final Color DARK_BLUE = new Color(0x0D, 0x47, 0xA1);
    public static final Color LIGHT_BLUE = new Color(0xE3, 0xF2, 0xFD);
    public static final Color ACCENT = new Color(0xFF, 0x6F, 0x00);
    public static final Color GREEN = new Color(0x2E, 0x7D, 0x32);
    public static final Color RED = new Color(0xC6, 0x28, 0x28);
    public static final Color GRAY_BG = new Color(0xF5, 0xF7, 0xFA);
    public static final Color BORDER = new Color(0xDD, 0xEE, 0xFF);
    public static final Color TEXT = new Color(0x1A, 0x1A, 0x2E);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_HEADING = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 13);

    private Theme() { }
}
