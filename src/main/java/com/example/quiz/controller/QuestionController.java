package com.example.quiz.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.quiz.entity.Question;
import com.example.quiz.service.QuestionService;

@RestController
@RequestMapping("/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }
    //CREATE
    @PostMapping
    public Question createQuestion(@RequestBody Question question, @RequestParam Long subjectId) {
        return questionService.saveQuestion(question, subjectId);
    }
    
    //READ
    @GetMapping
    public List<Question> getAllQuestions() {
        return questionService.getAllQuestions();
    }
    
 // GET QUESTIONS BY SUBJECT
    @GetMapping("/subject/{subjectId}")
    public List<Question> getQuestionsBySubject(@PathVariable Long subjectId) {
        return questionService.getQuestionsBySubject(subjectId);
    }
    
    //UPDATE
    @PutMapping("/{id}")
    public Question updateQuestion(
            @PathVariable Integer id,
            @RequestBody Question question) {

        return questionService.updateQuestion(id, question);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public String deleteQuestion(@PathVariable Integer id) {

        questionService.deleteQuestion(id);

        return "Question deleted successfully";
    }
}