package sims.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);

    public MainFrame() {
        super("SIMS Student Information Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 560);
        setMinimumSize(new Dimension(720, 480));
        setLocationRelativeTo(null);

        JPanel nav = new JPanel(new GridLayout(0, 1, 0, 8));
        nav.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton studentsButton = new JButton("Students");
        JButton coursesButton = new JButton("Courses");
        JButton enrollmentButton = new JButton("Enrollment");
        JButton gradesButton = new JButton("Grades");
        JButton exitButton = new JButton("Exit");

        studentsButton.addActionListener(e -> switchPanel("students"));
        coursesButton.addActionListener(e -> switchPanel("courses"));
        enrollmentButton.addActionListener(e -> switchPanel("enrollment"));
        gradesButton.addActionListener(e -> switchPanel("grades"));
        exitButton.addActionListener(e -> System.exit(0));

        nav.add(studentsButton);
        nav.add(coursesButton);
        nav.add(enrollmentButton);
        nav.add(gradesButton);
        nav.add(exitButton);

        cardPanel.add(placeholderPanel("Students"), "students");
        cardPanel.add(placeholderPanel("Courses"), "courses");
        cardPanel.add(placeholderPanel("Enrollment"), "enrollment");
        cardPanel.add(placeholderPanel("Grades"), "grades");

        add(nav, BorderLayout.WEST);
        add(cardPanel, BorderLayout.CENTER);
    }

    private JPanel placeholderPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel(title + " management panel", JLabel.CENTER);
        label.setFont(new Font("SansSerif", Font.ITALIC, 16));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    // panel switching happens here: CardLayout.show swaps the visible panel
    private void switchPanel(String key) {
        cards.show(cardPanel, key);
    }
}
