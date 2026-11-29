package com.quiz.quiz.service;

import com.quiz.quiz.dto.QuizAttemptRequest;
import com.quiz.quiz.dto.QuizAttemptResponse;

public interface QuizAttemptService {

	QuizAttemptResponse startAttempt(Long quizId, QuizAttemptRequest request);

	QuizAttemptResponse getAttempt(Long attemptId);

	QuizAttemptResponse completeAttempt(Long attemptId);
}
