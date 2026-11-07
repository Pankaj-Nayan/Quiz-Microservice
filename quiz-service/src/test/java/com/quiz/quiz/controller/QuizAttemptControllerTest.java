package com.quiz.quiz.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quiz.quiz.dto.QuizAttemptRequest;
import com.quiz.quiz.dto.QuizAttemptResponse;
import com.quiz.quiz.exception.GlobalExceptionHandler;
import com.quiz.quiz.service.QuizAttemptService;
import java.time.LocalDateTime;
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
class QuizAttemptControllerTest {

	@Mock
	private QuizAttemptService attemptService;

	private MockMvc mockMvc;
	private LocalValidatorFactoryBean validator;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setUp() {
		validator = new LocalValidatorFactoryBean();
		validator.afterPropertiesSet();
		mockMvc = MockMvcBuilders.standaloneSetup(new QuizAttemptController(attemptService))
				.setControllerAdvice(new GlobalExceptionHandler())
				.setValidator(validator)
				.build();
	}

	@AfterEach
	void tearDown() {
		validator.destroy();
	}

	@Test
	void startsQuizAttempt() throws Exception {
		when(attemptService.startAttempt(5L, new QuizAttemptRequest("user-1"))).thenReturn(attemptResponse());

		mockMvc.perform(post("/api/quizzes/5/attempts")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new QuizAttemptRequest("user-1"))))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("IN_PROGRESS"));
	}

	@Test
	void rejectsBlankUserId() throws Exception {
		mockMvc.perform(post("/api/quizzes/5/attempts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":" "}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.validationErrors.userId").exists());

		verifyNoInteractions(attemptService);
	}

	@Test
	void retrievesAttempt() throws Exception {
		when(attemptService.getAttempt(8L)).thenReturn(attemptResponse());

		mockMvc.perform(get("/api/quizzes/attempts/8"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userId").value("user-1"));
	}

	@Test
	void completesAttempt() throws Exception {
		QuizAttemptResponse completed = new QuizAttemptResponse(
				8L, 5L, "user-1", LocalDateTime.now(), LocalDateTime.now(), "COMPLETED");
		when(attemptService.completeAttempt(8L)).thenReturn(completed);

		mockMvc.perform(put("/api/quizzes/attempts/8/complete"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("COMPLETED"));

		verify(attemptService).completeAttempt(8L);
	}

	private QuizAttemptResponse attemptResponse() {
		return new QuizAttemptResponse(8L, 5L, "user-1", LocalDateTime.now(), null, "IN_PROGRESS");
	}
}
