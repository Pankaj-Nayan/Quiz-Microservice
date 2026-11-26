package com.quiz.question.service;

import com.quiz.question.dto.QuestionRequest;
import com.quiz.question.dto.QuestionResponse;
import java.util.List;

public interface QuestionService {

	QuestionResponse createQuestion(QuestionRequest request);

	List<QuestionResponse> getAllQuestions();

	QuestionResponse getQuestionById(Long id);

	List<QuestionResponse> getQuestionsByCategory(String category);

	List<QuestionResponse> getQuestionsByDifficulty(String difficultyLevel);

	List<QuestionResponse> getRandomQuestions(String category, String difficulty, int limit);

	QuestionResponse updateQuestion(Long id, QuestionRequest request);

	void deleteQuestion(Long id);
}
