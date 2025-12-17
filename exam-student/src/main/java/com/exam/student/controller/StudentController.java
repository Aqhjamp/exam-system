package com.exam.student.controller;

import com.exam.student.service.StudentService;
import com.exam.student.vo.StudentExamInfoVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/query")
    public String query(@RequestParam String examNumber, Model model) {
        try {
            StudentExamInfoVO studentInfo = studentService.getStudentExamInfo(examNumber);
            model.addAttribute("studentInfo", studentInfo);
            model.addAttribute("success", true);
        } catch (RuntimeException e) {
            model.addAttribute("success", false);
            model.addAttribute("error", e.getMessage());
        }
        return "result";
    }
}