package com.fingerprint.v4;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fingerprint.v4.model.ErrorCode;
import com.fingerprint.v4.model.ErrorResponse;
import com.fingerprint.v4.model.Event;
import com.fingerprint.v4.model.EventRuleAction;
import com.fingerprint.v4.model.EventSearch;
import com.fingerprint.v4.model.LabelSubmission;
import com.fingerprint.v4.model.LabelSubmissionBulkEvent;
import com.fingerprint.v4.model.LabelSubmissionBulkRequest;
import com.fingerprint.v4.model.LabelSubmissionBulkResult;
import com.fingerprint.v4.model.LabelSubmissionEventRequest;
import com.fingerprint.v4.model.LabelSubmissionEventResult;
import com.fingerprint.v4.model.LabelSubmissionRejectedError;
import com.fingerprint.v4.model.LabelSubmissionSearch;
import com.fingerprint.v4.model.LabelSubmissionUploadDestination;
import com.fingerprint.v4.model.LabelSubmissionUploadRequest;
import com.fingerprint.v4.sdk.JSON;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SerializationTest {

  private static final String ERRORS_DIR = "mocks/errors";
  private static final String EVENTS_DIR = "mocks/events";
  private static final String EVENTS_SEARCH_DIR = "mocks/events/search";
  private static final String LABELS_DIR = "mocks/labels";

  private InputStream getFileAsIOStream(final String fileName) {
    InputStream ioStream = this.getClass().getClassLoader().getResourceAsStream(fileName);

    if (ioStream == null) {
      throw new IllegalArgumentException(fileName + " is not found");
    }
    return ioStream;
  }

  private static ObjectMapper getMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    mapper.configure(SerializationFeature.INDENT_OUTPUT, true);
    return mapper;
  }

  @Test
  public void deserializeEventWithUnknownBotResultValue() throws IOException {
    ObjectMapper sdkObjectMapper = JSON.getDefault().getMapper();

    ObjectNode eventNode =
        sdkObjectMapper.readValue(
            getFileAsIOStream("mocks/events/get_event_200.json"), ObjectNode.class);

    // Set bot to an unknown enum value
    eventNode.put("bot", "unknown_future_value");

    assertDoesNotThrow(
        () -> {
          // Convert the modified ObjectNode back to an Event object to test deserialization
          sdkObjectMapper.treeToValue(eventNode, Event.class);
        });
  }

  @Test
  public void deserializeEventWithUnknownSdkPlatformValue() throws IOException {
    ObjectMapper sdkObjectMapper = JSON.getDefault().getMapper();

    ObjectNode eventNode =
        sdkObjectMapper.readValue(
            getFileAsIOStream("mocks/events/get_event_200.json"), ObjectNode.class);

    eventNode.withObject("/sdk").put("platform", "unknown_future_value");

    assertDoesNotThrow(
        () -> {
          // Convert the modified ObjectNode back to an Event object to test deserialization
          sdkObjectMapper.treeToValue(eventNode, Event.class);
        });
  }

  @Test
  public void deserializeEventWithUnknownRuleActionTypeValue() throws IOException {
    ObjectMapper sdkObjectMapper = JSON.getDefault().getMapper();

    ObjectNode eventNode =
        sdkObjectMapper.readValue(
            getFileAsIOStream("mocks/events/get_event_ruleset_200.json"), ObjectNode.class);

    eventNode.withObject("/rule_action").put("type", "unknown_future_value");

    // Convert the modified ObjectNode back to an Event object to test deserialization
    Event event = sdkObjectMapper.treeToValue(eventNode, Event.class);

    assertInstanceOf(EventRuleAction.UnknownEventRuleAction.class, event.getRuleAction());
  }

  @Test
  public void deserializeWebhookEvent() throws IOException {
    ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    mapper.setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL);

    Event event =
        mapper.readValue(getFileAsIOStream("mocks/webhook/webhook_event.json"), Event.class);

    assertEquals("Ibk1527CUFmcnjLwIs4A9", event.getIdentification().getVisitorId());
    assertEquals("1708102555327.NLOjmg", event.getEventId());
  }

  @TestFactory
  public Stream<DynamicTest> deserializeErrorResponses() {
    ObjectMapper sdkObjectMapper = JSON.getDefault().getMapper();

    return listMockFileNames(ERRORS_DIR, name -> true).stream()
        .map(
            fileName ->
                DynamicTest.dynamicTest(
                    fileName,
                    () -> {
                      String resource = ERRORS_DIR + "/" + fileName;

                      ObjectNode errorNode =
                          sdkObjectMapper.readValue(getFileAsIOStream(resource), ObjectNode.class);
                      ErrorResponse errorResponse =
                          sdkObjectMapper.readValue(
                              getFileAsIOStream(resource), ErrorResponse.class);

                      assertNotNull(errorResponse.getError());
                      assertNotEquals(
                          ErrorCode.UNSUPPORTED_VALUE_SDK_UPGRADE_REQUIRED,
                          errorResponse.getError().getCode(),
                          "Unknown error code in " + resource);
                      assertEquals(
                          errorNode.at("/error/code").asText(),
                          errorResponse.getError().getCode().getValue());
                      assertEquals(
                          errorNode.at("/error/message").asText(),
                          errorResponse.getError().getMessage());

                      getMapper().writeValueAsString(errorResponse);
                    }));
  }

  @TestFactory
  public Stream<DynamicTest> deserializeSerializeEvents() {
    ObjectMapper sdkObjectMapper = JSON.getDefault().getMapper();

    return listMockFileNames(EVENTS_DIR, name -> name.startsWith("get_event")).stream()
        .map(
            fileName ->
                DynamicTest.dynamicTest(
                    fileName,
                    () -> {
                      String resource = EVENTS_DIR + "/" + fileName;

                      ObjectNode eventNode =
                          sdkObjectMapper.readValue(getFileAsIOStream(resource), ObjectNode.class);
                      Event event =
                          sdkObjectMapper.readValue(getFileAsIOStream(resource), Event.class);

                      assertEquals(eventNode.get("event_id").asText(), event.getEventId());
                      assertEquals(
                          eventNode.get("timestamp").asLong(), event.getTimestamp().longValue());

                      getMapper().writeValueAsString(event);
                    }));
  }

  @TestFactory
  public Stream<DynamicTest> deserializeSerializeEventSearches() {
    ObjectMapper sdkObjectMapper = JSON.getDefault().getMapper();

    return listMockFileNames(EVENTS_SEARCH_DIR, name -> name.startsWith("get_event_search"))
        .stream()
        .map(
            fileName ->
                DynamicTest.dynamicTest(
                    fileName,
                    () -> {
                      String resource = EVENTS_SEARCH_DIR + "/" + fileName;

                      ObjectNode searchNode =
                          sdkObjectMapper.readValue(getFileAsIOStream(resource), ObjectNode.class);
                      EventSearch eventSearch =
                          sdkObjectMapper.readValue(getFileAsIOStream(resource), EventSearch.class);

                      assertNotNull(eventSearch.getEvents());
                      assertEquals(searchNode.get("events").size(), eventSearch.getEvents().size());
                      for (int i = 0; i < eventSearch.getEvents().size(); i++) {
                        Event event = eventSearch.getEvents().get(i);
                        assertEquals(
                            searchNode.at("/events/" + i + "/event_id").asText(),
                            event.getEventId());
                        assertEquals(
                            searchNode.at("/events/" + i + "/timestamp").asLong(),
                            event.getTimestamp().longValue());
                      }
                      assertEquals(
                          searchNode.path("pagination_key").asText(null),
                          eventSearch.getPaginationKey());

                      getMapper().writeValueAsString(eventSearch);
                    }));
  }

  @Test
  public void allLabelsMocksAreTested() {
    Map<String, Class<?>> testedMocks =
        Map.of(
            "labels.json", LabelSubmissionEventRequest.class,
            "labels_200.json", LabelSubmissionEventResult.class,
            "labels_422_rejected.json", LabelSubmissionRejectedError.class,
            "bulk.json", LabelSubmissionBulkRequest.class,
            "bulk_202.json", LabelSubmissionBulkResult.class,
            "bulk_422_rejected.json", LabelSubmissionRejectedError.class,
            "upload.json", LabelSubmissionUploadRequest.class,
            "upload_200.json", LabelSubmissionUploadDestination.class,
            "label_submission_200.json", LabelSubmission.class,
            "label_submissions_200.json", LabelSubmissionSearch.class);

    assertEquals(
        new HashSet<>(listMockFileNames(LABELS_DIR, name -> true)),
        testedMocks.keySet(),
        "Every mock in " + LABELS_DIR + " must have a deserialization test");
  }

  @Test
  public void deserializeLabelSubmissionEventRequest() throws IOException {
    LabelSubmissionEventRequest request =
        readLabelsMock("labels.json", LabelSubmissionEventRequest.class);

    assertEquals("1735401600000.AbCdEf", request.getEventId());
  }

  @Test
  public void deserializeLabelSubmissionEventResult() throws IOException {
    LabelSubmissionEventResult applied =
        readLabelsMock("labels_200.json", LabelSubmissionEventResult.class);

    assertEquals("1735401600000.AbCdEf", applied.getEventId());
  }

  @Test
  public void deserializeLabelSubmissionBulkRequest() throws IOException {
    LabelSubmissionBulkRequest request =
        readLabelsMock("bulk.json", LabelSubmissionBulkRequest.class);

    assertEquals(
        List.of("1735401600000.AbCdEf", "1735401600000.gHiJkL"),
        request.getEvents().stream()
            .map(LabelSubmissionBulkEvent::getEventId)
            .collect(Collectors.toList()));
  }

  @Test
  public void deserializeLabelSubmissionBulkResult() throws IOException {
    LabelSubmissionBulkResult queued =
        readLabelsMock("bulk_202.json", LabelSubmissionBulkResult.class);

    assertEquals("1786370416667.4gsLK5", queued.getSourceId());
  }

  @Test
  public void deserializeLabelSubmissionRejectedError() throws IOException {
    LabelSubmissionRejectedError event =
        readLabelsMock("labels_422_rejected.json", LabelSubmissionRejectedError.class);
    LabelSubmissionRejectedError bulk =
        readLabelsMock("bulk_422_rejected.json", LabelSubmissionRejectedError.class);

    assertEquals(ErrorCode.LABEL_SUBMISSION_REJECTED, event.getError().getCode());
    assertEquals(Set.of("1735401600000.AbCdEf"), event.getLabelSubmissionErrors().keySet());
    assertEquals(ErrorCode.LABEL_SUBMISSION_REJECTED, bulk.getError().getCode());
    assertEquals(
        Set.of("1735401600000.AbCdEf", "1786370410000.Zq8RtY"),
        bulk.getLabelSubmissionErrors().keySet());
  }

  @Test
  public void deserializeLabelSubmissionUploadRequest() throws IOException {
    assertNotNull(readLabelsMock("upload.json", LabelSubmissionUploadRequest.class));
  }

  @Test
  public void deserializeLabelSubmissionUploadDestination() throws IOException {
    assertNotNull(readLabelsMock("upload_200.json", LabelSubmissionUploadDestination.class));
  }

  @Test
  public void deserializeLabelSubmission() throws IOException {
    LabelSubmission submission = readLabelsMock("label_submission_200.json", LabelSubmission.class);

    assertEquals(
        Set.of("1786370416000.Zx9Qw2", "1786370412345.Pk3Ld8"), submission.getErrors().keySet());
  }

  @Test
  public void deserializeLabelSubmissionSearch() throws IOException {
    LabelSubmissionSearch search =
        readLabelsMock("label_submissions_200.json", LabelSubmissionSearch.class);

    assertEquals(2, search.getSubmissions().size());
  }

  private <T> T readLabelsMock(String fileName, Class<T> modelClass) throws IOException {
    return JSON.getDefault()
        .getMapper()
        .readValue(getFileAsIOStream(LABELS_DIR + "/" + fileName), modelClass);
  }

  private List<String> listMockFileNames(String directoryName, Predicate<String> fileNameFilter) {
    URL directory = this.getClass().getClassLoader().getResource(directoryName);

    if (directory == null) {
      throw new IllegalStateException(directoryName + " is not found");
    }

    File[] files;
    try {
      files =
          new File(directory.toURI())
              .listFiles((dir, name) -> name.endsWith(".json") && fileNameFilter.test(name));
    } catch (URISyntaxException e) {
      throw new IllegalStateException(e);
    }

    if (files == null || files.length == 0) {
      throw new IllegalStateException("No mocks found in " + directoryName);
    }

    return Arrays.stream(files).map(File::getName).sorted().collect(Collectors.toList());
  }
}
