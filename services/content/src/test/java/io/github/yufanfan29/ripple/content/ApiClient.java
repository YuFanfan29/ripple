package io.github.yufanfan29.ripple.content;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/**
 * Sends JSON requests to the content service under test, the way a client does. It reads every
 * response in full and never throws for an error status, so tests can check any answer.
 */
public final class ApiClient {

  private final RestClient client;

  public ApiClient(int port) {
    this.client = RestClient.create("http://localhost:" + port);
  }

  public ApiResponse post(String path, Object body) {
    return client
        .post()
        .uri(path)
        .contentType(MediaType.APPLICATION_JSON)
        .body(body)
        .exchange(
            (request, response) ->
                new ApiResponse(
                    response.getStatusCode().value(),
                    response.getHeaders(),
                    new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8)));
  }

  /** An HTTP response, read in full. */
  public record ApiResponse(int status, HttpHeaders headers, String body) {

    public MediaType contentType() {
      return headers.getContentType();
    }

    /** Reads a value from the JSON body with a JsonPath expression, such as {@code $.id}. */
    public <T> T json(String path) {
      return JsonPath.read(body, path);
    }
  }
}
