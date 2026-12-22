package com.fingerprint.v4.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fingerprint.v4.model.ErrorCode;
import com.fingerprint.v4.model.ErrorResponse;
import com.fingerprint.v4.model.Event;
import com.fingerprint.v4.model.EventRuleActionBlock;
import com.fingerprint.v4.model.EventUpdate;
import com.fingerprint.v4.model.ProxyDetails;
import com.fingerprint.v4.model.RuleActionType;
import com.fingerprint.v4.model.VelocityData;
import com.fingerprint.v4.sdk.ApiException;
import com.fingerprint.v4.sdk.JSON;
import com.fingerprint.v4.sdk.MockTransport;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests for GET and PATCH /events/{event_id}. */
public class EventsByIdApiTest {
  private static final String EVENT_ID = "0KSh65EnVoB85JBmloQK";

  private MockTransport transport;
  private FingerprintApi api;

  @BeforeEach
  public void before() {
    transport = new MockTransport();
    api = new FingerprintApi(transport.getApiClient());
  }

  private void assertGetEventRequest() {
    MockTransport.Request request = transport.getOnlyRequest();
    assertEquals("GET", request.getMethod());
    assertEquals("https://api.fpjs.io/v4/events/" + EVENT_ID, request.getUrl());
    assertEquals(Map.of(), request.getQueryParams());
    assertFalse(request.hasBody());
  }

  private void assertUpdateEventRequest(String expectedBody) throws JsonProcessingException {
    MockTransport.Request request = transport.getOnlyRequest();
    assertEquals("PATCH", request.getMethod());
    assertEquals("https://api.fpjs.io/v4/events/" + EVENT_ID, request.getUrl());
    assertEquals(Map.of(), request.getQueryParams());
    assertEquals(JSON.getDefault().getMapper().readTree(expectedBody), request.getJsonBody());
  }

  @Test
  public void getEventTest() throws ApiException {
    transport.respondWith(200, "mocks/events/get_event_200.json");

    Event response = api.getEvent(EVENT_ID);

    assertGetEventRequest();
    assertNotNull(response);
    assertNotNull(response.getIdentification());
    assertEquals("Ibk1527CUFmcnjLwIs4A9", response.getIdentification().getVisitorId());

    assertFalse(response.getClonedApp());
    assertFalse(response.getEmulator());
    assertFalse(response.getFrida());
    assertFalse(response.getJailbroken());
    assertFalse(response.getIpBlocklist().getEmailSpam());
    assertFalse(response.getIpBlocklist().getTorNode());
    assertTrue(response.getProxy());
    assertEquals(ProxyDetails.ProxyTypeEnum.RESIDENTIAL, response.getProxyDetails().getProxyType());
    assertEquals(1708102555327L, response.getProxyDetails().getLastSeenAt());
    assertFalse(response.getTampering());
    assertFalse(response.getVpn());
    assertFalse(response.getVirtualMachine());
    assertInstanceOf(VelocityData.class, response.getVelocity().getDistinctCountry());
    assertFalse(response.getLocationSpoofing());
    assertFalse(response.getCompromisedDeviceIntegrity());
    assertEquals(0L, response.getFactoryResetTimestamp());
    assertNotNull(response.getTags());
    assertTrue(response.getTags().isEmpty());
  }

  /** Unknown fields in the response are ignored. */
  @Test
  public void getEventWithUnknownFieldTest() throws ApiException {
    transport.respondWith(200, "mocks/events/get_event_200_with_unknown_field.json");

    Event response = api.getEvent(EVENT_ID);

    assertGetEventRequest();
    assertNotNull(response);
    assertNotNull(response.getIdentification());
    assertEquals("Ibk1527CUFmcnjLwIs4A9", response.getIdentification().getVisitorId());
  }

  @Test
  public void getEventEvaluateRulesetTest() throws ApiException {
    transport.respondWith(200, "mocks/events/get_event_ruleset_200.json");

    Event response = api.getEvent(EVENT_ID);

    assertGetEventRequest();
    assertNotNull(response);
    assertNotNull(response.getRuleAction());
    assertInstanceOf(EventRuleActionBlock.class, response.getRuleAction());

    EventRuleActionBlock ruleAction = (EventRuleActionBlock) response.getRuleAction();
    assertEquals(RuleActionType.BLOCK, ruleAction.getType());
    assertEquals(403, ruleAction.getStatusCode());
    assertEquals("{\"title\":\"Forbidden\"}", ruleAction.getBody());
    assertEquals("rs_b1k1blhqpOX3kU", ruleAction.getRulesetId());
    assertEquals("r_uE0af8497PFAOD", ruleAction.getRuleId());
    assertEquals("bot in [\"bad\"] || incognito", ruleAction.getRuleExpression());
    assertNotNull(ruleAction.getHeaders());
    assertEquals(1, ruleAction.getHeaders().size());
    assertEquals("Content-Type", ruleAction.getHeaders().get(0).getName());
    assertEquals("application/json", ruleAction.getHeaders().get(0).getValue());
  }

  @Test
  public void getEventRulesetNotFoundErrorTest() throws JsonProcessingException {
    transport.respondWith(400, "mocks/errors/400_ruleset_not_found.json");

    ApiException exception = assertThrows(ApiException.class, () -> api.getEvent(EVENT_ID));

    assertGetEventRequest();
    assertEquals(400, exception.getCode());
    ErrorResponse response =
        JSON.getDefault().getMapper().readValue(exception.getResponseBody(), ErrorResponse.class);
    assertEquals(ErrorCode.RULESET_NOT_FOUND, response.getError().getCode());
    assertEquals("ruleset not found", response.getError().getMessage());
  }

  @Test
  public void updateEventLinkedIdRequest() throws ApiException, JsonProcessingException {
    transport.respondWith(200);
    EventUpdate request = new EventUpdate();
    request.setLinkedId("myLinkedId");

    api.updateEvent(EVENT_ID, request);

    assertUpdateEventRequest("{\"linked_id\":\"myLinkedId\",\"tags\":{}}");
  }

  @Test
  public void updateEventTagRequest() throws ApiException, JsonProcessingException {
    transport.respondWith(200);
    Map<String, Object> tags = new HashMap<>();
    tags.put("stringKey", "value");
    tags.put("booleanPositiveKey", true);
    tags.put("booleanNegativeKey", false);
    tags.put("numberKey", 123);
    tags.put("arrayStringKey", new String[] {"value1", "value2"});
    tags.put("arrayIntKey", new int[] {1, 2, 7});
    tags.put("arrayEmptyKey", new int[] {});
    tags.put(
        "mapKey",
        new HashMap<String, Object>() {
          {
            put("key1", "value1");
            put("key2", 2);
          }
        });
    EventUpdate request = new EventUpdate();
    request.setTags(tags);

    api.updateEvent(EVENT_ID, request);

    assertUpdateEventRequest(
        "{\"tags\":{\"stringKey\":\"value\",\"booleanPositiveKey\":true,\"booleanNegativeKey\":false,"
            + "\"numberKey\":123,\"arrayStringKey\":[\"value1\",\"value2\"],\"arrayIntKey\":[1,2,7],"
            + "\"arrayEmptyKey\":[],\"mapKey\":{\"key1\":\"value1\",\"key2\":2}}}");
  }

  @Test
  public void updateEventSuspectPositiveRequest() throws ApiException, JsonProcessingException {
    transport.respondWith(200);
    EventUpdate request = new EventUpdate();
    request.setSuspect(true);

    api.updateEvent(EVENT_ID, request);

    assertUpdateEventRequest("{\"tags\":{},\"suspect\":true}");
  }

  @Test
  public void updateEventSuspectNegativeRequest() throws ApiException, JsonProcessingException {
    transport.respondWith(200);
    EventUpdate request = new EventUpdate();
    request.setSuspect(false);

    api.updateEvent(EVENT_ID, request);

    assertUpdateEventRequest("{\"tags\":{},\"suspect\":false}");
  }

  @Test
  public void updateMultipleFieldsEventRequest() throws ApiException, JsonProcessingException {
    transport.respondWith(200);
    Map<String, Object> tags = new HashMap<>();
    tags.put("stringKey", "value");
    tags.put("booleanKey", true);
    tags.put("numberKey", 123);
    tags.put("arrayStringKey", new String[] {"value1", "value2"});
    EventUpdate request = new EventUpdate();
    request.setLinkedId("myLinkedId");
    request.setTags(tags);
    request.setSuspect(true);

    api.updateEvent(EVENT_ID, request);

    assertUpdateEventRequest(
        "{\"linked_id\":\"myLinkedId\",\"suspect\":true,\"tags\":{\"stringKey\":\"value\","
            + "\"booleanKey\":true,\"numberKey\":123,\"arrayStringKey\":[\"value1\",\"value2\"]}}");
  }
}
