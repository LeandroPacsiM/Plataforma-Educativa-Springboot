package com.edu.plataforma.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class QuizRequest {

    @NotBlank(message = "La pregunta es obligatoria")
    private String question;

    @NotBlank(message = "La opción A es obligatoria")
    private String optionA;

    @NotBlank(message = "La opción B es obligatoria")
    private String optionB;

    private String optionC;

    @NotBlank(message = "La respuesta correcta es obligatoria")
    private String correctAnswer;

    @NotNull(message = "El courseId es obligatorio")
    private Long courseId;

    public QuizRequest() {}

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getOptionA() { return optionA; }
    public void setOptionA(String optionA) { this.optionA = optionA; }

    public String getOptionB() { return optionB; }
    public void setOptionB(String optionB) { this.optionB = optionB; }

    public String getOptionC() { return optionC; }
    public void setOptionC(String optionC) { this.optionC = optionC; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
}
