package com.example.quiz.repository;

import java.time.LocalDateTime;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.quiz.entity.ExamAttempt;

public interface ExamAttemptRepository
        extends JpaRepository<ExamAttempt, Long> {

	List<ExamAttempt> findByStatusAndDeadlineTimeBefore(
	        String status,
	        LocalDateTime currentTime
	);

boolean existsByStudent_IdAndExam_IdAndStatus(
        Integer studentId,
        Long examId,
        String statusafter 
);
Optional<ExamAttempt> findByStudent_IdAndExam_IdAndStatus(
        Integer studentId,
        Long examId,
        String status
);
List<ExamAttempt> findByStudent_Id(Integer studentId);
}
