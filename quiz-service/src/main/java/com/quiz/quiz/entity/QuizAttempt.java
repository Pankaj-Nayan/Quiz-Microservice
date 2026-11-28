package com.quiz.quiz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "quiz_attempts")
public class QuizAttempt {

	public static final String IN_PROGRESS = "IN_PROGRESS";
	public static final String COMPLETED = "COMPLETED";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull
	@Column(name = "quiz_id", nullable = false)
	private Long quizId;

	@NotBlank
	@Size(max = 200)
	@Column(name = "user_id", nullable = false, length = 200)
	private String userId;

	@NotNull
	@Column(name = "started_at", nullable = false, updatable = false)
	private LocalDateTime startedAt;

	@Column(name = "completed_at")
	private LocalDateTime completedAt;

	@NotBlank
	@Column(nullable = false, length = 30)
	private String status;

	protected QuizAttempt() {
	}

	public QuizAttempt(Long quizId, String userId) {
		this.quizId = quizId;
		this.userId = userId;
		this.startedAt = LocalDateTime.now();
		this.status = IN_PROGRESS;
	}

	public void complete() {
		this.status = COMPLETED;
		this.completedAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public Long getQuizId() {
		return quizId;
	}

	public String getUserId() {
		return userId;
	}

	public LocalDateTime getStartedAt() {
		return startedAt;
	}

	public LocalDateTime getCompletedAt() {
		return completedAt;
	}

	public String getStatus() {
		return status;
	}
}
