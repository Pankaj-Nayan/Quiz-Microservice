package com.quiz.quiz.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "quizzes")
public class Quiz {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Size(max = 200)
	@Column(nullable = false, length = 200)
	private String title;

	@NotBlank
	@Size(max = 100)
	@Column(nullable = false, length = 100)
	private String category;

	@NotBlank
	@Size(max = 50)
	@Column(name = "difficulty_level", nullable = false, length = 50)
	private String difficultyLevel;

	@NotNull
	@Min(1)
	@Column(name = "number_of_questions", nullable = false)
	private Integer numberOfQuestions;

	@NotNull
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	private List<QuizQuestion> quizQuestions = new ArrayList<>();

	protected Quiz() {
	}

	public Quiz(String title, String category, String difficultyLevel, Integer numberOfQuestions) {
		this.title = title;
		this.category = category;
		this.difficultyLevel = difficultyLevel;
		this.numberOfQuestions = numberOfQuestions;
		this.createdAt = LocalDateTime.now();
	}

	public void addQuestionId(Long questionId) {
		quizQuestions.add(new QuizQuestion(this, questionId));
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getCategory() {
		return category;
	}

	public String getDifficultyLevel() {
		return difficultyLevel;
	}

	public Integer getNumberOfQuestions() {
		return numberOfQuestions;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public List<QuizQuestion> getQuizQuestions() {
		return quizQuestions;
	}
}
