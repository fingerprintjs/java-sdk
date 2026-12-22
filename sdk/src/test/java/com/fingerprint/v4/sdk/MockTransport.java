package com.fingerprint.v4.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fingerprint.v4.api.FingerprintApi;
import jakarta.ws.rs.client.ClientRequestFilter;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.mockito.Mockito;

/**
 * Mocks {@link ApiClient#sendRequest}, the last step before a request leaves the SDK, so tests can
 * check the outgoing HTTP request and the handling of a raw HTTP response without a network.
 *
 * <p>It lives in this package because {@code sendRequest} is protected.
 */
public final class MockTransport {
  private static final String API_KEY = "test_api_key";
  private static final String REQUEST_PROPERTY = Request.class.getName();

  private final ApiClient apiClient = Mockito.spy(new ApiClient());
  private final List<Request> requests = new ArrayList<>();
  private Response.ResponseBuilder response;

  public MockTransport() {
    apiClient.setBearerToken(API_KEY);

    // Jersey only exposes the request URI and headers to filters, and only responses that went
    // through its client can be deserialized. Aborting here provides both without any I/O.
    ClientRequestFilter abortFilter =
        context -> {
          Request request = (Request) context.getProperty(REQUEST_PROPERTY);
          request.uri = context.getUri();
          request.authorization = context.getHeaderString("Authorization");
          context.abortWith(response.build());
        };
    apiClient.getHttpClient().register(abortFilter);

    Mockito.doAnswer(
            invocation ->
                handle(
                    invocation.getArgument(0),
                    invocation.getArgument(1),
                    invocation.getArgument(2)))
        .when(apiClient)
        .sendRequest(anyString(), any(), any());
  }

  private Response handle(String method, Invocation.Builder builder, Entity<?> entity) {
    assertNotNull(response, "unexpected request: no response was configured");

    Request request = new Request(method, entity);
    requests.add(request);
    return builder.property(REQUEST_PROPERTY, request).method(method);
  }

  public ApiClient getApiClient() {
    return apiClient;
  }

  /** Answers requests with the given status and an empty body. */
  public void respondWith(int status) {
    response = Response.status(status);
  }

  /** Answers requests with the given status and the unmodified JSON test resource as the body. */
  public void respondWith(int status, String resource) {
    try (InputStream stream = getClass().getClassLoader().getResourceAsStream(resource)) {
      assertNotNull(stream, resource + " is not found");
      response =
          Response.status(status).type(MediaType.APPLICATION_JSON).entity(stream.readAllBytes());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * Returns the only request that was sent, after checking what is common to all operations: the
   * authorization and the integration info.
   */
  public Request getOnlyRequest() {
    assertEquals(1, requests.size(), "number of requests sent");
    Request request = requests.get(0);
    assertEquals("Bearer " + API_KEY, request.authorization);
    assertEquals(List.of(FingerprintApi.INTEGRATION_INFO), request.getAllQueryParams().get("ii"));
    return request;
  }

  /** An HTTP request the SDK tried to send. */
  public final class Request {
    private final String method;
    private final Entity<?> entity;
    private URI uri;
    private String authorization;

    private Request(String method, Entity<?> entity) {
      this.method = method;
      this.entity = entity;
    }

    public String getMethod() {
      return method;
    }

    /** The URL without the query string. */
    public String getUrl() {
      return uri.toString().split("\\?", 2)[0];
    }

    /** The decoded query parameters, except for the integration info. */
    public Map<String, List<String>> getQueryParams() {
      Map<String, List<String>> params = getAllQueryParams();
      params.remove("ii");
      return params;
    }

    private Map<String, List<String>> getAllQueryParams() {
      Map<String, List<String>> params = new TreeMap<>();
      if (uri.getRawQuery() == null) {
        return params;
      }
      for (String param : uri.getRawQuery().split("&")) {
        String[] pair = param.split("=", 2);
        params
            .computeIfAbsent(
                URLDecoder.decode(pair[0], StandardCharsets.UTF_8), name -> new ArrayList<>())
            .add(URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
      }
      return params;
    }

    public boolean hasBody() {
      return !"".equals(entity.getEntity());
    }

    /** The body as the SDK's own JSON mapper writes it. */
    public JsonNode getJsonBody() {
      assertEquals(MediaType.APPLICATION_JSON_TYPE, entity.getMediaType());
      ObjectMapper mapper = apiClient.getJSON().getMapper();
      try {
        return mapper.readTree(mapper.writeValueAsBytes(entity.getEntity()));
      } catch (IOException e) {
        throw new UncheckedIOException(e);
      }
    }
  }
}
