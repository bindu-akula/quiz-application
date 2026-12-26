package com.example.quiz.controller;

import org.springframework.web.bind.annotation.*;




import com.example.quiz.entity.ExamAttempt;
import com.example.quiz.service.ExamAttemptService;
import com.example.quiz.dto.ExamResultDTO;
import com.example.quiz.dto.ExamStartResponseDTO;
import com.example.quiz.dto.SubmitAnswersRequestDTO;
import com.example.quiz.dto.ExamHistoryDTO;
import java.util.List;
import com.example.quiz.dto.AdminExamResultDTO;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/exam-attempts")
public class ExamAttemptController {

    private final ExamAttemptService examAttemptService;

    public ExamAttemptController(ExamAttemptService examAttemptService) {
        this.examAttemptService = examAttemptService;
    }

    @PostMapping("/start")
    public ExamStartResponseDTO startExam(
            @RequestParam Long examId,
            Authentication authentication) {

        String loggedInEmail = authentication.getName();

        Integer loggedInStudentId =
                examAttemptService.getStudentIdByEmail(loggedInEmail);

        return examAttemptService.startExam(loggedInStudentId, examId);
    }
    
    @PutMapping("/{attemptId}/answers")
    public String saveAnswers(
            @PathVariable Long attemptId,
            @RequestBody SubmitAnswersRequestDTO request,
            Authentication authentication) {

        Integer loggedInStudentId =
                examAttemptService.getStudentIdByEmail(authentication.getName());

        examAttemptService.verifyAttemptOwnership(
                attemptId, loggedInStudentId);

        examAttemptService.saveAnswers(attemptId, request);

        return "Answers saved successfully";
    }
    @PutMapping("/{attemptId}/submit")
    public String submitExam(
            @PathVariable Long attemptId,
            Authentication authentication) {

        Integer loggedInStudentId =
                examAttemptService.getStudentIdByEmail(authentication.getName());

        examAttemptService.verifyAttemptOwnership(
                attemptId, loggedInStudentId);

        ExamAttempt attempt = examAttemptService.submitExam(attemptId);

        return "Exam submitted successfully. Your score is: "
                + attempt.getScore();
    }
    @GetMapping("/{attemptId}/result")
    public ExamResultDTO getExamResult(
            @PathVariable Long attemptId,
            Authentication authentication) {

        Integer loggedInStudentId =
                examAttemptService.getStudentIdByEmail(authentication.getName());

        examAttemptService.verifyAttemptOwnership(
                attemptId, loggedInStudentId);

        return examAttemptService.getExamResult(attemptId);
    }
@GetMapping("/student/{studentId}/history")
public List<ExamHistoryDTO> getStudentExamHistory(
        @PathVariable Integer studentId,
        Authentication authentication) {

    String loggedInEmail = authentication.getName();

    Integer loggedInStudentId =
            examAttemptService.getStudentIdByEmail(loggedInEmail);

    if (!loggedInStudentId.equals(studentId)) {
        throw new org.springframework.security.access.AccessDeniedException(
                "You are not allowed to view another student's history");
    }

    return examAttemptService.getStudentExamHistory(studentId);
}
@GetMapping("/admin/results")
public List<AdminExamResultDTO> getAllExamResults() {
    return examAttemptService.getAllExamResults();
}
}
