package io.github.yufanfan29.ripple.content.api;

import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Writes errors as RFC 9457 problem details ({@code application/problem+json}), as the conventions
 * require.
 *
 * <p>The base class already does this for the errors that Spring MVC raises, such as malformed JSON
 * or an unknown path, and for every {@link org.springframework.web.ErrorResponseException}. This
 * class adds the list of invalid fields, so that clients can show what to fix.
 */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException exception,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    ProblemDetail problem = exception.getBody();
    problem.setDetail("Some fields are invalid.");
    problem.setProperty("errors", fieldProblems(exception.getFieldErrors()));
    return handleExceptionInternal(exception, problem, headers, status, request);
  }

  private static List<FieldProblem> fieldProblems(List<FieldError> errors) {
    return errors.stream()
        .map(error -> new FieldProblem(error.getField(), error.getDefaultMessage()))
        .toList();
  }

  /** One invalid field and what is wrong with it. */
  record FieldProblem(String field, String message) {}
}
