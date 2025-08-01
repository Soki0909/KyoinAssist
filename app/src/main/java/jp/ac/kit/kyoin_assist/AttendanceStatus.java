package jp.ac.kit.kyoin_assist;

public class AttendanceStatus {
    private final String studentId;
    private final String studentName;
    private String status; // "出席", "欠席", "遅刻"

    public AttendanceStatus(String studentId, String studentName, String initialStatus) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.status = initialStatus;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}