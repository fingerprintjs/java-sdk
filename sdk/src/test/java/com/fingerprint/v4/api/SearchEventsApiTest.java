package com.fingerprint.v4.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fingerprint.v4.model.BotInfoCategory;
import com.fingerprint.v4.model.BotInfoConfidence;
import com.fingerprint.v4.model.BotInfoIdentity;
import com.fingerprint.v4.model.ErrorCode;
import com.fingerprint.v4.model.ErrorResponse;
import com.fingerprint.v4.model.Event;
import com.fingerprint.v4.model.EventSearch;
import com.fingerprint.v4.model.SearchEventsBot;
import com.fingerprint.v4.model.SearchEventsBotInfo;
import com.fingerprint.v4.model.SearchEventsIncrementalIdentificationStatus;
import com.fingerprint.v4.model.SearchEventsSdkPlatform;
import com.fingerprint.v4.model.SearchEventsSource;
import com.fingerprint.v4.model.SearchEventsVpnConfidence;
import com.fingerprint.v4.model.VelocityData;
import com.fingerprint.v4.sdk.ApiException;
import com.fingerprint.v4.sdk.JSON;
import com.fingerprint.v4.sdk.MockTransport;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests for GET /events. */
public class SearchEventsApiTest {
  private static final String VISITOR_ID = "AcxioeQKffpXF8iGQK3P";
  private static final String SEARCH_RESPONSE = "mocks/events/search/get_event_search_200.json";

  private MockTransport transport;
  private FingerprintApi api;

  @BeforeEach
  public void before() {
    transport = new MockTransport();
    api = new FingerprintApi(transport.getApiClient());
  }

  private void assertSearchRequest(Map<String, List<String>> expectedQueryParams) {
    MockTransport.Request request = transport.getOnlyRequest();
    assertEquals("GET", request.getMethod());
    assertEquals("https://api.fpjs.io/v4/events", request.getUrl());
    assertEquals(expectedQueryParams, request.getQueryParams());
    assertFalse(request.hasBody());
  }

  private static List<String> toStrings(List<?> values) {
    return values.stream().map(Object::toString).collect(Collectors.toList());
  }

  @Test
  public void searchEventsMinimumParamsTest() throws ApiException {
    transport.respondWith(200, SEARCH_RESPONSE);

    EventSearch response =
        api.searchEvents(new FingerprintApi.SearchEventsOptionalParams().setLimit(1));

    assertSearchRequest(Map.of("limit", List.of("1")));
    List<Event> events = response.getEvents();

    assertEquals(1, events.size());
    Event event = events.get(0);

    assertNotNull(event);
    assertNotNull(event.getIdentification());
    assertEquals("Ibk1527CUFmcnjLwIs4A9", event.getIdentification().getVisitorId());

    assertFalse(event.getClonedApp());
    assertFalse(event.getEmulator());
    assertFalse(event.getFrida());
    assertFalse(event.getJailbroken());
    assertFalse(event.getIpBlocklist().getAttackSource());
    assertFalse(event.getIpBlocklist().getTorNode());
    assertTrue(event.getProxy());
    assertFalse(event.getTampering());
    assertFalse(event.getVpn());
    assertFalse(event.getVirtualMachine());
    assertInstanceOf(VelocityData.class, event.getVelocity().getDistinctVisitorIdByLinkedId());
    assertFalse(event.getLocationSpoofing());
    assertFalse(event.getCompromisedDeviceIntegrity());
    assertEquals(0L, event.getFactoryResetTimestamp());
  }

  @Test
  public void searchEventsMaximumParamsTest() throws ApiException {
    final int LIMIT = 1;
    final String PAGINATION_KEY = "1741187431959";
    final SearchEventsBot BOT = SearchEventsBot.GOOD;
    final SearchEventsBotInfo BOT_INFO = SearchEventsBotInfo.ALL;
    final List<BotInfoCategory> BOT_INFO_CATEGORY =
        Arrays.asList(BotInfoCategory.AI_AGENT, BotInfoCategory.AI_ASSISTANT);
    final List<BotInfoIdentity> BOT_INFO_IDENTITY = Arrays.asList(BotInfoIdentity.SPOOFED);
    final List<BotInfoConfidence> BOT_INFO_CONFIDENCE =
        Arrays.asList(BotInfoConfidence.HIGH, BotInfoConfidence.MEDIUM, BotInfoConfidence.LOW);
    final List<String> BOT_INFO_PROVIDER = Arrays.asList("Provider 1", "Provider 2");
    final List<String> BOT_INFO_NAME = Arrays.asList("Bot 1");
    final String IP_ADDRESS = "192.168.0.1/32";
    final String ASN = "testAsn";
    final String LINKED_ID = "some_id";
    final String URL = "https://example.com/page";
    final String BUNDLE_ID = "com.example.bundleId";
    final String PACKAGE_NAME = "com.example";
    final String ORIGIN = "https://example.com";
    final Long START = 1582299576511L;
    final Long END = 1582299576513L;
    final Boolean REVERSE = true;
    final Boolean SUSPECT = false;
    final Boolean ANTI_DETECT_BROWSER = true;
    final Boolean CLONED_APP = true;
    final Boolean FACTORY_RESET = true;
    final Boolean FRIDA = true;
    final Boolean JAILBROKEN = true;
    final Float MIN_SUSPECT_SCORE = 0.5f;
    final Boolean PRIVACY_SETTINGS = true;
    final Boolean ROOT_APPS = true;
    final Boolean TAMPERING = true;
    final Boolean VIRTUAL_MACHINE = true;
    final Boolean VPN = true;
    final SearchEventsVpnConfidence VPN_CONFIDENCE = SearchEventsVpnConfidence.MEDIUM;
    final Boolean EMULATOR = true;
    final Boolean INCOGNITO = true;
    final Boolean DEVELOPER_TOOLS = true;
    final Boolean LOCATION_SPOOFING = true;
    final Boolean MITM_ATTACK = true;
    final Boolean PROXY = true;
    final String SDK_VERSION = "testSdkVersion";
    final SearchEventsSdkPlatform SDK_PLATFORM = SearchEventsSdkPlatform.JS;
    final List<String> ENVIRONMENT = new ArrayList<String>();
    ENVIRONMENT.add("env1");
    ENVIRONMENT.add("env2");
    final String PROXIMITY_ID = "testProximityId";
    final Long TOTAL_HITS = 10L;
    final Boolean TOR_NODE = true;
    final String HIGH_RECALL_ID = "testHighRecallId";
    final SearchEventsIncrementalIdentificationStatus INCREMENTAL_IDENTIFICATION_STATUS =
        SearchEventsIncrementalIdentificationStatus.PARTIALLY_COMPLETED;
    final Boolean SIMULATOR = true;
    final Boolean ACTIVE_CALL = true;
    final List<SearchEventsSource> SOURCE = Arrays.asList(SearchEventsSource.EDGE);
    final Boolean COMPROMISED_DEVICE_INTEGRITY = true;

    Map<String, List<String>> expectedQueryParams = new HashMap<>();
    expectedQueryParams.put("limit", List.of(String.valueOf(LIMIT)));
    expectedQueryParams.put("pagination_key", List.of(PAGINATION_KEY));
    expectedQueryParams.put("visitor_id", List.of(VISITOR_ID));
    expectedQueryParams.put("bot", List.of(String.valueOf(BOT)));
    expectedQueryParams.put("bot_info", List.of(String.valueOf(BOT_INFO)));
    expectedQueryParams.put("ip_address", List.of(IP_ADDRESS));
    expectedQueryParams.put("asn", List.of(ASN));
    expectedQueryParams.put("linked_id", List.of(LINKED_ID));
    expectedQueryParams.put("url", List.of(URL));
    expectedQueryParams.put("bundle_id", List.of(BUNDLE_ID));
    expectedQueryParams.put("package_name", List.of(PACKAGE_NAME));
    expectedQueryParams.put("origin", List.of(ORIGIN));
    expectedQueryParams.put("start", List.of(START.toString()));
    expectedQueryParams.put("end", List.of(END.toString()));
    expectedQueryParams.put("reverse", List.of(String.valueOf(REVERSE)));
    expectedQueryParams.put("suspect", List.of(String.valueOf(SUSPECT)));
    expectedQueryParams.put("anti_detect_browser", List.of(String.valueOf(ANTI_DETECT_BROWSER)));
    expectedQueryParams.put("cloned_app", List.of(String.valueOf(CLONED_APP)));
    expectedQueryParams.put("factory_reset", List.of(String.valueOf(FACTORY_RESET)));
    expectedQueryParams.put("frida", List.of(String.valueOf(FRIDA)));
    expectedQueryParams.put("jailbroken", List.of(String.valueOf(JAILBROKEN)));
    expectedQueryParams.put("min_suspect_score", List.of(MIN_SUSPECT_SCORE.toString()));
    expectedQueryParams.put("privacy_settings", List.of(String.valueOf(PRIVACY_SETTINGS)));
    expectedQueryParams.put("root_apps", List.of(String.valueOf(ROOT_APPS)));
    expectedQueryParams.put("tampering", List.of(String.valueOf(TAMPERING)));
    expectedQueryParams.put("virtual_machine", List.of(String.valueOf(VIRTUAL_MACHINE)));
    expectedQueryParams.put("vpn", List.of(String.valueOf(VPN)));
    expectedQueryParams.put("vpn_confidence", List.of(String.valueOf(VPN_CONFIDENCE)));
    expectedQueryParams.put("emulator", List.of(String.valueOf(EMULATOR)));
    expectedQueryParams.put("incognito", List.of(String.valueOf(INCOGNITO)));
    expectedQueryParams.put("developer_tools", List.of(String.valueOf(DEVELOPER_TOOLS)));
    expectedQueryParams.put("location_spoofing", List.of(String.valueOf(LOCATION_SPOOFING)));
    expectedQueryParams.put("mitm_attack", List.of(String.valueOf(MITM_ATTACK)));
    expectedQueryParams.put("proxy", List.of(String.valueOf(PROXY)));
    expectedQueryParams.put("sdk_version", List.of(SDK_VERSION));
    expectedQueryParams.put("sdk_platform", List.of(String.valueOf(SDK_PLATFORM)));
    expectedQueryParams.put("proximity_id", List.of(PROXIMITY_ID));
    expectedQueryParams.put("total_hits", List.of(String.valueOf(TOTAL_HITS)));
    expectedQueryParams.put("tor_node", List.of(String.valueOf(TOR_NODE)));
    expectedQueryParams.put("high_recall_id", List.of(String.valueOf(HIGH_RECALL_ID)));
    expectedQueryParams.put(
        "incremental_identification_status",
        List.of(String.valueOf(INCREMENTAL_IDENTIFICATION_STATUS)));
    expectedQueryParams.put("simulator", List.of(String.valueOf(SIMULATOR)));
    expectedQueryParams.put("active_call", List.of(String.valueOf(ACTIVE_CALL)));
    expectedQueryParams.put(
        "compromised_device_integrity", List.of(String.valueOf(COMPROMISED_DEVICE_INTEGRITY)));
    expectedQueryParams.put("environment", toStrings(ENVIRONMENT));
    expectedQueryParams.put("bot_info_category", toStrings(BOT_INFO_CATEGORY));
    expectedQueryParams.put("bot_info_identity", toStrings(BOT_INFO_IDENTITY));
    expectedQueryParams.put("bot_info_confidence", toStrings(BOT_INFO_CONFIDENCE));
    expectedQueryParams.put("bot_info_provider", toStrings(BOT_INFO_PROVIDER));
    expectedQueryParams.put("bot_info_name", toStrings(BOT_INFO_NAME));
    expectedQueryParams.put("source", toStrings(SOURCE));

    transport.respondWith(200, SEARCH_RESPONSE);

    EventSearch response =
        api.searchEvents(
            new FingerprintApi.SearchEventsOptionalParams()
                .setLimit(LIMIT)
                .setPaginationKey(PAGINATION_KEY)
                .setVisitorId(VISITOR_ID)
                .setBot(BOT)
                .setBotInfo(BOT_INFO)
                .setBotInfoCategory(BOT_INFO_CATEGORY)
                .setBotInfoIdentity(BOT_INFO_IDENTITY)
                .setBotInfoConfidence(BOT_INFO_CONFIDENCE)
                .setBotInfoProvider(BOT_INFO_PROVIDER)
                .setBotInfoName(BOT_INFO_NAME)
                .setIpAddress(IP_ADDRESS)
                .setAsn(ASN)
                .setLinkedId(LINKED_ID)
                .setUrl(URL)
                .setBundleId(BUNDLE_ID)
                .setPackageName(PACKAGE_NAME)
                .setOrigin(ORIGIN)
                .setStart(START)
                .setEnd(END)
                .setReverse(REVERSE)
                .setSuspect(SUSPECT)
                .setVpn(VPN)
                .setVirtualMachine(VIRTUAL_MACHINE)
                .setTampering(TAMPERING)
                .setAntiDetectBrowser(ANTI_DETECT_BROWSER)
                .setIncognito(INCOGNITO)
                .setPrivacySettings(PRIVACY_SETTINGS)
                .setJailbroken(JAILBROKEN)
                .setFrida(FRIDA)
                .setFactoryReset(FACTORY_RESET)
                .setClonedApp(CLONED_APP)
                .setEmulator(EMULATOR)
                .setRootApps(ROOT_APPS)
                .setVpnConfidence(VPN_CONFIDENCE)
                .setMinSuspectScore(MIN_SUSPECT_SCORE)
                .setDeveloperTools(DEVELOPER_TOOLS)
                .setLocationSpoofing(LOCATION_SPOOFING)
                .setMitmAttack(MITM_ATTACK)
                .setProxy(PROXY)
                .setSdkVersion(SDK_VERSION)
                .setSdkPlatform(SDK_PLATFORM)
                .setEnvironment(ENVIRONMENT)
                .setProximityId(PROXIMITY_ID)
                .setTotalHits(TOTAL_HITS)
                .setTorNode(TOR_NODE)
                .setHighRecallId(HIGH_RECALL_ID)
                .setIncrementalIdentificationStatus(INCREMENTAL_IDENTIFICATION_STATUS)
                .setSimulator(SIMULATOR)
                .setActiveCall(ACTIVE_CALL)
                .setSource(SOURCE)
                .setCompromisedDeviceIntegrity(COMPROMISED_DEVICE_INTEGRITY));

    assertSearchRequest(expectedQueryParams);
    List<Event> events = response.getEvents();
    assertEquals(1, events.size());
  }

  /** The epoch and date-time setters share a query parameter, and the last one set wins. */
  @Test
  public void searchEventsStartEndAliasTest() throws ApiException {
    final OffsetDateTime start = OffsetDateTime.now().minus(1, ChronoUnit.DAYS);
    final OffsetDateTime end = OffsetDateTime.now().minus(1, ChronoUnit.HOURS);
    transport.respondWith(200, SEARCH_RESPONSE);

    FingerprintApi.SearchEventsOptionalParams searchParams =
        new FingerprintApi.SearchEventsOptionalParams();
    searchParams.setStart(start.toInstant().toEpochMilli());
    searchParams.setStartDateTime(start);
    searchParams.setEndDateTime(end);
    searchParams.setEnd(end.toInstant().toEpochMilli());
    api.searchEvents(searchParams);

    assertSearchRequest(
        Map.of(
            "start", List.of(start.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
            "end", List.of(String.valueOf(end.toInstant().toEpochMilli()))));
  }

  @Test
  public void searchEvents400ErrorTest() throws JsonProcessingException {
    transport.respondWith(400, "mocks/errors/400_ip_address_invalid.json");

    ApiException exception = assertThrows(ApiException.class, () -> api.searchEvents(null));

    assertSearchRequest(Map.of());
    assertEquals(400, exception.getCode());
    ErrorResponse response =
        JSON.getDefault().getMapper().readValue(exception.getResponseBody(), ErrorResponse.class);
    assertEquals(ErrorCode.REQUEST_CANNOT_BE_PARSED, response.getError().getCode());
    assertEquals("invalid ip address", response.getError().getMessage());
  }

  @Test
  public void searchEvents403ErrorTest() throws JsonProcessingException {
    transport.respondWith(403, "mocks/errors/403_feature_not_enabled.json");

    ApiException exception =
        assertThrows(
            ApiException.class,
            () -> api.searchEvents(new FingerprintApi.SearchEventsOptionalParams()));

    assertSearchRequest(Map.of());
    assertEquals(403, exception.getCode());
    ErrorResponse response =
        JSON.getDefault().getMapper().readValue(exception.getResponseBody(), ErrorResponse.class);
    assertEquals(ErrorCode.FEATURE_NOT_ENABLED, response.getError().getCode());
    assertEquals("feature not enabled", response.getError().getMessage());
  }
}
