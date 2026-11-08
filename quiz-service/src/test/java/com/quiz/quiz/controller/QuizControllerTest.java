package com.quiz.quiz.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quiz.quiz.dto.CreateQuizRequest;
import com.quiz.quiz.dto.ParticipantQuestionResponse;
import com.quiz.quiz.dto.QuizResponse;
import com.quiz.quiz.exception.GlobalExceptionHandler;
import com.quiz.quiz.service.QuizService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@ExtendWith(MockitoExtension.class)
class QuizControllerTest {

	@Mock
	private QuizService quizService;

	private MockMvc mockMvc;
	private LocalValidatorFactoryBean validator;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setUp() {
		validator = new LocalValidatorFactoryBean();
		validator.afterPropertiesSet();
		mockMvc = MockMvcBuilders.standaloneSetup(new QuizController(quizService))
				.setControllerAdvice(new GlobalExceptionHandler())
				.setValidator(validator)
				.build();
	}

	@AfterEach
	void tearDown() {
		validator.destroy();
	}

	@Test
	void createsQuiz() throws Exception {
		when(quizService.createQuiz(new CreateQuizRequest("Basics", "Science", "Easy", 2)))
				.thenReturn(quizResponse());

		mockMvc.perform(post("/api/quizzes")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new CreateQuizRequest(
								"Basics", "Science", "Easy", 2))))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "/api/quizzes/5"))
				.andExpect(jsonPath("$.questionIds[0]").value(10));
	}

	@Test
	void rejectsInvalidQuizRequest() throws Exception {
		mockMvc.perform(post("/api/quizzes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":" ","category":"Science","difficultyLevel":"Easy","numberOfQuestions":0}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.validationErrors.title").exists())
				.andExpect(jsonPath("$.validationErrors.numberOfQuestions").exists());

		verifyNoInteractions(quizService);
	}

	@Test
	void retrievesQuizList() throws Exception {
		when(quizService.getAllQuizzes()).thenReturn(List.of(quizResponse()));

		mockMvc.perform(get("/api/quizzes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(5));
	}

	@Test
	void retrievesQuizById() throws Exception {
		when(quizService.getQuizById(5L)).thenReturn(quizResponse());

		mockMvc.perform(get("/api/quizzes/5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Basics"));
	}

	@Test
	void returnsParticipantQuestionWithoutCorrectAnswer() throws Exception {
		when(quizService.getQuestionsForQuiz(5L)).thenReturn(List.of(
				new ParticipantQuestionResponse(10L, "Question", "A", "B", "C", "D", "Easy", "Science")));

		mockMvc.perform(get("/api/quizzes/5/questions"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(10))
				.andExpect(jsonPath("$[0].option1").value("A"))
				.andExpect(jsonPath("$[0].rightAnswer").doesNotExist());

		verify(quizService).getQuestionsForQuiz(5L);
	}

	private QuizResponse quizResponse() {
		return new QuizResponse(5L, "Basics", "Science", "Easy", 2, LocalDateTime.now(), List.of(10L, 11L));
	}
}
