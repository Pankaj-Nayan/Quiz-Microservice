package com.quiz.question.controller;

import com.quiz.question.dto.QuestionRequest;
import com.quiz.question.dto.QuestionResponse;
import com.quiz.question.service.QuestionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

	private final QuestionService questionService;

	public QuestionController(QuestionService questionService) {
		this.questionService = questionService;
	}

	@PostMapping
	public ResponseEntity<QuestionResponse> createQuestion(@Valid @RequestBody QuestionRequest request) {
		QuestionResponse response = questionService.createQuestion(request);
		return ResponseEntity.created(URI.create("/api/questions/" + response.id())).body(response);
	}

	@GetMapping
	public List<QuestionResponse> getAllQuestions() {
		return questionService.getAllQuestions();
	}

	@GetMapping("/{id}")
	public QuestionResponse getQuestionById(@PathVariable Long id) {
		return questionService.getQuestionById(id);
	}

	@GetMapping("/category/{category}")
	public List<QuestionResponse> getQuestionsByCategory(@PathVariable String category) {
		return questionService.getQuestionsByCategory(category);
	}

	@GetMapping("/difficulty/{difficultyLevel}")
	public List<QuestionResponse> getQuestionsByDifficulty(@PathVariable String difficultyLevel) {
		return questionService.getQuestionsByDifficulty(difficultyLevel);
	}

	@GetMapping("/random")
	public List<QuestionResponse> getRandomQuestions(
			@RequestParam(required = false) String category,
			@RequestParam(required = false) String difficulty,
			@RequestParam @Min(1) @Max(100) int limit) {
		return questionService.getRandomQuestions(category, difficulty, limit);
	}

	@PutMapping("/{id}")
	public QuestionResponse updateQuestion(
			@PathVariable Long id,
			@Valid @RequestBody QuestionRequest request) {
		return questionService.updateQuestion(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
		questionService.deleteQuestion(id);
		return ResponseEntity.noContent().build();
	}
}
