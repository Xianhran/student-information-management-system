package sims.repository;

import sims.model.Grade;
import sims.Main;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * P2 起由 Jdbc 实现替代，保留以供对照。
 */
@Deprecated
public class CsvGradeRepository implements GradeRepository {
    private static String getFilePath() {
        return Main.resolveDataFile("grades.csv").toString();
    }

    private List<Grade> findAll() {
        List<Grade> list = new ArrayList<>();
        if (!Files.exists(Paths.get(getFilePath()))) {
            return list;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(getFilePath()))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", 3);
                if (parts.length >= 3) {
                    list.add(new Grade(parts[0].trim(), parts[1].trim(), Integer.parseInt(parts[2].trim())));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public void save(Grade grade) {
        List<Grade> list = findAll();
        for (int i = 0; i < list.size(); i++) {
            Grade existing = list.get(i);
            if (existing.getStudentId().equals(grade.getStudentId())
                    && existing.getCourseCode().equals(grade.getCourseCode())) {
                list.set(i, grade);
                writeAll(list);
                return;
            }
        }
        list.add(grade);
        writeAll(list);
    }

    @Override
    public Optional<Grade> find(String studentId, String courseCode) {
        for (Grade g : findAll()) {
            if (g.getStudentId().equals(studentId) && g.getCourseCode().equals(courseCode)) {
                return Optional.of(g);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Grade> findByStudent(String studentId) {
        List<Grade> result = new ArrayList<>();
        for (Grade g : findAll()) {
            if (g.getStudentId().equals(studentId)) {
                result.add(g);
            }
        }
        return result;
    }

    @Override
    public List<Grade> findByCourse(String courseCode) {
        List<Grade> result = new ArrayList<>();
        for (Grade g : findAll()) {
            if (g.getCourseCode().equals(courseCode)) {
                result.add(g);
            }
        }
        return result;
    }

    @Override
    public void deleteByStudent(String studentId) {
        List<Grade> list = findAll();
        list.removeIf(g -> g.getStudentId().equals(studentId));
        writeAll(list);
    }

    @Override
    public void deleteByCourse(String courseCode) {
        List<Grade> list = findAll();
        list.removeIf(g -> g.getCourseCode().equals(courseCode));
        writeAll(list);
    }

    private void writeAll(List<Grade> list) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(getFilePath()))) {
            bw.write("studentId,courseCode,score");
            bw.newLine();
            for (Grade g : list) {
                bw.write(g.getStudentId() + "," + g.getCourseCode() + "," + g.getScore());
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
