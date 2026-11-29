package com.quiz.quiz.service;

import com.quiz.quiz.dto.QuizAttemptRequest;
import com.quiz.quiz.dto.QuizAttemptResponse;
import com.quiz.quiz.entity.QuizAttempt;
import com.quiz.quiz.exception.AttemptAlreadyCompletedException;
import com.quiz.quiz.exception.QuizAttemptNotFoundException;
import com.quiz.quiz.exception.QuizNotFoundException;
import com.quiz.quiz.repository.QuizAttemptRepository;
import com.quiz.quiz.repository.QuizRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class QuizAttemptServiceImpl implements QuizAttemptService {

	private final QuizRepository quizRepository;
	private final QuizAttemptRepository quizAttemptRepository;

	public QuizAttemptServiceImpl(QuizRepository quizRepository, QuizAttemptRepository quizAttemptRepository) {
		this.quizRepository = quizRepository;
		this.quizAttemptRepository = quizAttemptRepository;
	}

	@Override
	public QuizAttemptResponse startAttempt(Long quizId, QuizAttemptRequest request) {
		if (!quizRepository.existsById(quizId)) {
			throw new QuizNotFoundException(quizId);
		}
		QuizAttempt attempt = quizAttemptRepository.save(new QuizAttempt(quizId, request.userId().trim()));
		return toResponse(attempt);
	}

	@Override
	@Transactional(readOnly = true)
	public QuizAttemptResponse getAttempt(Long attemptId) {
		return toResponse(findAttempt(attemptId));
	}

	@Override
	public QuizAttemptResponse completeAttempt(Long attemptId) {
		QuizAttempt attempt = findAttempt(attemptId);
		if (QuizAttempt.COMPLETED.equals(attempt.getStatus())) {
			throw new AttemptAlreadyCompletedException(attemptId);
		}
		attempt.complete();
		return toResponse(quizAttemptRepository.save(attempt));
	}

	private QuizAttempt findAttempt(Long attemptId) {
		return quizAttemptRepository.findById(attemptId)
				.orElseThrow(() -> new QuizAttemptNotFoundException(attemptId));
	}

	private QuizAttemptResponse toResponse(QuizAttempt attempt) {
		return new QuizAttemptResponse(
				attempt.getId(),
				attempt.getQuizId(),
				attempt.getUserId(),
				attempt.getStartedAt(),
				attempt.getCompletedAt(),
				attempt.getStatus());
	}
}
