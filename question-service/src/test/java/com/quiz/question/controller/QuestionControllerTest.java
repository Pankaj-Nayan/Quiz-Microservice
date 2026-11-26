package com.quiz.question.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quiz.question.dto.QuestionRequest;
import com.quiz.question.dto.QuestionResponse;
import com.quiz.question.exception.GlobalExceptionHandler;
import com.quiz.question.exception.QuestionNotFoundException;
import com.quiz.question.service.QuestionService;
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
class QuestionControllerTest {

	@Mock
	private QuestionService questionService;

	private MockMvc mockMvc;
	private LocalValidatorFactoryBean validator;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setUp() {
		validator = new LocalValidatorFactoryBean();
		validator.afterPropertiesSet();
		mockMvc = MockMvcBuilders.standaloneSetup(new QuestionController(questionService))
				.setControllerAdvice(new GlobalExceptionHandler())
				.setValidator(validator)
				.build();
	}

	@AfterEach
	void tearDown() {
		validator.destroy();
	}

	@Test
	void createsQuestion() throws Exception {
		QuestionResponse response = response(12L);
		when(questionService.createQuestion(any(QuestionRequest.class))).thenReturn(response);

		mockMvc.perform(post("/api/questions")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request())))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "/api/questions/12"))
				.andExpect(jsonPath("$.id").value(12))
				.andExpect(jsonPath("$.questionTitle").value("What is 2 + 2?"));

		verify(questionService).createQuestion(any(QuestionRequest.class));
	}

	@Test
	void retrievesAllQuestions() throws Exception {
		when(questionService.getAllQuestions()).thenReturn(List.of(response(12L)));

		mockMvc.perform(get("/api/questions"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(12));
	}

	@Test
	void retrievesQuestionById() throws Exception {
		when(questionService.getQuestionById(12L)).thenReturn(response(12L));

		mockMvc.perform(get("/api/questions/12"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.category").value("Math"));
	}

	@Test
	void retrievesQuestionsByCategory() throws Exception {
		when(questionService.getQuestionsByCategory("Math")).thenReturn(List.of(response(12L)));

		mockMvc.perform(get("/api/questions/category/Math"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].category").value("Math"));
	}

	@Test
	void retrievesQuestionsByDifficulty() throws Exception {
		when(questionService.getQuestionsByDifficulty("Easy")).thenReturn(List.of(response(12L)));

		mockMvc.perform(get("/api/questions/difficulty/Easy"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].difficultyLevel").value("Easy"));
	}

	@Test
	void retrievesRandomQuestionsWithFiltersAndLimit() throws Exception {
		when(questionService.getRandomQuestions("Math", "Easy", 3)).thenReturn(List.of(response(12L)));

		mockMvc.perform(get("/api/questions/random")
						.param("category", "Math")
						.param("difficulty", "Easy")
						.param("limit", "3"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(12));

		verify(questionService).getRandomQuestions("Math", "Easy", 3);
	}

	@Test
	void rejectsRandomQuestionLimitOutsideSupportedRange() throws Exception {
		mockMvc.perform(get("/api/questions/random").param("limit", "0"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Request validation failed"));

		verifyNoInteractions(questionService);
	}

	@Test
	void updatesQuestion() throws Exception {
		when(questionService.updateQuestion(eq(12L), any(QuestionRequest.class))).thenReturn(response(12L));

		mockMvc.perform(put("/api/questions/12")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(12));
	}

	@Test
	void deletesQuestion() throws Exception {
		mockMvc.perform(delete("/api/questions/12"))
				.andExpect(status().isNoContent())
				.andExpect(content().string(""));

		verify(questionService).deleteQuestion(12L);
	}

	@Test
	void rejectsInvalidQuestionRequest() throws Exception {
		String invalidRequest = """
				{"questionTitle":" ","option1":"A","option2":"B","option3":"C","option4":"D",
				"rightAnswer":"A","difficultyLevel":"Easy","category":"Math"}
				""";

		mockMvc.perform(post("/api/questions")
						.contentType(MediaType.APPLICATION_JSON)
						.content(invalidRequest))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.validationErrors.questionTitle").exists());

		verifyNoInteractions(questionService);
	}

	@Test
	void returnsNotFoundForMissingQuestion() throws Exception {
		when(questionService.getQuestionById(999L)).thenThrow(new QuestionNotFoundException(999L));

		mockMvc.perform(get("/api/questions/999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Question with id 999 was not found"));
	}

	private QuestionRequest request() {
		return new QuestionRequest(
				"What is 2 + 2?", "3", "4", "5", "6", "4", "Easy", "Math");
	}

	private QuestionResponse response(Long id) {
		return new QuestionResponse(
				id, "What is 2 + 2?", "3", "4", "5", "6", "4", "Easy", "Math");
	}
}
