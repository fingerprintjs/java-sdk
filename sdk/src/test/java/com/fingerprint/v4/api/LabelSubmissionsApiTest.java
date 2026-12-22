package com.fingerprint.v4.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fingerprint.v4.model.ErrorCode;
import com.fingerprint.v4.model.LabelSubmission;
import com.fingerprint.v4.model.LabelSubmissionError;
import com.fingerprint.v4.model.LabelSubmissionSearch;
import com.fingerprint.v4.model.LabelSubmissionStatus;
import com.fingerprint.v4.sdk.ApiException;
import com.fingerprint.v4.sdk.MockTransport;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests for GET /label-submissions and GET /label-submissions/{source_id}. */
public class LabelSubmissionsApiTest {
  private static final String SOURCE_ID = "1786370416667.4gsLK5";
  private static final String LIST_RESPONSE = "mocks/labels/label_submissions_200.json";

  private MockTransport transport;
  private FingerprintApi api;

  @BeforeEach
  public void before() {
    transport = new MockTransport();
    api = new FingerprintApi(transport.getApiClient());
  }

  private void assertGetRequest(String path, Map<String, List<String>> expectedQueryParams) {
    MockTransport.Request request = transport.getOnlyRequest();
    assertEquals("GET", request.getMethod());
    assertEquals("https://api.fpjs.io/v4" + path, request.getUrl());
    assertEquals(expectedQueryParams, request.getQueryParams());
    assertFalse(request.hasBody());
  }

  @Test
  public void getLabelSubmissionTest() throws ApiException {
    transport.respondWith(200, "mocks/labels/label_submission_200.json");

    LabelSubmission response = api.getLabelSubmission(SOURCE_ID);

    assertGetRequest("/label-submissions/" + SOURCE_ID, Map.of());
    assertEquals(SOURCE_ID, response.getSourceId());
    assertEquals("api_csv", response.getSourceType());
    assertEquals("fraud-labels-2026-08-31.csv", response.getSourceContext());
    assertEquals(Instant.parse("2026-08-31T09:12:44Z"), response.getSubmittedAt().toInstant());
    assertEquals(LabelSubmissionStatus.COMPLETED, response.getStatus());
    assertEquals(2, response.getTotalApplied());
    assertEquals(1, response.getTotalUnchanged());
    assertEquals(1, response.getTotalRejected());
    assertEquals(2, response.getTotalUnprocessable());
    assertEquals(
        Map.of(
            "1786370416000.Zx9Qw2",
            List.of(
                new LabelSubmissionError()
                    .code("unknown_event_id")
                    .message("event id does not exist")),
            "1786370412345.Pk3Ld8",
            List.of(
                new LabelSubmissionError()
                    .code("event_too_old")
                    .message("row 3: event is older than 180 days"))),
        response.getErrors());
    assertEquals(
        List.of(
            new LabelSubmissionError()
                .code("unreadable_row")
                .message("row 5: bare \" in non-quoted field")),
        response.getSubmissionErrors());
  }

  @Test
  public void getLabelSubmissionNotFoundErrorTest() {
    transport.respondWith(404, "mocks/errors/404_label_submission_not_found.json");

    ApiException exception =
        assertThrows(ApiException.class, () -> api.getLabelSubmission(SOURCE_ID));

    assertGetRequest("/label-submissions/" + SOURCE_ID, Map.of());
    assertEquals(404, exception.getCode());
    assertEquals(
        ErrorCode.LABEL_SUBMISSION_NOT_FOUND, exception.getErrorEntity().getError().getCode());
    assertEquals("label submission not found", exception.getErrorEntity().getError().getMessage());
  }

  @Test
  public void listLabelSubmissionsWithoutParamsTest() throws ApiException {
    transport.respondWith(200, LIST_RESPONSE);

    LabelSubmissionSearch response = api.listLabelSubmissions(null);

    assertGetRequest("/label-submissions", Map.of());
    assertEquals("MTc4NjM3MDQwOTIxMDoxNzg2MzcwNDA5MjEwLm1RN3ZSdA", response.getPaginationKey());
    assertEquals(2, response.getSubmissions().size());

    LabelSubmission completed = response.getSubmissions().get(0);
    assertEquals(SOURCE_ID, completed.getSourceId());
    assertEquals(LabelSubmissionStatus.COMPLETED, completed.getStatus());
    assertEquals(2, completed.getTotalApplied());

    LabelSubmission running = response.getSubmissions().get(1);
    assertEquals("1786370409210.mQ7vRt", running.getSourceId());
    assertEquals("server_api", running.getSourceType());
    assertEquals(LabelSubmissionStatus.RUNNING, running.getStatus());
    assertNull(running.getSourceContext());
    assertNull(running.getTotalApplied());
  }

  /** Multiple statuses are sent as repeated keys. */
  @Test
  public void listLabelSubmissionsAllParamsTest() throws ApiException {
    transport.respondWith(200, LIST_RESPONSE);

    api.listLabelSubmissions(
        new FingerprintApi.ListLabelSubmissionsOptionalParams()
            .setStatus(List.of(LabelSubmissionStatus.COMPLETED, LabelSubmissionStatus.RUNNING))
            .setLimit(2)
            .setPaginationKey("MTc4NjM3MDQxNjY2Nw"));

    assertGetRequest(
        "/label-submissions",
        Map.of(
            "status", List.of("completed", "running"),
            "limit", List.of("2"),
            "pagination_key", List.of("MTc4NjM3MDQxNjY2Nw")));
  }

  @Test
  public void listLabelSubmissionsInvalidStatusErrorTest() {
    transport.respondWith(400, "mocks/errors/400_label_submission_status_invalid.json");

    ApiException exception = assertThrows(ApiException.class, () -> api.listLabelSubmissions(null));

    assertGetRequest("/label-submissions", Map.of());
    assertEquals(400, exception.getCode());
    assertEquals(
        ErrorCode.REQUEST_CANNOT_BE_PARSED, exception.getErrorEntity().getError().getCode());
    assertEquals("invalid status", exception.getErrorEntity().getError().getMessage());
  }
}
