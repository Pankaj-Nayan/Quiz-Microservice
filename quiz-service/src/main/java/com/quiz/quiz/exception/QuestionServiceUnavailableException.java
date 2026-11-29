package com.quiz.quiz.exception;

public class QuestionServiceUnavailableException extends RuntimeException {

	public QuestionServiceUnavailableException() {
		super("Question Service is unavailable");
	}
}
