package com.quiz.quiz.exception;

public class InsufficientQuestionsException extends RuntimeException {

	public InsufficientQuestionsException(int requested, int available) {
		super("Requested " + requested + " questions, but only " + available + " are available");
	}
}
