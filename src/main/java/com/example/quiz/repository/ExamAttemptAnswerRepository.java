package com.example.quiz.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.quiz.entity.ExamAttemptAnswer;

public interface ExamAttemptAnswerRepository
        extends JpaRepository<ExamAttemptAnswer, Long> {

    List<ExamAttemptAnswer> findByExamAttempt_Id(Long attemptId);

    Optional<ExamAttemptAnswer> findByExamAttempt_IdAndQuestion_Id(
            Long attemptId, Integer questionId);
}
