package com.nayepankh;

import com.nayepankh.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Use the operating system's native look and feel where available.
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to Swing's default look and feel if the system one is unavailable.
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
