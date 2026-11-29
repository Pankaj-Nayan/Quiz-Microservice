package com.quiz.quiz.service;

import com.quiz.quiz.client.QuestionServiceClient;
import com.quiz.quiz.dto.CreateQuizRequest;
import com.quiz.quiz.dto.ParticipantQuestionResponse;
import com.quiz.quiz.dto.QuestionServiceQuestionResponse;
import com.quiz.quiz.dto.QuizResponse;
import com.quiz.quiz.entity.Quiz;
import com.quiz.quiz.entity.QuizQuestion;
import com.quiz.quiz.exception.InsufficientQuestionsException;
import com.quiz.quiz.exception.InvalidQuestionServiceResponseException;
import com.quiz.quiz.exception.QuestionServiceUnavailableException;
import com.quiz.quiz.exception.QuizNotFoundException;
import com.quiz.quiz.repository.QuizRepository;
import feign.FeignException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class QuizServiceImpl implements QuizService {

	private final QuizRepository quizRepository;
	private final QuestionServiceClient questionServiceClient;

	public QuizServiceImpl(QuizRepository quizRepository, QuestionServiceClient questionServiceClient) {
		this.quizRepository = quizRepository;
		this.questionServiceClient = questionServiceClient;
	}

	@Override
	public QuizResponse createQuiz(CreateQuizRequest request) {
		List<QuestionServiceQuestionResponse> questions;
		try {
			questions = questionServiceClient.getRandomQuestions(
					request.category().trim(),
					request.difficultyLevel().trim(),
					request.numberOfQuestions());
		} catch (FeignException exception) {
			throw questionServiceException(exception);
		}

		validateQuestionResponse(questions, request.numberOfQuestions());

		Quiz quiz = new Quiz(
				request.title().trim(),
				request.category().trim(),
				request.difficultyLevel().trim(),
				request.numberOfQuestions());
		for (QuestionServiceQuestionResponse question : questions) {
			quiz.addQuestionId(question.id());
		}
		return toResponse(quizRepository.save(quiz));
	}

	@Override
	@Transactional(readOnly = true)
	public List<QuizResponse> getAllQuizzes() {
		return quizRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public QuizResponse getQuizById(Long id) {
		return toResponse(findQuiz(id));
	}

	@Override
	@Transactional(readOnly = true)
	public List<ParticipantQuestionResponse> getQuestionsForQuiz(Long id) {
		Quiz quiz = findQuiz(id);
		return quiz.getQuizQuestions().stream()
				.map(QuizQuestion::getQuestionId)
				.map(this::fetchParticipantQuestion)
				.toList();
	}

	private ParticipantQuestionResponse fetchParticipantQuestion(Long questionId) {
		try {
			QuestionServiceQuestionResponse question = questionServiceClient.getQuestionById(questionId);
			if (question == null || question.id() == null || !questionId.equals(question.id())) {
				throw new InvalidQuestionServiceResponseException(
						"Question Service returned an invalid question for id " + questionId);
			}
			return new ParticipantQuestionResponse(
					question.id(),
					question.questionTitle(),
					question.option1(),
					question.option2(),
					question.option3(),
					question.option4(),
					question.difficultyLevel(),
					question.category());
		} catch (FeignException exception) {
			throw questionServiceException(exception);
		}
	}

	private RuntimeException questionServiceException(FeignException exception) {
		if (exception.status() >= 400 && exception.status() < 500) {
			return new InvalidQuestionServiceResponseException(
					"Question Service rejected the request with status " + exception.status());
		}
		return new QuestionServiceUnavailableException();
	}

	private void validateQuestionResponse(List<QuestionServiceQuestionResponse> questions, int requested) {
		if (questions == null) {
			throw new InvalidQuestionServiceResponseException("Question Service returned an empty response");
		}
		if (questions.size() < requested) {
			throw new InsufficientQuestionsException(requested, questions.size());
		}
		Set<Long> ids = new HashSet<>();
		for (QuestionServiceQuestionResponse question : questions) {
			if (question == null || question.id() == null || !ids.add(question.id())) {
				throw new InvalidQuestionServiceResponseException(
						"Question Service returned a missing or duplicate question id");
			}
		}
		if (questions.size() > requested) {
			throw new InvalidQuestionServiceResponseException(
					"Question Service returned more questions than requested");
		}
	}

	private Quiz findQuiz(Long id) {
		return quizRepository.findById(id).orElseThrow(() -> new QuizNotFoundException(id));
	}

	private QuizResponse toResponse(Quiz quiz) {
		return new QuizResponse(
				quiz.getId(),
				quiz.getTitle(),
				quiz.getCategory(),
				quiz.getDifficultyLevel(),
				quiz.getNumberOfQuestions(),
				quiz.getCreatedAt(),
				quiz.getQuizQuestions().stream().map(QuizQuestion::getQuestionId).toList());
	}
}
