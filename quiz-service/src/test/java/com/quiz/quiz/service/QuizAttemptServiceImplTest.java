package com.quiz.quiz.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quiz.quiz.dto.QuizAttemptRequest;
import com.quiz.quiz.dto.QuizAttemptResponse;
import com.quiz.quiz.entity.QuizAttempt;
import com.quiz.quiz.exception.AttemptAlreadyCompletedException;
import com.quiz.quiz.exception.QuizAttemptNotFoundException;
import com.quiz.quiz.exception.QuizNotFoundException;
import com.quiz.quiz.repository.QuizAttemptRepository;
import com.quiz.quiz.repository.QuizRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class QuizAttemptServiceImplTest {

	@Mock
	private QuizRepository quizRepository;

	@Mock
	private QuizAttemptRepository quizAttemptRepository;

	private QuizAttemptServiceImpl attemptService;

	@BeforeEach
	void setUp() {
		attemptService = new QuizAttemptServiceImpl(quizRepository, quizAttemptRepository);
	}

	@Test
	void startsAttemptForExistingQuiz() {
		when(quizRepository.existsById(4L)).thenReturn(true);
		when(quizAttemptRepository.save(any(QuizAttempt.class))).thenAnswer(invocation -> invocation.getArgument(0));

		QuizAttemptResponse response = attemptService.startAttempt(4L, new QuizAttemptRequest("user-1"));

		assertEquals(4L, response.quizId());
		assertEquals("user-1", response.userId());
		assertEquals(QuizAttempt.IN_PROGRESS, response.status());
		assertNotNull(response.startedAt());
	}

	@Test
	void rejectsAttemptForMissingQuiz() {
		when(quizRepository.existsById(404L)).thenReturn(false);

		assertThrows(
				QuizNotFoundException.class,
				() -> attemptService.startAttempt(404L, new QuizAttemptRequest("user-1")));
	}

	@Test
	void returnsAttemptStatus() {
		when(quizAttemptRepository.findById(3L)).thenReturn(Optional.of(new QuizAttempt(4L, "user-1")));

		assertEquals(QuizAttempt.IN_PROGRESS, attemptService.getAttempt(3L).status());
	}

	@Test
	void reportsMissingAttempt() {
		when(quizAttemptRepository.findById(404L)).thenReturn(Optional.empty());

		assertThrows(QuizAttemptNotFoundException.class, () -> attemptService.getAttempt(404L));
	}

	@Test
	void completesAttemptAndRecordsCompletionTime() {
		QuizAttempt attempt = new QuizAttempt(4L, "user-1");
		when(quizAttemptRepository.findById(3L)).thenReturn(Optional.of(attempt));
		when(quizAttemptRepository.save(attempt)).thenReturn(attempt);

		QuizAttemptResponse response = attemptService.completeAttempt(3L);

		assertEquals(QuizAttempt.COMPLETED, response.status());
		assertNotNull(response.completedAt());
		verify(quizAttemptRepository).save(attempt);
	}

	@Test
	void rejectsCompletingAttemptMoreThanOnce() {
		QuizAttempt attempt = new QuizAttempt(4L, "user-1");
		attempt.complete();
		when(quizAttemptRepository.findById(3L)).thenReturn(Optional.of(attempt));

		assertThrows(AttemptAlreadyCompletedException.class, () -> attemptService.completeAttempt(3L));
	}
}
