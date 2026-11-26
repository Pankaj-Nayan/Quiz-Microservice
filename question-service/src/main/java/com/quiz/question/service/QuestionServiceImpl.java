package com.quiz.question.service;

import com.quiz.question.dto.QuestionRequest;
import com.quiz.question.dto.QuestionResponse;
import com.quiz.question.entity.Question;
import com.quiz.question.exception.QuestionNotFoundException;
import com.quiz.question.repository.QuestionRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class QuestionServiceImpl implements QuestionService {

	private final QuestionRepository questionRepository;

	public QuestionServiceImpl(QuestionRepository questionRepository) {
		this.questionRepository = questionRepository;
	}

	@Override
	public QuestionResponse createQuestion(QuestionRequest request) {
		Question question = new Question();
		applyRequest(question, request);
		return toResponse(questionRepository.save(question));
	}

	@Override
	@Transactional(readOnly = true)
	public List<QuestionResponse> getAllQuestions() {
		return questionRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public QuestionResponse getQuestionById(Long id) {
		return toResponse(findQuestion(id));
	}

	@Override
	@Transactional(readOnly = true)
	public List<QuestionResponse> getQuestionsByCategory(String category) {
		return questionRepository.findByCategoryIgnoreCase(category.trim())
				.stream().map(this::toResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<QuestionResponse> getQuestionsByDifficulty(String difficultyLevel) {
		return questionRepository.findByDifficultyLevelIgnoreCase(difficultyLevel.trim())
				.stream().map(this::toResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<QuestionResponse> getRandomQuestions(String category, String difficulty, int limit) {
		return questionRepository.findRandomQuestions(
						normalizeFilter(category),
						normalizeFilter(difficulty),
						PageRequest.of(0, limit))
				.stream().map(this::toResponse).toList();
	}

	@Override
	public QuestionResponse updateQuestion(Long id, QuestionRequest request) {
		Question question = findQuestion(id);
		applyRequest(question, request);
		return toResponse(questionRepository.save(question));
	}

	@Override
	public void deleteQuestion(Long id) {
		questionRepository.delete(findQuestion(id));
	}

	private Question findQuestion(Long id) {
		return questionRepository.findById(id).orElseThrow(() -> new QuestionNotFoundException(id));
	}

	private void applyRequest(Question question, QuestionRequest request) {
		question.setQuestionTitle(request.questionTitle().trim());
		question.setOption1(request.option1().trim());
		question.setOption2(request.option2().trim());
		question.setOption3(request.option3().trim());
		question.setOption4(request.option4().trim());
		question.setRightAnswer(request.rightAnswer().trim());
		question.setDifficultyLevel(request.difficultyLevel().trim());
		question.setCategory(request.category().trim());
	}

	private QuestionResponse toResponse(Question question) {
		return new QuestionResponse(
				question.getId(),
				question.getQuestionTitle(),
				question.getOption1(),
				question.getOption2(),
				question.getOption3(),
				question.getOption4(),
				question.getRightAnswer(),
				question.getDifficultyLevel(),
				question.getCategory());
	}

	private String normalizeFilter(String filter) {
		return filter == null || filter.isBlank() ? null : filter.trim();
	}
}
