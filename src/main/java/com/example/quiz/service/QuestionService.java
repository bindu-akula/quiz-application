

package com.example.quiz.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.quiz.entity.Question;
import com.example.quiz.entity.Subject;
import com.example.quiz.repository.QuestionRepository;
import com.example.quiz.repository.SubjectRepository;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final SubjectRepository subjectRepository;

    public QuestionService(QuestionRepository questionRepository,
                           SubjectRepository subjectRepository) {
        this.questionRepository = questionRepository;
        this.subjectRepository = subjectRepository;
    }

    public Question saveQuestion(Question question, Long subjectId) {

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found with id: " + subjectId));

        question.setSubject(subject);

        return questionRepository.save(question);
    }

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }
    
    public List<Question> getQuestionsBySubject(Long subjectId) {
        return questionRepository.findBySubject_Id(subjectId);
    }

    public Question updateQuestion(Integer id, Question updatedQuestion) {

        Question existingQuestion = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + id));

        existingQuestion.setQuestion(updatedQuestion.getQuestion());
        existingQuestion.setOptionA(updatedQuestion.getOptionA());
        existingQuestion.setOptionB(updatedQuestion.getOptionB());
        existingQuestion.setOptionC(updatedQuestion.getOptionC());
        existingQuestion.setOptionD(updatedQuestion.getOptionD());
        existingQuestion.setCorrectAnswer(updatedQuestion.getCorrectAnswer());

        return questionRepository.save(existingQuestion);
    }

    public void deleteQuestion(Integer id) {
        questionRepository.deleteById(id);
    }
}

