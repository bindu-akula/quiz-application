package com.example.quiz.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
@Entity
@Table(name = "questions")
public class Question 
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(nullable = false, length=500)
	private String question;
	
	@Column(nullable = false, length = 200)
	private String optionA;
	
	@Column(nullable = false, length = 200)
	private String optionB;
	
	@Column(nullable = false, length = 200)
	private String optionC;
	
	@Column(nullable = false, length = 200)
	private String optionD;
	
	@Column(nullable = false, length = 200)
	private String correctAnswer;
	
	public Question()
	{
		
	}
	public Question(String question, String optionA, String optionB, String optionC,
			String optionD, String correctAnswer)
	{
		this.question=question;
		this.optionA=optionA;
		this.optionB=optionB;
		this.optionC=optionC;
		this.optionD=optionD;
		this.correctAnswer=correctAnswer;
	}
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getQuestion() {
		return question;
	}
	public void setQuestion(String question) {
		this.question = question;
	}
	public String getOptionA() {
		return optionA;
	}
	public void setOptionA(String optionA) {
		this.optionA = optionA;
	}
	public String getOptionB() {
		return optionB;
	}
	public void setOptionB(String optionB) {
		this.optionB = optionB;
	}
	public String getOptionC() {
		return optionC;
	}
	public void setOptionC(String optionC) {
		this.optionC = optionC;
	}
	public String getOptionD() {
		return optionD;
	}
	public void setOptionD(String optionD) {
		this.optionD = optionD;
	}
	public String getCorrectAnswer() {
		return correctAnswer;
	}
	public void setCorrectAnswer(String correctAnswer) {
		this.correctAnswer = correctAnswer;
	}
	@ManyToOne
	@JoinColumn(name = "subject_id", nullable = false)
	private Subject subject;
	public Subject getSubject() {
	    return subject;
	}

	public void setSubject(Subject subject) {
	    this.subject = subject;
	}
}
 
