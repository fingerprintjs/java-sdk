package com.fingerprint.v4.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fingerprint.v4.model.ErrorCode;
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
import com.fingerprint.v4.model.LabelSubmissionUploadDestination;
import com.fingerprint.v4.model.LabelSubmissionUploadRequest;
import com.fingerprint.v4.sdk.ApiException;
import com.fingerprint.v4.sdk.JSON;
import com.fingerprint.v4.sdk.LabelSubmissionRejectedException;
import com.fingerprint.v4.sdk.MockTransport;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests for POST /labels, POST /labels/bulk and POST /labels/upload. */
public class LabelsApiTest {
  private static final String EVENT_ID = "1735401600000.AbCdEf";
  private static final String SOURCE_ID = "1786370416667.4gsLK5";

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
}
