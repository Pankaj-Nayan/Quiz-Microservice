package com.quiz.quiz.exception;

import com.quiz.quiz.dto.ApiError;
import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler({QuizNotFoundException.class, QuizAttemptNotFoundException.class})
	public ResponseEntity<ApiError> handleNotFound(RuntimeException exception, HttpServletRequest request) {
		return error(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(InsufficientQuestionsException.class)
	public ResponseEntity<ApiError> handleInsufficientQuestions(
			InsufficientQuestionsException exception,
			HttpServletRequest request) {
		return error(HttpStatus.UNPROCESSABLE_ENTITY, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(AttemptAlreadyCompletedException.class)
	public ResponseEntity<ApiError> handleCompletedAttempt(
			AttemptAlreadyCompletedException exception,
			HttpServletRequest request) {
		return error(HttpStatus.CONFLICT, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(QuestionServiceUnavailableException.class)
	public ResponseEntity<ApiError> handleQuestionServiceUnavailable(
			QuestionServiceUnavailableException exception,
			HttpServletRequest request) {
		return error(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(InvalidQuestionServiceResponseException.class)
	public ResponseEntity<ApiError> handleInvalidQuestionServiceResponse(
			InvalidQuestionServiceResponseException exception,
			HttpServletRequest request) {
		return error(HttpStatus.BAD_GATEWAY, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(FeignException.class)
	public ResponseEntity<ApiError> handleQuestionServiceFailure(
			FeignException exception,
			HttpServletRequest request) {
		if (exception.status() >= 400 && exception.status() < 500) {
			return error(
					HttpStatus.BAD_GATEWAY,
					"Question Service rejected the request",
					request,
					Map.of());
		}
		return error(
				HttpStatus.SERVICE_UNAVAILABLE,
				"Question Service is unavailable",
				request,
				Map.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> handleInvalidRequest(
			MethodArgumentNotValidException exception,
			HttpServletRequest request) {
		Map<String, String> validationErrors = new LinkedHashMap<>();
		for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
			validationErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
		}
		return error(HttpStatus.BAD_REQUEST, "Request validation failed", request, validationErrors);
	}

	@ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
	public ResponseEntity<ApiError> handleConstraintViolation(
			Exception exception,
			HttpServletRequest request) {
		return error(HttpStatus.BAD_REQUEST, "Request validation failed", request, Map.of());
	}

	@ExceptionHandler({HttpMessageNotReadableException.class, MissingServletRequestParameterException.class})
	public ResponseEntity<ApiError> handleMalformedRequest(
			Exception exception,
			HttpServletRequest request) {
		return error(HttpStatus.BAD_REQUEST, "Request body or parameter is missing or malformed", request, Map.of());
	}

	private ResponseEntity<ApiError> error(
			HttpStatus status,
			String message,
			HttpServletRequest request,
			Map<String, String> validationErrors) {
		return ResponseEntity.status(status).body(new ApiError(
				Instant.now(),
				status.value(),
				status.getReasonPhrase(),
				message,
				request.getRequestURI(),
				validationErrors));
	}
}
