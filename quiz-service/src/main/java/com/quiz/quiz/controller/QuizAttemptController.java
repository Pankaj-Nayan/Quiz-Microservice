package com.quiz.quiz.controller;

import com.quiz.quiz.dto.QuizAttemptRequest;
import com.quiz.quiz.dto.QuizAttemptResponse;
import com.quiz.quiz.service.QuizAttemptService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quizzes")
public class QuizAttemptController {

	private final QuizAttemptService quizAttemptService;

	public QuizAttemptController(QuizAttemptService quizAttemptService) {
		this.quizAttemptService = quizAttemptService;
	}

	@PostMapping("/{id}/attempts")
	public ResponseEntity<QuizAttemptResponse> startAttempt(
			@PathVariable Long id,
			@Valid @RequestBody QuizAttemptRequest request) {
		QuizAttemptResponse response = quizAttemptService.startAttempt(id, request);
		return ResponseEntity.created(URI.create("/api/quizzes/attempts/" + response.id())).body(response);
	}

	@GetMapping("/attempts/{attemptId}")
	public QuizAttemptResponse getAttempt(@PathVariable Long attemptId) {
		return quizAttemptService.getAttempt(attemptId);
	}

	@PutMapping("/attempts/{attemptId}/complete")
	public QuizAttemptResponse completeAttempt(@PathVariable Long attemptId) {
		return quizAttemptService.completeAttempt(attemptId);
	}
}
