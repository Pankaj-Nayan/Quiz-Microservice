package com.quiz.quiz.exception;

public class QuizAttemptNotFoundException extends RuntimeException {

	public QuizAttemptNotFoundException(Long id) {
		super("Quiz attempt with id " + id + " was not found");
	}
}
