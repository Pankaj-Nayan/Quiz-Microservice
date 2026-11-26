package com.quiz.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record QuestionRequest(
		@NotBlank @Size(max = 1000) String questionTitle,
		@NotBlank @Size(max = 500) String option1,
		@NotBlank @Size(max = 500) String option2,
		@NotBlank @Size(max = 500) String option3,
		@NotBlank @Size(max = 500) String option4,
		@NotBlank @Size(max = 500) String rightAnswer,
		@NotBlank @Size(max = 50) String difficultyLevel,
		@NotBlank @Size(max = 100) String category) {
}
