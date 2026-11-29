package com.quiz.quiz.service;

import com.quiz.quiz.dto.CreateQuizRequest;
import com.quiz.quiz.dto.ParticipantQuestionResponse;
import com.quiz.quiz.dto.QuizResponse;
import java.util.List;

public interface QuizService {

	QuizResponse createQuiz(CreateQuizRequest request);

	List<QuizResponse> getAllQuizzes();

	QuizResponse getQuizById(Long id);

	List<ParticipantQuestionResponse> getQuestionsForQuiz(Long id);
}
