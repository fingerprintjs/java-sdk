package com.fingerprint.example;

import com.fingerprint.v4.api.FingerprintApi;
import com.fingerprint.v4.model.Event;
import com.fingerprint.v4.model.EventRuleActionAllow;
import com.fingerprint.v4.model.EventRuleActionBlock;
import com.fingerprint.v4.model.EventSearch;
import com.fingerprint.v4.model.EventUpdate;
import com.fingerprint.v4.model.LabelSubmission;
import com.fingerprint.v4.model.LabelSubmissionBulkEvent;
import com.fingerprint.v4.model.LabelSubmissionBulkOutcome;
import com.fingerprint.v4.model.LabelSubmissionBulkRequest;
import com.fingerprint.v4.model.LabelSubmissionBulkResult;
import com.fingerprint.v4.model.LabelSubmissionEventOutcome;
import com.fingerprint.v4.model.LabelSubmissionEventRequest;
import com.fingerprint.v4.model.LabelSubmissionEventResult;
import com.fingerprint.v4.model.LabelSubmissionLabel;
import com.fingerprint.v4.model.LabelSubmissionSearch;
import com.fingerprint.v4.model.LabelSubmissionStatus;
import com.fingerprint.v4.model.LabelSubmissionUploadDestination;
import com.fingerprint.v4.model.LabelSubmissionUploadRequest;
import com.fingerprint.v4.model.RequestHeaderModifications;
import com.fingerprint.v4.sdk.ApiException;
import com.fingerprint.v4.sdk.Configuration;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class FunctionalTests {

  public static void main(String... args) {
    final String apiSecret = System.getenv("FPJS_API_SECRET");
    if (apiSecret == null || apiSecret.isBlank()) {
      System.err.println("Missing required environment variable: FPJS_API_SECRET");
      System.exit(1);
    }

    final String regionEnv = System.getenv("FPJS_API_REGION");
    final String region =
        regionEnv != null ? regionEnv.toLowerCase(Locale.getDefault()).trim() : "us";

    final FingerprintApi api = new FingerprintApi(Configuration.createApiClient(apiSecret, region));

    // The start and end timestamp for a search can be specified as UNIX epoch milliseconds
    // value or an OffsetDateTime
    long end = Instant.now().toEpochMilli();
    OffsetDateTime start = OffsetDateTime.now().minus(29, ChronoUnit.DAYS);

    String eventId = "";

    // Search events
    try {
      final EventSearch events =
          api.searchEvents(
              new FingerprintApi.SearchEventsOptionalParams()
                  .setLimit(2)
                  .setStartDateTime(start)
                  .setEnd(end));
      assert events.getEvents() != null;
      if (events.getEvents().isEmpty()) {
        System.err.println("FingerprintApi.searchEvents: is empty");
        System.exit(1);
      }
      final Event firstEvent = events.getEvents().get(0);
      assert firstEvent != null;
      eventId = firstEvent.getEventId();
      System.out.println(events.getEvents());
    } catch (ApiException e) {
      System.err.println("Exception when calling FingerprintApi.searchEvents:" + e.getMessage());
      System.exit(1);
    }

    // Get identification event
    try {
      final Event event = api.getEvent(eventId);
      System.out.println(event);
    } catch (ApiException e) {
      System.err.println("Exception when calling FingerprintApi.getEvent:" + e.getMessage());
      System.exit(1);
    }

    // Update identification event
    final String requestIdToUpdate = System.getenv("FPJS_REQUEST_ID_TO_UPDATE");
    if (requestIdToUpdate != null) {
      try {
        final HashMap<String, Object> tags =
            new HashMap<>() {
              {
                put("timestamp", new Timestamp(new Date().getTime()));
              }
            };
        api.updateEvent(requestIdToUpdate, new EventUpdate().tags(tags));
      } catch (ApiException e) {
        System.err.println("Exception when calling FingerprintApi.updateEvent:" + e.getMessage());
        System.exit(1);
      }
    }

    // Delete visitor data
    final String visitorIdToDelete = System.getenv("FPJS_VISITOR_ID_TO_DELETE");
    if (visitorIdToDelete != null) {
      try {
        api.deleteVisitorData(visitorIdToDelete);
      } catch (ApiException e) {
        System.err.println("Exception when calling FingerprintApi.deleteVisitor:" + e.getMessage());
        System.exit(1);
      }
    }

    // Check that old events are still match expected format
    try {
      final EventSearch oldEvents =
          api.searchEvents(
              new FingerprintApi.SearchEventsOptionalParams()
                  .setLimit(2)
                  .setStartDateTime(start)
                  .setEnd(end)
                  .setReverse(true));
      assert oldEvents.getEvents() != null;
      if (oldEvents.getEvents().isEmpty()) {
        System.err.println("FingerprintApi.searchEvents: is empty for old events");
        System.exit(1);
      }
      final Event oldEvent = oldEvents.getEvents().get(0);
      assert oldEvent != null;
      String oldRequestId = oldEvent.getEventId();

      if (eventId.equals(oldRequestId)) {
        System.err.println("Old events are identical to new");
        System.exit(1);
      }

      try {
        api.getEvent(oldRequestId);
      } catch (ApiException e) {
        System.err.println(
            "Exception when trying to request old event \""
                + oldRequestId
                + "\":"
                + e.getMessage());
        System.exit(1);
      }
      System.out.println("Old events are good");
    } catch (ApiException e) {
      System.err.println("Exception when trying to read old data:" + e.getMessage());
      System.exit(1);
    }

    // Evaluate a ruleset
    final String rulesetId = System.getenv("FPJS_RULESET_ID");
    if (rulesetId != null) {
      try {
        final Event event =
            api.getEvent(
                eventId, new FingerprintApi.GetEventOptionalParams().setRulesetId(rulesetId));
        if (event.getRuleAction() instanceof EventRuleActionAllow) {
          EventRuleActionAllow allow = (EventRuleActionAllow) event.getRuleAction();
          System.out.printf(
              "Rule action is allow\nRule id: %s\nRule expression: %s\n",
              allow.getRuleId(), allow.getRuleExpression());
          if (allow.getRequestHeaderModifications() != null) {
            RequestHeaderModifications requestHeaderModifications =
                allow.getRequestHeaderModifications();
            System.out.printf(
                "Request header modifications to set %s, to append %s, to remove %s\n",
                requestHeaderModifications.getSet(),
                requestHeaderModifications.getAppend(),
                requestHeaderModifications.getRemove());
          }
        } else if (event.getRuleAction() instanceof EventRuleActionBlock) {
          EventRuleActionBlock block = (EventRuleActionBlock) event.getRuleAction();
          System.out.printf(
              "Rule action is block. Rule id: %s\nRule expression: %s\nStatus code: %d\nHeaders: %s\nBody: %s\n",
              block.getRuleId(),
              block.getRuleExpression(),
              block.getStatusCode(),
              block.getHeaders(),
              block.getBody());
        } else if (event.getRuleAction() != null) {
          System.out.println(
              "Action type is unexpected (please make sure the library is at the latest version");
        } else {
          System.err.println(
              "Fingerprint.getEvent ruleset evaluation: failed to produce a rule action");
          System.exit(1);
        }
      } catch (ApiException e) {
        System.err.println("Exception when trying to evaluate ruleset:" + e.getMessage());
        System.exit(1);
      }
    }

    // Submit fraud labels for an event
    final List<LabelSubmissionLabel> labels =
        List.of(new LabelSubmissionLabel().label("non_fraud").state(true));
    try {
      final LabelSubmissionEventResult result =
          api.submitEventFraudLabels(
              new LabelSubmissionEventRequest().eventId(eventId).labels(labels));
      System.out.println(result);
      // The event already has the label if an earlier run submitted it
      if (isBlank(result.getSourceId())
          || !eventId.equals(result.getEventId())
          || (result.getStatus() != LabelSubmissionEventOutcome.APPLIED
              && result.getStatus() != LabelSubmissionEventOutcome.UNCHANGED)) {
        System.err.println("FingerprintApi.submitEventFraudLabels: unexpected response");
        System.exit(1);
      }
    } catch (ApiException e) {
      System.err.println(
          "Exception when calling FingerprintApi.submitEventFraudLabels:" + e.getMessage());
      System.exit(1);
    }

    // Submit a batch of fraud labels
    String bulkSourceId = "";
    try {
      final LabelSubmissionBulkResult result =
          api.submitBulkFraudLabels(
              new LabelSubmissionBulkRequest()
                  .events(
                      List.of(new LabelSubmissionBulkEvent().eventId(eventId).labels(labels))));
      System.out.println(result);
      if (isBlank(result.getSourceId())
          || result.getStatus() != LabelSubmissionBulkOutcome.QUEUED) {
        System.err.println("FingerprintApi.submitBulkFraudLabels: unexpected response");
        System.exit(1);
      }
      bulkSourceId = result.getSourceId();
    } catch (ApiException e) {
      System.err.println(
          "Exception when calling FingerprintApi.submitBulkFraudLabels:" + e.getMessage());
      System.exit(1);
    }

    // Get the bulk label submission
    try {
      final LabelSubmission submission = api.getLabelSubmission(bulkSourceId);
      System.out.println(submission);
      if (!bulkSourceId.equals(submission.getSourceId())) {
        System.err.println("FingerprintApi.getLabelSubmission: unexpected response");
        System.exit(1);
      }
    } catch (ApiException e) {
      System.err.println(
          "Exception when calling FingerprintApi.getLabelSubmission:" + e.getMessage());
      System.exit(1);
    }

    // Start a fraud labels upload. No file is uploaded to the returned URL.
    try {
      final LabelSubmissionUploadDestination destination =
          api.startFraudLabelsUpload(
              new LabelSubmissionUploadRequest().fileName("java-sdk-functional-test.csv"));
      // The upload URL is pre-signed, so don't print the whole response
      System.out.println("Label upload source id: " + destination.getSourceId());
      if (isBlank(destination.getSourceId())
          || destination.getUploadUrl() == null
          || destination.getUploadHeaders() == null
          || destination.getUploadHeaders().isEmpty()) {
        System.err.println("FingerprintApi.startFraudLabelsUpload: unexpected response");
        System.exit(1);
      }
    } catch (ApiException e) {
      System.err.println(
          "Exception when calling FingerprintApi.startFraudLabelsUpload:" + e.getMessage());
      System.exit(1);
    }

    // List label submissions. The bulk submission and the upload above guarantee at least two, but
    // the ids aren't compared because concurrent runs in the same workspace create submissions too.
    try {
      final LabelSubmissionSearch submissions =
          api.listLabelSubmissions(
              new FingerprintApi.ListLabelSubmissionsOptionalParams().setLimit(2));
      System.out.println(submissions);
      if (submissions.getSubmissions().size() != 2) {
        System.err.println("FingerprintApi.listLabelSubmissions: expected two submissions");
        System.exit(1);
      }
    } catch (ApiException e) {
      System.err.println(
          "Exception when calling FingerprintApi.listLabelSubmissions:" + e.getMessage());
      System.exit(1);
    }

    // List completed label submissions. There may be none.
    try {
      final LabelSubmissionSearch submissions =
          api.listLabelSubmissions(
              new FingerprintApi.ListLabelSubmissionsOptionalParams()
                  .setStatus(List.of(LabelSubmissionStatus.COMPLETED))
                  .setLimit(5));
      System.out.println(submissions);
      for (LabelSubmission submission : submissions.getSubmissions()) {
        if (submission.getStatus() != LabelSubmissionStatus.COMPLETED) {
          System.err.println(
              "FingerprintApi.listLabelSubmissions: expected only completed submissions");
          System.exit(1);
        }
      }
    } catch (ApiException e) {
      System.err.println(
          "Exception when calling FingerprintApi.listLabelSubmissions with a status:"
              + e.getMessage());
      System.exit(1);
    }

    // Get a label submission that doesn't exist
    try {
      api.getLabelSubmission("1662542583652.pLBzes");
      System.err.println("FingerprintApi.getLabelSubmission: expected a 404 for an unknown id");
      System.exit(1);
    } catch (ApiException e) {
      if (e.getCode() != 404) {
        System.err.println(
            "Exception when calling FingerprintApi.getLabelSubmission with an unknown id:"
                + e.getMessage());
        System.exit(1);
      }
    }

    System.out.println("Checks Passed");
    System.exit(0);
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
