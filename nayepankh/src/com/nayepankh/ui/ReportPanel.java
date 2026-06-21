package com.nayepankh.ui;

import com.nayepankh.service.ReportGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

/** Displays the generated summary report and lets the user export it to a text file. */
public class ReportPanel extends JPanel {

    private final ReportGenerator reportGenerator;
    private final JTextArea reportArea = new JTextArea();

    public ReportPanel(ReportGenerator reportGenerator) {
        this.reportGenerator = reportGenerator;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Reports");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.BLUE);
        add(title, BorderLayout.NORTH);

        reportArea.setFont(Theme.FONT_MONO);
        reportArea.setEditable(false);
        reportArea.setBackground(Theme.GRAY_BG);
        reportArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.add(buildToolbar(), BorderLayout.NORTH);
        center.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setBackground(Color.WHITE);

        JButton refreshBtn = Buttons.outline("Refresh Report");
        JButton exportBtn = Buttons.primary("Export to File (.txt)");

        refreshBtn.addActionListener(e -> refresh());
        exportBtn.addActionListener(e -> {
            try {
                String path = reportGenerator.exportToFile();
                JOptionPane.showMessageDialog(this,
                        "Report exported successfully to:\n" + path,
                        "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Could not export report: " + ex.getMessage(),
                        "Export Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        toolbar.add(refreshBtn);
        toolbar.add(exportBtn);
        return toolbar;
    }

    private void refresh() {
        reportArea.setText(reportGenerator.buildSummaryReport());
        reportArea.setCaretPosition(0);
    }
}
