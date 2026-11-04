package com.quiz.quiz.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quiz.quiz.client.QuestionServiceClient;
import com.quiz.quiz.dto.CreateQuizRequest;
import com.quiz.quiz.dto.QuestionServiceQuestionResponse;
import com.quiz.quiz.dto.QuizResponse;
import com.quiz.quiz.entity.Quiz;
import com.quiz.quiz.exception.InsufficientQuestionsException;
import com.quiz.quiz.exception.InvalidQuestionServiceResponseException;
import com.quiz.quiz.exception.QuestionServiceUnavailableException;
import com.quiz.quiz.exception.QuizNotFoundException;
import com.quiz.quiz.repository.QuizRepository;
import feign.FeignException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class QuizServiceImplTest {

	@Mock
	private QuizRepository quizRepository;

	@Mock
	private QuestionServiceClient questionServiceClient;

	private QuizServiceImpl quizService;

	@BeforeEach
	void setUp() {
		quizService = new QuizServiceImpl(quizRepository, questionServiceClient);
	}

	@Test
	void createsQuizAndPersistsQuestionIds() {
		when(questionServiceClient.getRandomQuestions("Science", "Easy", 2))
				.thenReturn(List.of(question(10L), question(11L)));
		when(quizRepository.save(any(Quiz.class))).thenAnswer(invocation -> invocation.getArgument(0));

		QuizResponse response = quizService.createQuiz(request(2));

		assertEquals("Basics", response.title());
		assertEquals(List.of(10L, 11L), response.questionIds());
		verify(questionServiceClient).getRandomQuestions("Science", "Easy", 2);
		verify(quizRepository).save(any(Quiz.class));
	}

	@Test
	void rejectsQuizWhenTooFewQuestionsAreAvailable() {
		when(questionServiceClient.getRandomQuestions("Science", "Easy", 3))
				.thenReturn(List.of(question(10L), question(11L)));

		assertThrows(InsufficientQuestionsException.class, () -> quizService.createQuiz(request(3)));
	}

	@Test
	void rejectsInvalidQuestionServiceResponse() {
		when(questionServiceClient.getRandomQuestions("Science", "Easy", 2))
				.thenReturn(List.of(question(10L), question(10L)));

		assertThrows(InvalidQuestionServiceResponseException.class, () -> quizService.createQuiz(request(2)));
	}

	@Test
	void mapsQuestionServiceConnectionFailure() {
		FeignException exception = org.mockito.Mockito.mock(FeignException.class);
		when(exception.status()).thenReturn(-1);
		when(questionServiceClient.getRandomQuestions("Science", "Easy", 2)).thenThrow(exception);

		assertThrows(QuestionServiceUnavailableException.class, () -> quizService.createQuiz(request(2)));
	}

	@Test
	void retrievesQuizAndQuestionAssociations() {
		Quiz quiz = new Quiz("Basics", "Science", "Easy", 1);
		when(quizRepository.findById(7L)).thenReturn(Optional.of(quiz));

		QuizResponse response = quizService.getQuizById(7L);

		assertEquals("Basics", response.title());
		assertEquals(List.of(), response.questionIds());
	}

	@Test
	void reportsMissingQuiz() {
		when(quizRepository.findById(99L)).thenReturn(Optional.empty());

		assertThrows(QuizNotFoundException.class, () -> quizService.getQuizById(99L));
	}

	@Test
	void mapsFetchedQuestionToParticipantSafeResponse() {
		Quiz quiz = new Quiz("Basics", "Science", "Easy", 1);
		quiz.addQuestionId(10L);
		when(quizRepository.findById(7L)).thenReturn(Optional.of(quiz));
		when(questionServiceClient.getQuestionById(10L)).thenReturn(question(10L));

		var response = quizService.getQuestionsForQuiz(7L);

		assertEquals(1, response.size());
		assertEquals(10L, response.getFirst().id());
		assertEquals("Question 10", response.getFirst().questionTitle());
	}

	@Test
	void rejectsQuestionServiceResponseForUnexpectedId() {
		Quiz quiz = new Quiz("Basics", "Science", "Easy", 1);
		quiz.addQuestionId(10L);
		when(quizRepository.findById(7L)).thenReturn(Optional.of(quiz));
		when(questionServiceClient.getQuestionById(10L)).thenReturn(question(12L));

		assertThrows(InvalidQuestionServiceResponseException.class, () -> quizService.getQuestionsForQuiz(7L));
	}

	private CreateQuizRequest request(int count) {
		return new CreateQuizRequest("Basics", "Science", "Easy", count);
	}

	private QuestionServiceQuestionResponse question(Long id) {
		return new QuestionServiceQuestionResponse(
				id, "Question " + id, "A", "B", "C", "D", "A", "Easy", "Science");
	}
}
