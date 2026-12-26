package com.example.quiz.service;

import java.time.LocalDateTime;



import org.springframework.stereotype.Service;
import com.example.quiz.dto.ExamStartResponseDTO;
import com.example.quiz.dto.SubmitAnswersRequestDTO;
import com.example.quiz.entity.Exam;
import com.example.quiz.entity.ExamAttempt;
import com.example.quiz.entity.Student;
import com.example.quiz.repository.ExamAttemptRepository;
import com.example.quiz.repository.ExamRepository;
import com.example.quiz.repository.StudentRepository;
import java.util.List;
import com.example.quiz.entity.Question;
import com.example.quiz.repository.QuestionRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Collectors;

import com.example.quiz.dto.AnswerRequestDTO;
import com.example.quiz.dto.ExamQuestionDTO;
import com.example.quiz.dto.ExamResultDTO;
import com.example.quiz.entity.ExamAttemptAnswer;
import com.example.quiz.repository.ExamAttemptAnswerRepository;
import com.example.quiz.dto.ExamHistoryDTO;
import com.example.quiz.dto.AdminExamResultDTO;

@Service
public class ExamAttemptService {

    private final ExamAttemptRepository examAttemptRepository;
    private final StudentRepository studentRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final ExamAttemptAnswerRepository examAttemptAnswerRepository;

    public ExamAttemptService(
            ExamAttemptRepository examAttemptRepository,
            StudentRepository studentRepository,
            ExamRepository examRepository,
            QuestionRepository questionRepository,
            ExamAttemptAnswerRepository examAttemptAnswerRepository) {

        this.examAttemptRepository = examAttemptRepository;
        this.studentRepository = studentRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.examAttemptAnswerRepository = examAttemptAnswerRepository;
    }

    public ExamStartResponseDTO startExam(Integer studentId, Long examId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        ExamAttempt activeAttempt =
                examAttemptRepository.findByStudent_IdAndExam_IdAndStatus(
                        studentId,
                        examId,
                        "IN_PROGRESS"
                ).orElse(null);

        if (activeAttempt != null) {

            List<ExamAttemptAnswer> existingAnswers =
                    examAttemptAnswerRepository.findByExamAttempt_Id(
                            activeAttempt.getId()
                    );

            List<ExamQuestionDTO> existingQuestions = existingAnswers.stream()
                    .map(answer -> {
                        Question question = answer.getQuestion();

                        return new ExamQuestionDTO(
                                question.getId(),
                                question.getQuestion(),
                                question.getOptionA(),
                                question.getOptionB(),
                                question.getOptionC(),
                                question.getOptionD()
                        );
                    })
                    .collect(Collectors.toList());

            return new ExamStartResponseDTO(
                    activeAttempt.getId(),
                    activeAttempt.getStartTime(),
                    activeAttempt.getDeadlineTime(),
                    activeAttempt.getStatus(),
                    existingQuestions
            );
        }
        List<Question> questions = questionRepository.findBySubject_Id(
                exam.getSubject().getId()
        );
        if (questions.size() < exam.getTotalQuestions()) {
            throw new RuntimeException(
                "Not enough questions available for this exam"
            );
        }
        
        Collections.shuffle(questions);

        List<Question> selectedQuestions = questions.subList(
                0,
                exam.getTotalQuestions()
        );
        List<ExamQuestionDTO> questionDTOs = selectedQuestions.stream()
                .map(question -> new ExamQuestionDTO(
                        question.getId(),
                        question.getQuestion(),
                        question.getOptionA(),
                        question.getOptionB(),
                        question.getOptionC(),
                        question.getOptionD()
                ))
                .collect(Collectors.toList());
        
        ExamAttempt attempt = new ExamAttempt();

        attempt.setStudent(student);
        attempt.setExam(exam);
        LocalDateTime startTime = LocalDateTime.now();

        attempt.setStartTime(startTime);

        attempt.setDeadlineTime(
                startTime.plusMinutes(exam.getDurationMinutes()));
        attempt.setScore(0);
        attempt.setStatus("IN_PROGRESS");

        ExamAttempt savedAttempt = examAttemptRepository.save(attempt);
        
        for (Question question : selectedQuestions) {

            ExamAttemptAnswer answer = new ExamAttemptAnswer();

            answer.setExamAttempt(savedAttempt);
            answer.setQuestion(question);
            answer.setSelectedAnswer(null);

            examAttemptAnswerRepository.save(answer);
        }

        return new ExamStartResponseDTO(
                savedAttempt.getId(),
                savedAttempt.getStartTime(),
                savedAttempt.getDeadlineTime(),
                savedAttempt.getStatus(),
                questionDTOs
        );
    }
    
        public void saveAnswers(
                Long attemptId,
                SubmitAnswersRequestDTO request) {

            ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                    .orElseThrow(() -> new RuntimeException("Exam attempt not found"));

            if (!"IN_PROGRESS".equals(attempt.getStatus())) {
                throw new RuntimeException("Exam is not in progress");
            }

            if (LocalDateTime.now().isAfter(attempt.getDeadlineTime())) {
                throw new RuntimeException("Exam time has expired");
            }

            for (AnswerRequestDTO answerDTO : request.getAnswers()) {

                ExamAttemptAnswer answer = examAttemptAnswerRepository
                        .findByExamAttempt_IdAndQuestion_Id(
                                attemptId,
                                answerDTO.getQuestionId()
                        )
                        .orElseThrow(() -> new RuntimeException(
                                "Question does not belong to this exam attempt"
                        ));

                String selectedAnswer = answerDTO.getSelectedAnswer();

                if (selectedAnswer != null &&
                        !List.of("A", "B", "C", "D").contains(selectedAnswer)) {
                    throw new RuntimeException("Invalid answer option");
                }

                answer.setSelectedAnswer(selectedAnswer);

                examAttemptAnswerRepository.save(answer);
            }
         
    }
        public ExamAttempt submitExam(Long attemptId) {

            ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                    .orElseThrow(() -> new RuntimeException("Exam attempt not found"));

            if (!"IN_PROGRESS".equals(attempt.getStatus())) {
                throw new RuntimeException("Exam is already submitted");
            }

            List<ExamAttemptAnswer> answers =
                    examAttemptAnswerRepository.findByExamAttempt_Id(attemptId);

            int score = 0;

            for (ExamAttemptAnswer answer : answers) {

            	String selectedAnswer = answer.getSelectedAnswer();

            	Question question = answer.getQuestion();

            	String selectedOption = null;

            	if (selectedAnswer != null) {

            	    switch (selectedAnswer.toUpperCase()) {
            	        case "A":
            	            selectedOption = question.getOptionA();
            	            break;

            	        case "B":
            	            selectedOption = question.getOptionB();
            	            break;

            	        case "C":
            	            selectedOption = question.getOptionC();
            	            break;

            	        case "D":
            	            selectedOption = question.getOptionD();
            	            break;
            	    }
            	}

            	String correctAnswer = question.getCorrectAnswer();

            	// Temporary debugging statements
            	System.out.println("Question ID: " + question.getId());
            	System.out.println("Selected Answer: " + selectedAnswer);
            	System.out.println("Selected Option Text: " + selectedOption);
            	System.out.println("Correct Answer: " + correctAnswer);

            	if (selectedOption != null &&
            	        selectedOption.trim().equalsIgnoreCase(correctAnswer.trim())) {
            	    score++;
            	}

            	System.out.println("Current Score: " + score);
            }

            attempt.setScore(score);
            attempt.setStatus("SUBMITTED");
            attempt.setEndTime(LocalDateTime.now());

            return examAttemptRepository.save(attempt);
        }

public ExamResultDTO getExamResult(Long attemptId) {

    ExamAttempt attempt = examAttemptRepository.findById(attemptId)
            .orElseThrow(() -> new RuntimeException("Exam attempt not found"));

    if (!"SUBMITTED".equals(attempt.getStatus())) {
        throw new RuntimeException("Exam result is not available yet");
    }

   
    ExamResultDTO result = new ExamResultDTO();

    result.setAttemptId(attempt.getId());
    result.setSubjectName(attempt.getExam().getSubject().getName());
    result.setTotalQuestions(attempt.getExam().getTotalQuestions());
    result.setScore(attempt.getScore());
    result.setStatus(attempt.getStatus());
    
    double percentage =
            (attempt.getScore() * 100.0) / attempt.getExam().getTotalQuestions();

    result.setPercentage(percentage);

    if (percentage >= 40) {
        result.setResult("PASS");
    } else {
        result.setResult("FAIL");
    }

    return result;
}

public List<ExamHistoryDTO> getStudentExamHistory(Integer studentId) {

    List<ExamAttempt> attempts =
            examAttemptRepository.findByStudent_Id(studentId);

    List<ExamHistoryDTO> history = new ArrayList<>();

    for (ExamAttempt attempt : attempts) {

        ExamHistoryDTO dto = new ExamHistoryDTO();

        dto.setAttemptId(attempt.getId());
        dto.setExamId(attempt.getExam().getId());
        dto.setSubjectName(attempt.getExam().getSubject().getName());
        dto.setStartTime(attempt.getStartTime());
        dto.setScore(attempt.getScore());
        dto.setStatus(attempt.getStatus());

        // Get total questions
        Integer totalQuestions = attempt.getExam().getTotalQuestions();
        dto.setTotalQuestions(totalQuestions);

        // Calculate percentage
        double percentage = 0.0;

        if (totalQuestions != null && totalQuestions > 0) {
            percentage = (attempt.getScore() * 100.0) / totalQuestions;
        }

        dto.setPercentage(percentage);

        // Set result and submission time
        if ("SUBMITTED".equals(attempt.getStatus())) {

            dto.setResult(percentage >= 40 ? "PASS" : "FAIL");

            dto.setSubmittedAt(attempt.getEndTime());
        }

        history.add(dto);
    }

    return history;
}

   
public List<AdminExamResultDTO> getAllExamResults() {

    List<ExamAttempt> attempts = examAttemptRepository.findAll();

    List<AdminExamResultDTO> results = new java.util.ArrayList<>();

    for (ExamAttempt attempt : attempts) {

        if (!"SUBMITTED".equals(attempt.getStatus())) {
            continue;
        }

        AdminExamResultDTO dto = new AdminExamResultDTO();

        dto.setAttemptId(attempt.getId());
        dto.setStudentName(attempt.getStudent().getName());
        dto.setStudentEmail(attempt.getStudent().getEmail());
        dto.setSubjectName(attempt.getExam().getSubject().getName());

        dto.setScore(attempt.getScore());

        Integer totalQuestions = attempt.getExam().getTotalQuestions();
        dto.setTotalQuestions(totalQuestions);

        double percentage = totalQuestions > 0
                ? (attempt.getScore() * 100.0) / totalQuestions
                : 0.0;

        dto.setPercentage(percentage);
        dto.setResult(percentage >= 40 ? "PASS" : "FAIL");
        dto.setStatus(attempt.getStatus());
        dto.setSubmittedAt(attempt.getEndTime());

        results.add(dto);
    }

    return results;
}
public Integer getStudentIdByEmail(String email) {

    Student student = studentRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));

    return student.getId();
}
public void verifyAttemptOwnership(Long attemptId, Integer studentId) {

    ExamAttempt attempt = examAttemptRepository.findById(attemptId)
            .orElseThrow(() -> new RuntimeException("Exam attempt not found"));

    if (!attempt.getStudent().getId().equals(studentId)) {
        throw new org.springframework.security.access.AccessDeniedException(
                "You are not allowed to access another student's exam attempt"
        );
    }
}
}
