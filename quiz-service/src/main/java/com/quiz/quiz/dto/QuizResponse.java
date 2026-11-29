package com.quiz.quiz.dto;

import java.time.LocalDateTime;
import java.util.List;

public record QuizResponse(
		Long id,
		String title,
		String category,
		String difficultyLevel,
		Integer numberOfQuestions,
		LocalDateTime createdAt,
		List<Long> questionIds) {
}
