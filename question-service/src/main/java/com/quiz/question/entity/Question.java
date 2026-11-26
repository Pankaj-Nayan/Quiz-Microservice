package com.quiz.question.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "questions")
public class Question {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Size(max = 1000)
	@Column(name = "question_title", nullable = false, length = 1000)
	private String questionTitle;

	@NotBlank
	@Size(max = 500)
	@Column(name = "option1", nullable = false, length = 500)
	private String option1;

	@NotBlank
	@Size(max = 500)
	@Column(name = "option2", nullable = false, length = 500)
	private String option2;

	@NotBlank
	@Size(max = 500)
	@Column(name = "option3", nullable = false, length = 500)
	private String option3;

	@NotBlank
	@Size(max = 500)
	@Column(name = "option4", nullable = false, length = 500)
	private String option4;

	@NotBlank
	@Size(max = 500)
	@Column(name = "right_answer", nullable = false, length = 500)
	private String rightAnswer;

	@NotBlank
	@Size(max = 50)
	@Column(name = "difficulty_level", nullable = false, length = 50)
	private String difficultyLevel;

	@NotBlank
	@Size(max = 100)
	@Column(name = "category", nullable = false, length = 100)
	private String category;

	public Question() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getQuestionTitle() {
		return questionTitle;
	}

	public void setQuestionTitle(String questionTitle) {
		this.questionTitle = questionTitle;
	}

	public String getOption1() {
		return option1;
	}

	public void setOption1(String option1) {
		this.option1 = option1;
	}

	public String getOption2() {
		return option2;
	}

	public void setOption2(String option2) {
		this.option2 = option2;
	}

	public String getOption3() {
		return option3;
	}

	public void setOption3(String option3) {
		this.option3 = option3;
	}

	public String getOption4() {
		return option4;
	}

	public void setOption4(String option4) {
		this.option4 = option4;
	}

	public String getRightAnswer() {
		return rightAnswer;
	}

	public void setRightAnswer(String rightAnswer) {
		this.rightAnswer = rightAnswer;
	}

	public String getDifficultyLevel() {
		return difficultyLevel;
	}

	public void setDifficultyLevel(String difficultyLevel) {
		this.difficultyLevel = difficultyLevel;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}
}
