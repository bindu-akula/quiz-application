package com.example.quiz.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.quiz.entity.Exam;
import com.example.quiz.entity.Subject;
import com.example.quiz.repository.ExamRepository;
import com.example.quiz.repository.SubjectRepository;

@Service
public class ExamService {

    private final ExamRepository examRepository;
    private final SubjectRepository subjectRepository;

    public ExamService(ExamRepository examRepository,
                       SubjectRepository subjectRepository) {
        this.examRepository = examRepository;
        this.subjectRepository = subjectRepository;
    }

    public Exam saveExam(Exam exam, Long subjectId) {

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        exam.setSubject(subject);

        return examRepository.save(exam);
    }
    
    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    public Exam getExamById(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
    }
    
    public Exam updateExam(Long id, Exam updatedExam, Long subjectId) {

        Exam existingExam = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        existingExam.setDurationMinutes(updatedExam.getDurationMinutes());
        existingExam.setTotalQuestions(updatedExam.getTotalQuestions());
        existingExam.setSubject(subject);

        return examRepository.save(existingExam);
    }
    
    public void deleteExam(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        examRepository.delete(exam);
    }
}
