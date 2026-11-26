package com.quiz.question.exception;

public class QuestionNotFoundException extends RuntimeException {

	public QuestionNotFoundException(Long id) {
		super("Question with id " + id + " was not found");
	}
}
