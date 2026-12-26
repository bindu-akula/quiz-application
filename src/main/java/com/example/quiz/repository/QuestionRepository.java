package com.example.quiz.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.quiz.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, Integer>
{
    List<Question> findBySubject_Id(Long subjectId);
}