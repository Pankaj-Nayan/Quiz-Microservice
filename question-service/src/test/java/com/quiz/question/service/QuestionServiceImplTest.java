package com.quiz.question.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quiz.question.dto.QuestionRequest;
import com.quiz.question.dto.QuestionResponse;
import com.quiz.question.entity.Question;
import com.quiz.question.exception.QuestionNotFoundException;
import com.quiz.question.repository.QuestionRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class QuestionServiceImplTest {

	@Mock
	private QuestionRepository questionRepository;

	private QuestionServiceImpl questionService;

	@BeforeEach
	void setUp() {
		questionService = new QuestionServiceImpl(questionRepository);
	}

	@Test
	void createsQuestionAndMapsSavedEntity() {
		when(questionRepository.save(any(Question.class))).thenAnswer(invocation -> {
			Question question = invocation.getArgument(0);
			question.setId(1L);
			return question;
		});

		QuestionResponse response = questionService.createQuestion(request());

		assertEquals(1L, response.id());
		assertEquals("What is 2 + 2?", response.questionTitle());
		assertEquals("Math", response.category());
	}

	@Test
	void retrievesAllQuestions() {
		when(questionRepository.findAll()).thenReturn(List.of(question(1L)));

		List<QuestionResponse> responses = questionService.getAllQuestions();

		assertEquals(1, responses.size());
		assertEquals(1L, responses.getFirst().id());
	}

	@Test
	void retrievesQuestionById() {
		when(questionRepository.findById(1L)).thenReturn(Optional.of(question(1L)));

		assertEquals("Math", questionService.getQuestionById(1L).category());
	}

	@Test
	void retrievesQuestionsByCategoryIgnoringCase() {
		when(questionRepository.findByCategoryIgnoreCase("Math")).thenReturn(List.of(question(1L)));

		assertEquals(1, questionService.getQuestionsByCategory(" Math ").size());
		verify(questionRepository).findByCategoryIgnoreCase("Math");
	}

	@Test
	void retrievesQuestionsByDifficultyIgnoringCase() {
		when(questionRepository.findByDifficultyLevelIgnoreCase("Easy")).thenReturn(List.of(question(1L)));

		assertEquals(1, questionService.getQuestionsByDifficulty(" Easy ").size());
		verify(questionRepository).findByDifficultyLevelIgnoreCase("Easy");
	}

	@Test
	void retrievesRandomQuestionsWithOptionalFiltersAndLimit() {
		when(questionRepository.findRandomQuestions("Math", null, PageRequest.of(0, 3)))
				.thenReturn(List.of(question(1L)));

		assertEquals(1, questionService.getRandomQuestions(" Math ", " ", 3).size());
		verify(questionRepository).findRandomQuestions("Math", null, PageRequest.of(0, 3));
	}

	@Test
	void updatesExistingQuestion() {
		when(questionRepository.findById(1L)).thenReturn(Optional.of(question(1L)));
		when(questionRepository.save(any(Question.class))).thenAnswer(invocation -> invocation.getArgument(0));

		QuestionResponse response = questionService.updateQuestion(1L, request());

		assertEquals(1L, response.id());
		assertEquals("What is 2 + 2?", response.questionTitle());
	}

	@Test
	void deletesExistingQuestion() {
		Question question = question(1L);
		when(questionRepository.findById(1L)).thenReturn(Optional.of(question));

		questionService.deleteQuestion(1L);

		verify(questionRepository).delete(question);
	}

	@Test
	void throwsNotFoundWhenQuestionDoesNotExist() {
		when(questionRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(QuestionNotFoundException.class, () -> questionService.getQuestionById(999L));
	}

	private QuestionRequest request() {
		return new QuestionRequest(
				"What is 2 + 2?", "3", "4", "5", "6", "4", "Easy", "Math");
	}

	private Question question(Long id) {
		Question question = new Question();
		question.setId(id);
		question.setQuestionTitle("What is 2 + 2?");
		question.setOption1("3");
		question.setOption2("4");
		question.setOption3("5");
		question.setOption4("6");
		question.setRightAnswer("4");
		question.setDifficultyLevel("Easy");
		question.setCategory("Math");
		return question;
	}
}
