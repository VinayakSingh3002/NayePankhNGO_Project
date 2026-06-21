package com.nayepankh.ui;

import javax.swing.*;
import java.awt.*;

/** Factory methods for consistently styled buttons across all panels. */
public final class Buttons {

    private Buttons() { }

    public static JButton primary(String text) {
        JButton b = base(text);
        b.setBackground(Theme.BLUE);
        b.setForeground(Color.WHITE);
        return b;
    }

    public static JButton outline(String text) {
        JButton b = base(text);
        b.setBackground(Color.WHITE);
        b.setForeground(Theme.BLUE);
        b.setBorder(BorderFactory.createLineBorder(Theme.BLUE, 1));
        return b;
    }

    public static JButton danger(String text) {
        JButton b = base(text);
        b.setBackground(Color.WHITE);
        b.setForeground(Theme.RED);
        b.setBorder(BorderFactory.createLineBorder(Theme.RED, 1));
        return b;
    }

    private static JButton base(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.FONT_BOLD);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(6, 12, 6, 12));
        return b;
    }
}
