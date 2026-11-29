package com.quiz.quiz.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record QuizAttemptRequest(
		@NotBlank @Size(max = 200) String userId) {
}
