package com.quiz.question.dto;

public record QuestionResponse(
		Long id,
		String questionTitle,
		String option1,
		String option2,
		String option3,
		String option4,
		String rightAnswer,
		String difficultyLevel,
		String category) {
}
