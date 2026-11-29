package com.quiz.quiz.controller;

import com.quiz.quiz.dto.CreateQuizRequest;
import com.quiz.quiz.dto.ParticipantQuestionResponse;
import com.quiz.quiz.dto.QuizResponse;
import com.quiz.quiz.service.QuizService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

	private final QuizService quizService;

	public QuizController(QuizService quizService) {
		this.quizService = quizService;
	}

	@PostMapping
	public ResponseEntity<QuizResponse> createQuiz(@Valid @RequestBody CreateQuizRequest request) {
		QuizResponse response = quizService.createQuiz(request);
		return ResponseEntity.created(URI.create("/api/quizzes/" + response.id())).body(response);
	}

	@GetMapping
	public List<QuizResponse> getAllQuizzes() {
		return quizService.getAllQuizzes();
	}

	@GetMapping("/{id}")
	public QuizResponse getQuizById(@PathVariable Long id) {
		return quizService.getQuizById(id);
	}

	@GetMapping("/{id}/questions")
	public List<ParticipantQuestionResponse> getQuestionsForQuiz(@PathVariable Long id) {
		return quizService.getQuestionsForQuiz(id);
	}
}
