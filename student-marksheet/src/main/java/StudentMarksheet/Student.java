
package StudentMarksheet;

import jakarta.persistence.*;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String rollNumber;
    private String department;
    @ElementCollection
    @CollectionTable(
        name = "student_subject_marks",
        joinColumns = @JoinColumn(name = "student_id")
    )
    @MapKeyColumn(name = "subject_name")
    @Column(name = "marks")
    private Map<String, Integer> subjectMarks = new HashMap<>();

    public Student() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }
    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Map<String, Integer> getSubjectMarks() {
        return subjectMarks;
    }

    public void setSubjectMarks(Map<String, Integer> subjectMarks) {
        this.subjectMarks = subjectMarks;
    }

    public int getTotalMarks() {
        int total = 0;

    for (Integer mark : subjectMarks.values()) {
        if (mark != null) {
            total += mark;
        }
    }

    return total;
}

    public int getMaximumMarks() {
        return subjectMarks.size() * 100;
    }

    public double getPercentage() {
        if (subjectMarks.isEmpty()) {
            return 0;
        }

        return (getTotalMarks() * 100.0) / getMaximumMarks();
    }

    public String getGrade() {

        if (subjectMarks.isEmpty()) {
            return "N/A";
        }

        for (int mark : subjectMarks.values()) {
            if (mark < 35) {
                return "F";
            }
        }

        double percentage = getPercentage();

        if (percentage >= 90) return "A+";
        else if (percentage >= 80) return "A";
        else if (percentage >= 70) return "B";
        else if (percentage >= 60) return "C";
        else if (percentage >= 50) return "D";
        else return "E";
    }

    public String getResultStatus() {

        if (subjectMarks.isEmpty()) {
            return "NOT AVAILABLE";
        }

        for (int mark : subjectMarks.values()) {
            if (mark < 35) {
                return "FAIL";
            }
        }

        return "PASS";
    }
}
