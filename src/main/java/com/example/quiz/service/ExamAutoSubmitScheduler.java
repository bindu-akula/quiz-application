
package com.example.quiz.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.quiz.entity.ExamAttempt;
import com.example.quiz.repository.ExamAttemptRepository;

@Component
public class ExamAutoSubmitScheduler {

    private final ExamAttemptRepository examAttemptRepository;
    private final ExamAttemptService examAttemptService;

    public ExamAutoSubmitScheduler(
            ExamAttemptRepository examAttemptRepository,
            ExamAttemptService examAttemptService) {

        this.examAttemptRepository = examAttemptRepository;
        this.examAttemptService = examAttemptService;
    }

    @Scheduled(fixedRate = 10000)
    public void autoSubmitExpiredExams() {

        List<ExamAttempt> expiredAttempts =
                examAttemptRepository.findByStatusAndDeadlineTimeBefore(
                        "IN_PROGRESS",
                        LocalDateTime.now()
                );

        for (ExamAttempt attempt : expiredAttempts) {
            try {
                examAttemptService.submitExam(attempt.getId());

                System.out.println(
                        "Automatically submitted exam attempt: "
                        + attempt.getId()
                );

            } catch (Exception e) {
                System.out.println(
                        "Failed to submit attempt "
                        + attempt.getId() + ": " + e.getMessage()
                );
            }
        }
    }
}
