package com.quiz.quiz.client;

import com.quiz.quiz.dto.QuestionServiceQuestionResponse;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "question-service")
public interface QuestionServiceClient {

	@GetMapping("/api/questions/random")
	List<QuestionServiceQuestionResponse> getRandomQuestions(
			@RequestParam(required = false) String category,
			@RequestParam(name = "difficulty", required = false) String difficulty,
			@RequestParam int limit);

	@GetMapping("/api/questions/{id}")
	QuestionServiceQuestionResponse getQuestionById(@PathVariable Long id);
}
