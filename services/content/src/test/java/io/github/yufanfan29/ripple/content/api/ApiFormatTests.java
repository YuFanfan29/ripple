package io.github.yufanfan29.ripple.content.api;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Checks how every API of the content service writes errors and times. A sample controller that
 * exists only in this test stands in for the real APIs.
 */
@WebMvcTest(controllers = ApiFormatTests.SampleController.class)
// Spring Boot leaves classes nested in a test class out of component scanning, so the sample
// controller is imported here.
@Import({JsonConfiguration.class, ApiFormatTests.SampleController.class})
class ApiFormatTests {

  private final MockMvcTester mvc;

  @Autowired
  ApiFormatTests(MockMvcTester mvc) {
    this.mvc = mvc;
  }

  @Test
  void invalidFieldsAreListedInTheProblem() {
    assertThat(postSample("{\"name\": \"\"}"))
        .hasStatus(HttpStatus.BAD_REQUEST)
        .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
        .bodyJson()
        .isLenientlyEqualTo(
            """
            {"status": 400, "errors": [{"field": "name", "message": "must not be blank"}]}
            """);
  }

  @Test
  void messagesAreInEnglishWhateverLanguageTheClientAsksFor() {
    assertThat(
            mvc.post()
                .uri("/sample")
                .header("Accept-Language", "ja")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"\"}"))
        .bodyJson()
        .extractingPath("$.errors[0].message")
        .isEqualTo("must not be blank");
  }

  @Test
  void malformedJsonIsAProblem() {
    assertThat(postSample("{"))
        .hasStatus(HttpStatus.BAD_REQUEST)
        .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
  }

  @Test
  void errorResponseExceptionsBecomeProblems() {
    assertThat(mvc.get().uri("/sample/conflict"))
        .hasStatus(HttpStatus.CONFLICT)
        .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
        .bodyJson()
        .isLenientlyEqualTo(
            """
            {"status": 409, "detail": "sample conflict"}
            """);
  }

  @Test
  void unknownPathsAreProblems() {
    assertThat(mvc.get().uri("/no-such-path"))
        .hasStatus(HttpStatus.NOT_FOUND)
        .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
  }

  @Test
  void instantsAreWrittenInUtcWithThreeFractionDigits() {
    assertTimeIsWrittenAs("2026-11-25T09:30:00.123456Z", "2026-11-25T09:30:00.123Z");
    assertTimeIsWrittenAs("2026-11-25T09:30:00.120Z", "2026-11-25T09:30:00.120Z");
    assertTimeIsWrittenAs("2026-11-25T09:30:00Z", "2026-11-25T09:30:00.000Z");
  }

  private MockMvcTester.MockMvcRequestBuilder postSample(String json) {
    return mvc.post().uri("/sample").contentType(MediaType.APPLICATION_JSON).content(json);
  }

  private void assertTimeIsWrittenAs(String instant, String expectedJson) {
    assertThat(mvc.get().uri("/sample/time").param("at", instant))
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$.at")
        .isEqualTo(expectedJson);
  }

  @RestController
  static class SampleController {

    record SampleRequest(@NotBlank String name) {}

    record SampleTime(Instant at) {}

    @PostMapping("/sample")
    SampleRequest echo(@Valid @RequestBody SampleRequest request) {
      return request;
    }

    @GetMapping("/sample/conflict")
    void conflict() {
      ErrorResponseException exception = new ErrorResponseException(HttpStatus.CONFLICT);
      exception.setDetail("sample conflict");
      throw exception;
    }

    @GetMapping("/sample/time")
    SampleTime time(@RequestParam Instant at) {
      return new SampleTime(at);
    }
  }
}
