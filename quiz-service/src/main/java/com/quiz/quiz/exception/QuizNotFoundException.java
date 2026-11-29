package com.quiz.quiz.exception;

public class QuizNotFoundException extends RuntimeException {

	public QuizNotFoundException(Long id) {
		super("Quiz with id " + id + " was not found");
	}
}
