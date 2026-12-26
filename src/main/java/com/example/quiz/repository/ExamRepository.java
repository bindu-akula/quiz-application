package com.example.quiz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.quiz.entity.Exam;

public interface ExamRepository extends JpaRepository<Exam, Long> {

}