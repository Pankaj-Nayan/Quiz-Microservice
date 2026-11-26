package com.quiz.question.repository;

import com.quiz.question.entity.Question;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuestionRepository extends JpaRepository<Question, Long> {

	List<Question> findByCategoryIgnoreCase(String category);

	List<Question> findByDifficultyLevelIgnoreCase(String difficultyLevel);

	@Query(value = """
			SELECT * FROM questions
			WHERE (:category IS NULL OR LOWER(category) = LOWER(:category))
			  AND (:difficulty IS NULL OR LOWER(difficulty_level) = LOWER(:difficulty))
			ORDER BY RAND()
			""", nativeQuery = true)
	List<Question> findRandomQuestions(
			@Param("category") String category,
			@Param("difficulty") String difficulty,
			Pageable pageable);
}
