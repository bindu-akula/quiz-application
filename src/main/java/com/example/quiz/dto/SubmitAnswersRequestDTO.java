package com.example.quiz.dto;

import java.util.List;

public class SubmitAnswersRequestDTO {

    private List<AnswerRequestDTO> answers;

    public List<AnswerRequestDTO> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerRequestDTO> answers) {
        this.answers = answers;
    }
}
