package com.example.quiz.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.example.quiz.entity.Exam;
import com.example.quiz.service.ExamService;

@RestController
@RequestMapping("/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    // CREATE EXAM
    @PostMapping
    public Exam createExam(@RequestBody Exam exam,
                           @RequestParam Long subjectId) {
        return examService.saveExam(exam, subjectId);
    }

    // GET ALL EXAMS
    @GetMapping
    public List<Exam> getAllExams() {
        return examService.getAllExams();
    }

    // GET EXAM BY ID
    @GetMapping("/{id}")
    public Exam getExamById(@PathVariable Long id) {
        return examService.getExamById(id);
    }
    
    @PutMapping("/{id}")
    public Exam updateExam(
            @PathVariable Long id,
            @RequestBody Exam exam,
            @RequestParam Long subjectId) {

        return examService.updateExam(id, exam, subjectId);
    }
    @DeleteMapping("/{id}")
    public String deleteExam(@PathVariable Long id) {
        examService.deleteExam(id);
        return "Exam deleted successfully";
    }
}
