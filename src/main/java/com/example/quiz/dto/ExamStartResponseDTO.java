package com.example.quiz.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ExamStartResponseDTO {

    private Long attemptId;
    private LocalDateTime startTime;
    //private LocalDateTime endTime;
    private LocalDateTime deadlineTime;
    private String status;
    private List<ExamQuestionDTO> questions;

    public ExamStartResponseDTO(
            Long attemptId,
            LocalDateTime startTime,
            LocalDateTime deadlineTime,
            String status,
            List<ExamQuestionDTO> questions) {

        this.attemptId = attemptId;
        this.startTime = startTime;
        this.deadlineTime = deadlineTime;
        this.status = status;
        this.questions = questions;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getDeadlineTime() {
        return deadlineTime;
    }
    public String getStatus() {
        return status;
    }

    public List<ExamQuestionDTO> getQuestions() {
        return questions;
    }
}
