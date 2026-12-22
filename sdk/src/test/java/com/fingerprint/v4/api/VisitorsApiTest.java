package com.fingerprint.v4.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.fingerprint.v4.sdk.ApiException;
import com.fingerprint.v4.sdk.MockTransport;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests for DELETE /visitors/{visitor_id}. */
public class VisitorsApiTest {
  private static final String VISITOR_ID = "AcxioeQKffpXF8iGQK3P";

  private MockTransport transport;
  private FingerprintApi api;

  @BeforeEach
  public void before() {
    transport = new MockTransport();
    api = new FingerprintApi(transport.getApiClient());
  }

  @Test
  public void deleteVisitorDataTest() throws ApiException {
    transport.respondWith(200);

    api.deleteVisitorData(VISITOR_ID);

    MockTransport.Request request = transport.getOnlyRequest();
    assertEquals("DELETE", request.getMethod());
    assertEquals("https://api.fpjs.io/v4/visitors/" + VISITOR_ID, request.getUrl());
    assertEquals(Map.of(), request.getQueryParams());
    assertFalse(request.hasBody());
  }
}
