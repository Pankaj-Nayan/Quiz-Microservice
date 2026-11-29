package com.quiz.quiz.exception;

public class AttemptAlreadyCompletedException extends RuntimeException {

	public AttemptAlreadyCompletedException(Long id) {
		super("Quiz attempt " + id + " has already been completed");
	}
}
