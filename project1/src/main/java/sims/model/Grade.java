package sims.model;

public class Grade {
    private final String studentId;
    private final String courseCode;
    private int score;

    public Grade(String studentId, String courseCode, int score) {
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.score = score;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public int getScore() {
        return score;
    }

    @Override
    public String toString() {
        return "Grade{studentId=" + studentId + ", courseCode=" + courseCode + ", score=" + score + "}";
    }
}
