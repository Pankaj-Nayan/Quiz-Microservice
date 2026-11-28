package com.quiz.quiz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "quiz_questions")
public class QuizQuestion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "quiz_id", nullable = false)
	private Quiz quiz;

	@NotNull
	@Column(name = "question_id", nullable = false)
	private Long questionId;

	protected QuizQuestion() {
	}

	public QuizQuestion(Quiz quiz, Long questionId) {
		this.quiz = quiz;
		this.questionId = questionId;
	}

	public Long getId() {
		return id;
	}

	public Quiz getQuiz() {
		return quiz;
	}

	public Long getQuestionId() {
		return questionId;
	}
}
