package com.quiz.quiz.dto;

import java.time.LocalDateTime;

public record QuizAttemptResponse(
		Long id,
		Long quizId,
		String userId,
		LocalDateTime startedAt,
		LocalDateTime completedAt,
		String status) {
}
