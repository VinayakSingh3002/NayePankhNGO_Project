package com.nayepankh.ui;

import com.nayepankh.service.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** The main application window: header banner, left navigation, and a content area that swaps panels. */
public class MainFrame extends JFrame {

    private final JPanel contentArea = new JPanel(new BorderLayout());

    public MainFrame() {
        super("NayePankh Foundation - NGO Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);

        // Services (each owns its own file-backed repository under data/)
        BeneficiaryService beneficiaryService = new BeneficiaryService();
        DonorService donorService = new DonorService();
        VolunteerService volunteerService = new VolunteerService();
        EventService eventService = new EventService();
        ReportGenerator reportGenerator = new ReportGenerator(beneficiaryService, donorService, volunteerService, eventService);

        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildSidebar(beneficiaryService, donorService, volunteerService, eventService, reportGenerator), BorderLayout.WEST);
        add(contentArea, BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        showPanel(new DashboardPanel(beneficiaryService, donorService, volunteerService, eventService));
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.DARK_BLUE);
        header.setPreferredSize(new Dimension(0, 64));
        header.setBorder(new EmptyBorder(8, 20, 8, 20));

        JLabel logo = new JLabel("\uD83D\uDD4A  NayePankh Foundation");
        logo.setFont(new Font("SansSerif", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);

        JLabel sub = new JLabel("NGO Management System");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(200, 220, 250));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(logo);
        left.add(sub);

        header.add(left, BorderLayout.WEST);
        return header;
    }

    private JPanel buildSidebar(BeneficiaryService bs, DonorService ds, VolunteerService vs,
                                 EventService es, ReportGenerator rg) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.BLUE);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(new EmptyBorder(16, 0, 16, 0));

        sidebar.add(navButton("\uD83C\uDFE0  Dashboard", () -> showPanel(new DashboardPanel(bs, ds, vs, es))));
        sidebar.add(navButton("\uD83D\uDC65  Beneficiaries", () -> showPanel(new BeneficiaryPanel(bs))));
        sidebar.add(navButton("\uD83D\uDCB0  Donors", () -> showPanel(new DonorPanel(ds))));
        sidebar.add(navButton("\uD83D\uDE4B  Volunteers", () -> showPanel(new VolunteerPanel(vs))));
        sidebar.add(navButton("\uD83D\uDCC5  Events", () -> showPanel(new EventPanel(es))));
        sidebar.add(navButton("\uD83D\uDCCA  Reports", () -> showPanel(new ReportPanel(rg))));
        sidebar.add(Box.createVerticalGlue());

        return sidebar;
    }

    private JButton navButton(String label, Runnable action) {
        JButton btn = new JButton(label);
        btn.setFont(Theme.FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(Theme.BLUE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setBorder(new EmptyBorder(10, 20, 10, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        btn.getModel().addChangeListener(e -> {
            if (btn.getModel().isRollover()) btn.setBackground(Theme.DARK_BLUE);
            else btn.setBackground(Theme.BLUE);
        });
        return btn;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        JLabel lbl = new JLabel("NayePankh Foundation NGO Management System | UP Govt. Registered | 80G & 12A Certified");
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(Color.GRAY);
        footer.add(lbl);
        return footer;
    }

    private void showPanel(JPanel panel) {
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }
}
