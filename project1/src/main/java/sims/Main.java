package sims;

import sims.gui.MainFrame;
import sims.service.CourseService;
import sims.service.EnrollmentService;
import sims.service.StudentService;
import sims.ui.MainMenu;

import javax.swing.SwingUtilities;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

public class Main {
    private static StudentService studentService = new StudentService();
    private static CourseService courseService = new CourseService();
    private static EnrollmentService enrollmentService = new EnrollmentService();

    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--cli")) {
            new MainMenu().displayMenu();
        } else {
            SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
        }
    }

    public static java.nio.file.Path resolveDataFile(String relative) {
        java.util.List<java.nio.file.Path> candidates = new java.util.ArrayList<>();
        candidates.add(Paths.get("data", relative));
        try {
            java.net.URL codeSource = Main.class.getProtectionDomain().getCodeSource().getLocation();
            if (codeSource != null) {
                java.nio.file.Path classpathRoot = Paths.get(codeSource.toURI());
                java.nio.file.Path base = Files.isDirectory(classpathRoot) ? classpathRoot : classpathRoot.getParent();
                candidates.add(base.resolve("data").resolve(relative));
                java.nio.file.Path cur = base;
                for (int i = 0; i < 6 && cur != null; i++) {
                    candidates.add(cur.resolve("data").resolve(relative));
                    candidates.add(cur.resolve("project1").resolve("data").resolve(relative));
                    cur = cur.getParent();
                }
            }
        } catch (Exception ignored) {}
        for (java.nio.file.Path p : candidates) {
            if (Files.exists(p)) return p;
        }
        java.nio.file.Path fallback = Paths.get("data", relative);
        try { Files.createDirectories(fallback.getParent()); } catch (Exception ignored) {}
        return fallback;
    }
}
