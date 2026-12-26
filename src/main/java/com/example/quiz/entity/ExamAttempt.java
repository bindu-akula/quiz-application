package com.example.quiz.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class ExamAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
    
    private LocalDateTime deadlineTime;

    private Integer score;

    private String status;

    public ExamAttempt() {
    }

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Integer getScore() {
		return score;
	}

	public void setScore(Integer score) {
		this.score = score;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}
	public void setDeadlineTime(LocalDateTime deadlineTime) {
	    this.deadlineTime = deadlineTime;
	}
	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}

	public LocalDateTime getEndTime() {
		return endTime;
	}

	public void setEndTime(LocalDateTime endTime) {
		this.endTime = endTime;
	}

    // Generate getters and setters for all fields.
	public Student getStudent() {
	    return student;
	}

	public void setStudent(Student student) {
	    this.student = student;
	}
	public Exam getExam() {
	    return exam;
	}

	public void setExam(Exam exam) {
	    this.exam = exam;
	}
	public Long getId() {
	    return id;
	}
	public LocalDateTime getDeadlineTime() {
	    return deadlineTime;
	}

	
}
