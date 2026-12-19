
package StudentMarksheet;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    public HomeController(
            StudentRepository studentRepository,
            SubjectRepository subjectRepository) {

        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
    }

    @GetMapping("/")
    public String home(Model model) {

        List<Student> students = studentRepository.findAll();
        List<Subject> subjects = subjectRepository.findAll();

        model.addAttribute("students", students);
        model.addAttribute("subjects", subjects);
        model.addAttribute("totalStudents", students.size());

        double highest = 0;
        double lowest = 0;
        double average = 0;
        int passedStudents = 0;
        int failedStudents = 0;

        if (!students.isEmpty()) {

            highest = students.get(0).getPercentage();
            lowest = students.get(0).getPercentage();

            double total = 0;

            for (Student student : students) {

                double percentage = student.getPercentage();

                if (percentage > highest) {
                    highest = percentage;
                }

                if (percentage < lowest) {
                    lowest = percentage;
                }

                total += percentage;

                if (student.getResultStatus().equals("PASS")) {
                    passedStudents++;
                } else {
                    failedStudents++;
                }
            }

            average = total / students.size();
        }

        model.addAttribute("highestPercentage", highest);
        model.addAttribute("lowestPercentage", lowest);
        model.addAttribute("averagePercentage", average);
        model.addAttribute("passedStudents", passedStudents);
        model.addAttribute("failedStudents", failedStudents);

        return "index";
    }
}
