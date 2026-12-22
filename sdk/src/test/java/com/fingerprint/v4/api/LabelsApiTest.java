package com.fingerprint.v4.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fingerprint.v4.model.ErrorCode;
import com.fingerprint.v4.model.LabelSubmission;
import com.fingerprint.v4.model.LabelSubmissionBulkEvent;
import com.fingerprint.v4.model.LabelSubmissionBulkOutcome;
import com.fingerprint.v4.model.LabelSubmissionBulkRequest;
import com.fingerprint.v4.model.LabelSubmissionBulkResult;
import com.fingerprint.v4.model.LabelSubmissionError;
import com.fingerprint.v4.model.LabelSubmissionEventOutcome;
import com.fingerprint.v4.model.LabelSubmissionEventRequest;
import com.fingerprint.v4.model.LabelSubmissionEventResult;
import com.fingerprint.v4.model.LabelSubmissionLabel;
import com.fingerprint.v4.model.LabelSubmissionRejectedError;
import com.fingerprint.v4.model.LabelSubmissionSearch;
import com.fingerprint.v4.model.LabelSubmissionStatus;
import com.fingerprint.v4.model.LabelSubmissionUploadDestination;
import com.fingerprint.v4.model.LabelSubmissionUploadRequest;
import com.fingerprint.v4.sdk.ApiException;
import com.fingerprint.v4.sdk.JSON;
import com.fingerprint.v4.sdk.LabelSubmissionRejectedException;
import com.fingerprint.v4.sdk.MockTransport;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for POST /labels, POST /labels/bulk, POST /labels/upload, GET /label-submissions and GET
 * /label-submissions/{source_id}.
 */
public class LabelsApiTest {
  private static final String EVENT_ID = "1735401600000.AbCdEf";
  private static final String SOURCE_ID = "1786370416667.4gsLK5";
  private static final String LIST_RESPONSE = "mocks/labels/label_submissions_200.json";

  private MockTransport transport;
  private FingerprintApi api;

  @BeforeEach
  public void before() {
    transport = new MockTransport();
    api = new FingerprintApi(transport.getApiClient());
  }

  private void assertPostRequest(String path, String expectedBodyResource) throws IOException {
    MockTransport.Request request = transport.getOnlyRequest();
    assertEquals("POST", request.getMethod());
    assertEquals("https://api.fpjs.io/v4" + path, request.getUrl());
    assertEquals(Map.of(), request.getQueryParams());
    try (InputStream expectedBody =
        getClass().getClassLoader().getResourceAsStream(expectedBodyResource)) {
      assertEquals(JSON.getDefault().getMapper().readTree(expectedBody), request.getJsonBody());
    }
  }

  private void assertGetRequest(String path, Map<String, List<String>> expectedQueryParams) {
    MockTransport.Request request = transport.getOnlyRequest();
    assertEquals("GET", request.getMethod());
    assertEquals("https://api.fpjs.io/v4" + path, request.getUrl());
    assertEquals(expectedQueryParams, request.getQueryParams());
    assertFalse(request.hasBody());
  }

  private static LabelSubmissionLabel label(String label, boolean state) {
    return new LabelSubmissionLabel().label(label).state(state);
  }

  /** The request in mocks/labels/labels.json. */
  private static LabelSubmissionEventRequest eventRequest() {
    return new LabelSubmissionEventRequest()
        .eventId(EVENT_ID)
        .labels(List.of(label("non_fraud", false), label("fake_account", true)));
  }

  /** The request in mocks/labels/bulk.json. */
  private static LabelSubmissionBulkRequest bulkRequest() {
    return new LabelSubmissionBulkRequest()
        .events(
            List.of(
                new LabelSubmissionBulkEvent()
                    .eventId(EVENT_ID)
                    .labels(List.of(label("non_fraud", false), label("fake_account", true))),
                new LabelSubmissionBulkEvent()
                    .eventId("1735401600000.gHiJkL")
                    .labels(List.of(label("non_fraud", true)))));
  }

  @Test
  public void submitEventFraudLabelsTest() throws ApiException, IOException {
    transport.respondWith(200, "mocks/labels/labels_200.json");

    LabelSubmissionEventResult response = api.submitEventFraudLabels(eventRequest());

    assertPostRequest("/labels", "mocks/labels/labels.json");
    assertEquals(SOURCE_ID, response.getSourceId());
    assertEquals("server_api", response.getSourceType());
    assertEquals(EVENT_ID, response.getEventId());
    assertEquals(LabelSubmissionEventOutcome.APPLIED, response.getStatus());
  }

  @Test
  public void submitEventFraudLabelsRejectedTest() throws IOException {
    transport.respondWith(422, "mocks/labels/labels_422_rejected.json");

    LabelSubmissionRejectedException exception =
        assertThrows(
            LabelSubmissionRejectedException.class,
            () -> api.submitEventFraudLabels(eventRequest()));

    assertPostRequest("/labels", "mocks/labels/labels.json");
    assertEquals(422, exception.getCode());
    assertEquals(
        ErrorCode.LABEL_SUBMISSION_REJECTED, exception.getErrorEntity().getError().getCode());
    LabelSubmissionRejectedError error = exception.getLabelSubmissionRejectedError();
    assertEquals(ErrorCode.LABEL_SUBMISSION_REJECTED, error.getError().getCode());
    assertEquals("the event can't be labeled, nothing was stored", error.getError().getMessage());
    assertEquals(SOURCE_ID, error.getSourceId());
    assertEquals(
        Map.of(
            EVENT_ID,
            List.of(
                new LabelSubmissionError()
                    .code("event_too_old")
                    .message("event is older than 30 days"))),
        error.getLabelSubmissionErrors());
  }

  /** Other statuses of the same operation still produce a plain {@link ApiException}. */
  @Test
  public void submitEventFraudLabelsInvalidRequestTest() throws IOException {
    transport.respondWith(400, "mocks/errors/400_request_body_invalid.json");

    ApiException exception =
        assertThrows(ApiException.class, () -> api.submitEventFraudLabels(eventRequest()));

    assertPostRequest("/labels", "mocks/labels/labels.json");
    assertEquals(ApiException.class, exception.getClass());
    assertEquals(400, exception.getCode());
    assertEquals(
        ErrorCode.REQUEST_CANNOT_BE_PARSED, exception.getErrorEntity().getError().getCode());
  }

  /** A 422 without a usable body falls back to a plain {@link ApiException}. */
  @Test
  public void submitEventFraudLabelsRejectedWithoutBodyTest() throws IOException {
    transport.respondWith(422);

    ApiException exception =
        assertThrows(ApiException.class, () -> api.submitEventFraudLabels(eventRequest()));

    assertPostRequest("/labels", "mocks/labels/labels.json");
    assertEquals(ApiException.class, exception.getClass());
    assertEquals(422, exception.getCode());
  }

  @Test
  public void submitBulkFraudLabelsTest() throws ApiException, IOException {
    transport.respondWith(202, "mocks/labels/bulk_202.json");

    LabelSubmissionBulkResult response = api.submitBulkFraudLabels(bulkRequest());

    assertPostRequest("/labels/bulk", "mocks/labels/bulk.json");
    assertEquals(SOURCE_ID, response.getSourceId());
    assertEquals("server_api", response.getSourceType());
    assertEquals(LabelSubmissionBulkOutcome.QUEUED, response.getStatus());
    assertTrue(response.getErrors().isEmpty());
  }

  @Test
  public void submitBulkFraudLabelsRejectedTest() throws IOException {
    transport.respondWith(422, "mocks/labels/bulk_422_rejected.json");

    LabelSubmissionRejectedException exception =
        assertThrows(
            LabelSubmissionRejectedException.class, () -> api.submitBulkFraudLabels(bulkRequest()));

    assertPostRequest("/labels/bulk", "mocks/labels/bulk.json");
    assertEquals(422, exception.getCode());
    LabelSubmissionRejectedError error = exception.getLabelSubmissionRejectedError();
    assertEquals(ErrorCode.LABEL_SUBMISSION_REJECTED, error.getError().getCode());
    assertEquals(SOURCE_ID, error.getSourceId());
    assertEquals(
        Map.of(
            EVENT_ID,
            List.of(
                new LabelSubmissionError()
                    .code("event_too_old")
                    .message("event is older than 180 days")),
            "1786370410000.Zq8RtY",
            List.of(
                new LabelSubmissionError()
                    .code("duplicate_event_id")
                    .message("event id appears more than once in this submission"))),
        error.getLabelSubmissionErrors());
  }

  @Test
  public void startFraudLabelsUploadTest() throws ApiException, IOException {
    transport.respondWith(200, "mocks/labels/upload_200.json");

    LabelSubmissionUploadDestination response =
        api.startFraudLabelsUpload(
            new LabelSubmissionUploadRequest().fileName("fraud-labels-2026-08-31.csv"));

    assertPostRequest("/labels/upload", "mocks/labels/upload.json");
    assertEquals("1788461189161.aUfIb0", response.getSourceId());
    assertEquals("api_csv", response.getSourceType());
    assertEquals(
        URI.create(
            "https://fraud-labels-ingest.s3.amazonaws.com/uploads/sub_1234/1788461189161.aUfIb0"
                + "?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Expires=1800"),
        response.getUploadUrl());
    assertEquals(
        Map.of(
            "Content-Type", List.of("text/csv"),
            "Host", List.of("fraud-labels-ingest.s3.amazonaws.com"),
            "If-None-Match", List.of("*")),
        response.getUploadHeaders());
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
