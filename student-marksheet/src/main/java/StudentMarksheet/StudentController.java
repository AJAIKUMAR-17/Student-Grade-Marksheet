package StudentMarksheet;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.List;
import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

@Controller
public class StudentController {

    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    public StudentController(
        StudentRepository studentRepository,
        SubjectRepository subjectRepository) {

    this.studentRepository = studentRepository;
    this.subjectRepository = subjectRepository;
}
@PostMapping("/addSubject")
public String addSubject(@RequestParam String subjectName) {

    String name = subjectName.trim();

    if (!name.isEmpty()
            && !subjectRepository.existsByNameIgnoreCase(name)) {

        subjectRepository.save(new Subject(name));
    }

    return "redirect:/";
}
@GetMapping("/deleteSubject/{id}")
public String deleteSubject(@PathVariable Long id) {

    Subject subject = subjectRepository.findById(id).orElse(null);

    if (subject != null) {

        String subjectName = subject.getName();

        List<Student> students = studentRepository.findAll();

        for (Student student : students) {
            student.getSubjectMarks().remove(subjectName);
            studentRepository.save(student);
        }

        subjectRepository.delete(subject);
    }

    return "redirect:/";
}

    
@PostMapping("/saveStudent")
public String saveStudent(
        @RequestParam String name,
        @RequestParam String rollNumber,
        @RequestParam String department,
        @RequestParam Map<String, String> marks) {

    Student student = new Student();

    student.setName(name);
    student.setRollNumber(rollNumber);
    student.setDepartment(department);
    Map<String, Integer> subjectMarks = new java.util.HashMap<>();

    List<Subject> subjects = subjectRepository.findAll();

    for (Subject subject : subjects) {

        String subjectName = subject.getName();

        String markValue = marks.get(subjectName);

        if (markValue == null || markValue.trim().isEmpty()) {
            subjectMarks.put(subjectName, 0);
        } else {
            subjectMarks.put(subjectName, Integer.parseInt(markValue));
        }
    }

    student.setSubjectMarks(subjectMarks);

    studentRepository.save(student);

    return "redirect:/";
}


@GetMapping("/deleteStudent/{id}")
public String deleteStudent(@PathVariable Long id) {

    studentRepository.deleteById(id);

    return "redirect:/";
}
@GetMapping("/editStudent/{id}")
public String editStudent(@PathVariable Long id, Model model) {

    Student student = studentRepository.findById(id).orElseThrow();

    List<Subject> subjects = subjectRepository.findAll();

    model.addAttribute("student", student);
    model.addAttribute("subjects", subjects);

    return "edit";
}
@PostMapping("/updateStudent")
public String updateStudent(
        @RequestParam Long id,
        @RequestParam String name,
        @RequestParam String rollNumber,
        @RequestParam Map<String, String> marks) {

    Student student = studentRepository.findById(id).orElseThrow();

    student.setName(name);
    student.setRollNumber(rollNumber);

    Map<String, Integer> subjectMarks = new java.util.HashMap<>();

    List<Subject> subjects = subjectRepository.findAll();

    for (Subject subject : subjects) {

        String subjectName = subject.getName();
        String markValue = marks.get(subjectName);

        if (markValue == null || markValue.trim().isEmpty()) {
            subjectMarks.put(subjectName, 0);
        } else {
            subjectMarks.put(subjectName, Integer.parseInt(markValue));
        }
    }

    student.setSubjectMarks(subjectMarks);

    studentRepository.save(student);

    return "redirect:/";
}
  

@GetMapping("/export")
public void exportExcel(HttpServletResponse response) throws IOException {

    List<Student> students = studentRepository.findAll();
    List<Subject> subjects = subjectRepository.findAll();

    response.setContentType(
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    response.setHeader(
        "Content-Disposition",
        "attachment; filename=StudentRecords.xlsx"
    );

    Workbook workbook = new XSSFWorkbook();
    Sheet sheet = workbook.createSheet("Student Records");

    Row header = sheet.createRow(0);

    int column = 0;

    header.createCell(column++).setCellValue("ID");
    header.createCell(column++).setCellValue("Name");
    header.createCell(column++).setCellValue("Roll Number");

    for (Subject subject : subjects) {
        header.createCell(column++).setCellValue(subject.getName());
    }

    header.createCell(column++).setCellValue("Total");
    header.createCell(column++).setCellValue("Maximum Marks");
    header.createCell(column++).setCellValue("Percentage");
    header.createCell(column++).setCellValue("Grade");
    header.createCell(column++).setCellValue("Result Status");

    int rowNum = 1;

    for (Student student : students) {

        Row row = sheet.createRow(rowNum++);
        column = 0;

        row.createCell(column++).setCellValue(student.getId());
        row.createCell(column++).setCellValue(student.getName());
        row.createCell(column++).setCellValue(student.getRollNumber());

        for (Subject subject : subjects) {
            int marks = student.getSubjectMarks()
                    .getOrDefault(subject.getName(), 0);

            row.createCell(column++).setCellValue(marks);
        }

        row.createCell(column++).setCellValue(student.getTotalMarks());
        row.createCell(column++).setCellValue(student.getMaximumMarks());
        row.createCell(column++).setCellValue(student.getPercentage());
        row.createCell(column++).setCellValue(student.getGrade());
        row.createCell(column++).setCellValue(student.getResultStatus());
    }

    for (int i = 0; i < column; i++) {
        sheet.autoSizeColumn(i);
    }

    workbook.write(response.getOutputStream());
    workbook.close();
}



@GetMapping("/exportPDF")
public void exportPDF(HttpServletResponse response) throws IOException {

    List<Student> students = studentRepository.findAll();
    List<Subject> subjects = subjectRepository.findAll();

    response.setContentType("application/pdf");
    response.setHeader(
        "Content-Disposition",
        "attachment; filename=StudentMarksheets.pdf"
    );

    try (PDDocument document = new PDDocument()) {

        for (Student student : students) {

            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream content =
                    new PDPageContentStream(document, page)) {
                        content.setStrokingColor(0.29f, 0.22f, 0.51f);
                        content.setLineWidth(1.5f);
                        content.addRect(25, 25, 545, 792);
                        content.stroke();
                        PDType1Font normal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
                        PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

                content.beginText();
                content.setFont(bold, 22);
                content.newLineAtOffset(145, 750);
                content.showText("STUDENT MARKSHEET");
                content.endText();

                content.beginText();
                content.setFont(bold, 14);
                content.newLineAtOffset(50, 700);
                content.showText("Student Details");
                content.endText();

                String[] details = {
                    "Name: " + student.getName(),
                    "Roll Number: " + student.getRollNumber()
                };

                int y = 670;

                for (String detail : details) {
                    content.beginText();
                    content.setFont(normal, 12);
                    content.newLineAtOffset(50, y);
                    content.showText(detail);
                    content.endText();
                    y -= 25;
                }

                content.beginText();
                content.setFont(bold, 14);
                content.newLineAtOffset(50, y - 10);
                content.showText("Subject-wise Marks");
                content.endText();

                int rowY = y - 50;

                for (Subject subject : subjects) {

                    int marks = student.getSubjectMarks()
                            .getOrDefault(subject.getName(), 0);

                    content.beginText();
                    content.setFont(normal, 12);
                    content.newLineAtOffset(50, rowY);
                    content.showText(
                        subject.getName() + ": " + marks + " / 100"
                    );
                    content.endText();

                    rowY -= 25;
                }

                rowY -= 15;

                content.beginText();
                content.setFont(bold, 14);
                content.newLineAtOffset(50, rowY);
                content.showText("Final Result");
                content.endText();

                String[] results = {
                    "Total Marks: " + student.getTotalMarks()
                        + " / " + student.getMaximumMarks(),
                    "Percentage: " + student.getPercentage() + "%",
                    "Grade: " + student.getGrade(),
                    "Result Status: " + student.getResultStatus()
                };

                rowY -= 30;

                for (String result : results) {
                    content.beginText();
                    content.setFont(normal, 12);
                    content.newLineAtOffset(50, rowY);
                    content.showText(result);
                    content.endText();
                    rowY -= 25;
                }
            }
        }

        document.save(response.getOutputStream());
    }
}



@GetMapping({"/downloadMarksheet/{id}", "/viewMarksheetPDF/{id}"})
public void downloadMarksheet(
        @PathVariable Long id,
HttpServletResponse response,
HttpServletRequest request) throws IOException {

    Student student = studentRepository.findById(id).orElse(null);

    if (student == null) {
        response.sendError(HttpServletResponse.SC_NOT_FOUND,
                "Student not found");
        return;
    }

    List<Subject> subjects = subjectRepository.findAll();

    response.setContentType("application/pdf");
    String filename = "Marksheet_" + student.getRollNumber() + ".pdf";

if (request.getRequestURI().contains("/viewMarksheetPDF/")) {
    response.setHeader("Content-Disposition", "inline; filename=" + filename);
} else {
    response.setHeader("Content-Disposition", "attachment; filename=" + filename);
}

    try (PDDocument document = new PDDocument()) {

        PDPage page = new PDPage();
        document.addPage(page);

        try (PDPageContentStream content =
                new PDPageContentStream(document, page)) {
                    content.setStrokingColor(0.29f, 0.22f, 0.51f);
                    content.setLineWidth(1.5f);
                    content.addRect(25, 25, 562, 742);
                    content.stroke();

            PDType1Font normal = new PDType1Font(
                Standard14Fonts.FontName.HELVETICA
            );

            PDType1Font bold = new PDType1Font(
                Standard14Fonts.FontName.HELVETICA_BOLD
            );

           
            content.beginText();
            content.setFont(bold, 24);
            float collegeNameWidth=bold.getStringWidth("Abcdef Engineering College") / 1000 * 24;
            float centerX =(page.getMediaBox().getWidth() - collegeNameWidth) / 2;
            content.newLineAtOffset(centerX, 725);
            content.showText("Abcdef Engineering College");
            content.endText();

            content.beginText();
            content.setFont(normal, 12);
            content.newLineAtOffset(175, 695);
            content.showText("ACADEMIC PERFORMANCE REPORT");
            content.endText();

            
            content.setStrokingColor(0.29f, 0.22f, 0.51f);
            content.setLineWidth(2);
            content.moveTo(40, 670);
            content.lineTo(555, 670);
            content.stroke();

    
            content.beginText();
            content.setFont(bold, 19);
            content.newLineAtOffset(190, 640);
            content.showText("STUDENT MARKSHEET");
            content.endText();

            
            content.beginText();
            content.setFont(bold, 14);
            content.newLineAtOffset(50, 590);
            content.showText("STUDENT DETAILS");
            content.endText();

            String[] details = {
    "Student Name: " + student.getName(),
    "Roll Number: " + student.getRollNumber(),
    "Department: " + student.getDepartment()
};

            int y = 570;

            for (String detail : details) {
                content.beginText();
                content.setFont(normal, 12);
                content.newLineAtOffset(50, y);
                content.showText(detail);
                content.endText();
                y -= 25;
            }

            
            int tableY = 500;

            content.setNonStrokingColor(0.29f, 0.22f, 0.51f);
            content.addRect(45, tableY - 25, 510, 32);
            content.fill();

            content.setNonStrokingColor(1f, 1f, 1f);
            String[] headers = {"SUBJECT", "MAXIMUM MARKS", "OBTAINED MARKS"};

            int[] positions = {60, 260, 425};

            for (int i = 0; i < headers.length; i++) {
                content.beginText();
                content.setFont(bold, 10);
                content.newLineAtOffset(positions[i], tableY - 13);
                content.showText(headers[i]);
                content.endText();
            }

            
            int rowY = tableY - 55;

            content.setNonStrokingColor(0f, 0f, 0f);

            for (Subject subject : subjects) {

                int marks = student.getSubjectMarks()
                        .getOrDefault(subject.getName(), 0);

                content.beginText();
                content.setFont(normal, 12);
                content.newLineAtOffset(60, rowY);
                content.showText(subject.getName());
                content.endText();

                content.beginText();
                content.setFont(normal, 12);
                content.newLineAtOffset(300, rowY);
                content.showText("100");
                content.endText();

                content.beginText();
                content.setFont(normal, 12);
                content.newLineAtOffset(460, rowY);
                content.showText(String.valueOf(marks));
                content.endText();

                content.setStrokingColor(0.82f, 0.80f, 0.88f);
                content.setLineWidth(0.8f);
                content.moveTo(45, rowY - 10);
                content.lineTo(555, rowY - 10);
                content.stroke();

                rowY -= 30;
            }

        
            rowY -= 20;

            content.beginText();
            content.setFont(bold, 17);
            content.newLineAtOffset(50, rowY);
            content.showText("FINAL RESULT");
            content.endText();

            String[] results = {
                "Total Marks: " + student.getTotalMarks()
                    + " / " + student.getMaximumMarks(),
                "Percentage: " + String.format("%.2f", student.getPercentage()) + "%",
                "Grade: " + student.getGrade(),
                "Result Status: " + student.getResultStatus()
            };

            rowY -= 30;

            for (String result : results) {
                content.beginText();
                content.setFont(normal, 13);
                content.newLineAtOffset(60, rowY);
                content.showText(result);
                content.endText();
                rowY -= 25;
            }

            
            content.setStrokingColor(0.31f, 0.31f, 0.31f);
            content.moveTo(70, 100);
            content.lineTo(210, 100);
            content.moveTo(360, 100);
            content.lineTo(500, 100);
            content.stroke();

            content.beginText();
            content.setFont(normal, 10);
            content.newLineAtOffset(95, 75);
            content.showText("CLASS TEACHER");
            content.endText();

            content.beginText();
            content.setFont(normal, 10);
            content.newLineAtOffset(390, 75);
            content.showText("PRINCIPAL");
            content.endText();
        }

        document.save(response.getOutputStream());
    }
}
@GetMapping("/printMarksheet/{id}")
public String printMarksheet(
        @PathVariable Long id,
        Model model) {

    Student student = studentRepository.findById(id).orElse(null);

    if (student == null) {
        return "redirect:/";
    }

    model.addAttribute("student", student);

    return "print";
}
@GetMapping("/viewStudent/{id}")
public String viewStudent(@PathVariable Long id, Model model) {

    Student student = studentRepository.findById(id).orElse(null);

    if (student == null) {
        return "redirect:/";
    }

    List<Subject> subjects = subjectRepository.findAll();

    model.addAttribute("student", student);
    model.addAttribute("subjects", subjects);

    return "view";
}
}

