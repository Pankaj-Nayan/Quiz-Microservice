package com.quiz.quiz.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateQuizRequest(
		@NotBlank @Size(max = 200) String title,
		@NotBlank @Size(max = 100) String category,
		@NotBlank @Size(max = 50) String difficultyLevel,
		@NotNull @Min(1) @Max(100) Integer numberOfQuestions) {
}
