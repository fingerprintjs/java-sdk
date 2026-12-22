# Fingerprint Pro Server Java SDK

## 8.11.0

### Minor Changes

- Add `FingerprintApi.create(apiKey[, region])` and `Configuration.createApiClient(apiKey[, region])`, which build a new `ApiClient` instead of using the shared default one. The `FingerprintApi()`, `FingerprintApi(apiKey)` and `FingerprintApi(apiKey, region)` constructors, `Configuration.getDefaultApiClient(...)` and `Configuration.setDefaultApiClient` are deprecated because they share one client across the whole process. Their behavior is unchanged. ([30415f7](https://github.com/fingerprintjs/java-sdk/commit/30415f7f96a02b4500cd6bdc43c9f5a57d5b2efe))
- **events**: Add `ruleset_updated_at` to `EventRuleAction` ([d607fb6](https://github.com/fingerprintjs/java-sdk/commit/d607fb639340a1ce555d031d2c810f84d3cbbb3e))
- **labels**: Add `POST /labels/bulk` and `POST /labels/upload` for async Fraud Label submissions, and `GET /label-submissions` / `GET /label-submissions/{source_id}` for tracking submission status ([d607fb6](https://github.com/fingerprintjs/java-sdk/commit/d607fb639340a1ce555d031d2c810f84d3cbbb3e))
- **labels**: Add `POST /labels` endpoint (`submitEventFraudLabels`) for submitting confirmed fraud outcomes on events ([d607fb6](https://github.com/fingerprintjs/java-sdk/commit/d607fb639340a1ce555d031d2c810f84d3cbbb3e))
- **events**: Add `category`, `version`, and `threshold` fields to `Labels` smart signal items ([d607fb6](https://github.com/fingerprintjs/java-sdk/commit/d607fb639340a1ce555d031d2c810f84d3cbbb3e))
- **events**: Add `vpn_origin_country_confidence` to `Event` (browser events only) ([d607fb6](https://github.com/fingerprintjs/java-sdk/commit/d607fb639340a1ce555d031d2c810f84d3cbbb3e))

### Patch Changes

- **sealed**: Unseal errors no longer include decryption key. `UnsealException` identifies the failed key by its index in `decryptionKeyIndex` and `decryptionKeyDescription`, and `DecryptionKey.toString()` shows only the algorithm. The `UnsealException(String, Throwable, DecryptionKey)` constructor is deprecated. ([6175a7c](https://github.com/fingerprintjs/java-sdk/commit/6175a7c946337a2bade87e3822bca79347fa17be))
- **webhook**: `WebhookValidation.isSignatureValid` computes the body HMAC at most once per call, skips malformed signature entries, and compares signatures in constant time. An empty or `null` secret now throws `IllegalArgumentException` before any signature is checked. ([4b30385](https://github.com/fingerprintjs/java-sdk/commit/4b303856a1b953e441e069cff599320fa4ec3cf0))

## 8.11.0-rc.0

### Minor Changes

- Add `FingerprintApi.create(apiKey[, region])` and `Configuration.createApiClient(apiKey[, region])`, which build a new `ApiClient` instead of using the shared default one. The `FingerprintApi()`, `FingerprintApi(apiKey)` and `FingerprintApi(apiKey, region)` constructors, `Configuration.getDefaultApiClient(...)` and `Configuration.setDefaultApiClient` are deprecated because they share one client across the whole process. Their behavior is unchanged. ([30415f7](https://github.com/fingerprintjs/java-sdk/commit/30415f7f96a02b4500cd6bdc43c9f5a57d5b2efe))
- **events**: Add `ruleset_updated_at` to `EventRuleAction` ([d607fb6](https://github.com/fingerprintjs/java-sdk/commit/d607fb639340a1ce555d031d2c810f84d3cbbb3e))
- **labels**: Add `POST /labels/bulk` and `POST /labels/upload` for async Fraud Label submissions, and `GET /label-submissions` / `GET /label-submissions/{source_id}` for tracking submission status ([d607fb6](https://github.com/fingerprintjs/java-sdk/commit/d607fb639340a1ce555d031d2c810f84d3cbbb3e))
- **labels**: Add `POST /labels` endpoint (`submitEventFraudLabels`) for submitting confirmed fraud outcomes on events ([d607fb6](https://github.com/fingerprintjs/java-sdk/commit/d607fb639340a1ce555d031d2c810f84d3cbbb3e))
- **events**: Add `category`, `version`, and `threshold` fields to `Labels` smart signal items ([d607fb6](https://github.com/fingerprintjs/java-sdk/commit/d607fb639340a1ce555d031d2c810f84d3cbbb3e))
- **events**: Add `vpn_origin_country_confidence` to `Event` (browser events only) ([d607fb6](https://github.com/fingerprintjs/java-sdk/commit/d607fb639340a1ce555d031d2c810f84d3cbbb3e))

### Patch Changes

- **sealed**: Unseal errors no longer include decryption key. `UnsealException` identifies the failed key by its index in `decryptionKeyIndex` and `decryptionKeyDescription`, and `DecryptionKey.toString()` shows only the algorithm. The `UnsealException(String, Throwable, DecryptionKey)` constructor is deprecated. ([6175a7c](https://github.com/fingerprintjs/java-sdk/commit/6175a7c946337a2bade87e3822bca79347fa17be))
- **webhook**: `WebhookValidation.isSignatureValid` computes the body HMAC at most once per call, skips malformed signature entries, and compares signatures in constant time. An empty or `null` secret now throws `IllegalArgumentException` before any signature is checked. ([4b30385](https://github.com/fingerprintjs/java-sdk/commit/4b303856a1b953e441e069cff599320fa4ec3cf0))

## 8.10.0

### Minor Changes

- **events-search**: Add `compromised_device_integrity` filter parameter ([ce6529c](https://github.com/fingerprintjs/java-sdk/commit/ce6529c2875cc10b1c558eafde719a97b4dd666e))
- **events**: Add `compromised_device_integrity` to `Event` ([7cd6966](https://github.com/fingerprintjs/java-sdk/commit/7cd69663cc0809e876d4bc6811687179982cb258))

## 8.10.0-rc.0

### Minor Changes

- **events-search**: Add `compromised_device_integrity` filter parameter ([ce6529c](https://github.com/fingerprintjs/java-sdk/commit/ce6529c2875cc10b1c558eafde719a97b4dd666e))
- **events**: Add `compromised_device_integrity` to `Event` ([7cd6966](https://github.com/fingerprintjs/java-sdk/commit/7cd69663cc0809e876d4bc6811687179982cb258))

## 8.9.0

### Minor Changes

- **events-search**: The `504` response for the Events Search endpoint is deprecated and will no longer be generated by the Server API. ([e47d042](https://github.com/fingerprintjs/java-sdk/commit/e47d042cf2026f5cc8193412aea39f9bf122a262))
- **events**: The `504` response for the Get Event endpoint is deprecated and will no longer be generated by the Server API. ([e47d042](https://github.com/fingerprintjs/java-sdk/commit/e47d042cf2026f5cc8193412aea39f9bf122a262))
- **events-search**: Add `503` Service Temporarily Unavailable response to the Events Search endpoint ([e47d042](https://github.com/fingerprintjs/java-sdk/commit/e47d042cf2026f5cc8193412aea39f9bf122a262))
- **events**: Add `503` Service Temporarily Unavailable response to the Get Event endpoint ([e47d042](https://github.com/fingerprintjs/java-sdk/commit/e47d042cf2026f5cc8193412aea39f9bf122a262))

## 8.9.0-rc.0

### Minor Changes

- **events-search**: The `504` response for the Events Search endpoint is deprecated and will no longer be generated by the Server API. ([e47d042](https://github.com/fingerprintjs/java-sdk/commit/e47d042cf2026f5cc8193412aea39f9bf122a262))
- **events**: The `504` response for the Get Event endpoint is deprecated and will no longer be generated by the Server API. ([e47d042](https://github.com/fingerprintjs/java-sdk/commit/e47d042cf2026f5cc8193412aea39f9bf122a262))
- **events-search**: Add `503` Service Temporarily Unavailable response to the Events Search endpoint ([e47d042](https://github.com/fingerprintjs/java-sdk/commit/e47d042cf2026f5cc8193412aea39f9bf122a262))
- **events**: Add `503` Service Temporarily Unavailable response to the Get Event endpoint ([e47d042](https://github.com/fingerprintjs/java-sdk/commit/e47d042cf2026f5cc8193412aea39f9bf122a262))

## 8.8.0

### Minor Changes

- **events**: Add `device_details` smart signal to `Event` ([8cd8c32](https://github.com/fingerprintjs/java-sdk/commit/8cd8c32e8c17127ef2aa8e0ea319ac28f184a344))

### Patch Changes

- **events**: Fix descriptions to use ID rather than Id. Clarify descriptions for Labels. ([8cd8c32](https://github.com/fingerprintjs/java-sdk/commit/8cd8c32e8c17127ef2aa8e0ea319ac28f184a344))

## 8.7.1

### Patch Changes

- **sdk**: `getEvent`, `updateEvent`, and `deleteVisitorData` now validate their ID path parameter and throw an `ApiException` without sending a request when the value is not a valid identifier. ([964e73b](https://github.com/fingerprintjs/java-sdk/commit/964e73bb1973967f7ea199b4fd76d496b87a1c3f))

## 8.7.0

### Minor Changes

- **events-search**: Add `active_call` filter parameter ([6db3a98](https://github.com/fingerprintjs/java-sdk/commit/6db3a9849f3a491a6bf6863c33255cc9c77ba0f8))
- Add `keyboard_layout_name` to `RawDeviceAttributes` ([6db3a98](https://github.com/fingerprintjs/java-sdk/commit/6db3a9849f3a491a6bf6863c33255cc9c77ba0f8))

## 8.6.0

### Minor Changes

- Add `source` field to `Event` to identify how the event was generated (`device` or `edge`) ([519a3bb](https://github.com/fingerprintjs/java-sdk/commit/519a3bb836d80b24a7bf1b8d455d31c3a49c9a54))

## 8.5.0

### Minor Changes

- **events**: Add `active_call` smart signal to `Event` ([7db9079](https://github.com/fingerprintjs/java-sdk/commit/7db9079cff3fb825ecd06f70fecbfd2c491f4421))
- **sdk**: Add `ApiException.getErrorEntity()`, which automatically deserializes error response bodies into their typed model (e.g. `ErrorResponse`) when available. ([1eea89d](https://github.com/fingerprintjs/java-sdk/commit/1eea89dc8f2ce20a0e9249de0d138bf715c5807b))
- **events**: Add `keyboard_layout_hash` to `RawDeviceAttributes` ([7db9079](https://github.com/fingerprintjs/java-sdk/commit/7db9079cff3fb825ecd06f70fecbfd2c491f4421))
- **events**: Add `battery_charging` field to `RawDeviceAttributes` ([7db9079](https://github.com/fingerprintjs/java-sdk/commit/7db9079cff3fb825ecd06f70fecbfd2c491f4421))

### Patch Changes

- **dependencies**: Bump Jersey, Jackson, and jakarta-annotation-api to their latest compatible versions ([40f7ee3](https://github.com/fingerprintjs/java-sdk/commit/40f7ee38c3780f58dbcc849e1a043dcf10c877cb))

## 8.4.0

### Minor Changes

- **events**: Add `device`, `os`, and `os_version` to `Event` ([ef17f19](https://github.com/fingerprintjs/java-sdk/commit/ef17f19e7badc984004d82857935c0daf42b28a3))
- **events-search**: Add `source` query parameter to filter events by `edge` (Automation Intelligence) source ([ef17f19](https://github.com/fingerprintjs/java-sdk/commit/ef17f19e7badc984004d82857935c0daf42b28a3))
- **events**: Add `battery_level` and `battery_low_power_mode` to `RawDeviceAttributes` ([ef17f19](https://github.com/fingerprintjs/java-sdk/commit/ef17f19e7badc984004d82857935c0daf42b28a3))
- **events**: Add `ml_prediction` to `vpn_methods` ([ef17f19](https://github.com/fingerprintjs/java-sdk/commit/ef17f19e7badc984004d82857935c0daf42b28a3))
- **events**: Add `vpn_ml_score` to `Event` ([ef17f19](https://github.com/fingerprintjs/java-sdk/commit/ef17f19e7badc984004d82857935c0daf42b28a3))
- **events-search**: Document 404 response for `searchEvents` operation ([ef17f19](https://github.com/fingerprintjs/java-sdk/commit/ef17f19e7badc984004d82857935c0daf42b28a3))

## 8.3.0

### Minor Changes

- **events-search**: Add `start_date_time` and `end_date_time` RFC3339 timestamp filters ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events**: Add `labels` to `Event` ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events-search**: Add `bot_info` filter parameters ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events-search**: Add `unknown` value to `BotInfoCategory` ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))

### Patch Changes

- **events**: Clarify availability of proxy and VM ML score signals ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events**: Clarify semantics of `incremental_identification_status` ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **visitors**: Clarify rate limits for `deleteVisitorData` operation ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events-search**: Clarify availability of `rare_device` and `rare_device_percentile_bucket` query parameters ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events-search**: Fix `pagination_key` example ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))

## 8.3.0-rc.1

### Patch Changes

- **events**: Require `label` on smart signal `Labels` items ([2ec212c](https://github.com/fingerprintjs/java-sdk/commit/2ec212cffc5b80576184ac303d41456ce95acccc))

## 8.3.0-rc.0

### Minor Changes

- **events-search**: Add `start_date_time` and `end_date_time` RFC3339 timestamp filters ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events**: Add Android platform support to `developer_tools` smart signal ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events**: Add `labels` to `Event` ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events**: Add iOS platform support to `developer_tools` ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events-search**: Add `bot_info` filter parameters ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events-search**: Add `unknown` value to `BotInfoCategory` ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))

### Patch Changes

- **events**: Clarify availability of proxy and VM ML score signals ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events**: Clarify semantics of `incremental_identification_status` ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **visitors**: Clarify rate limits for `deleteVisitorData` operation ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events-search**: Clarify availability of `rare_device` and `rare_device_percentile_bucket` query parameters ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))
- **events-search**: Fix `pagination_key` example ([c8a8d0d](https://github.com/fingerprintjs/java-sdk/commit/c8a8d0d76a6d6f5578eef7ad913b4a58bb937eee))

## 8.2.0

### Minor Changes

- **events**: Add Device Rarity Smart Signal ([9f1b855](https://github.com/fingerprintjs/java-sdk/commit/9f1b8551f0e7c2fead793aabc60f821ff1070089))
- **events**: Add `proxy_ml_score` to `Event` ([9f1b855](https://github.com/fingerprintjs/java-sdk/commit/9f1b8551f0e7c2fead793aabc60f821ff1070089))
- **events**: Add `font_hash` and `timezone_offset` fields for the `RawDeviceAttributes` ([9f1b855](https://github.com/fingerprintjs/java-sdk/commit/9f1b8551f0e7c2fead793aabc60f821ff1070089))
- **events**: Enable `raw_device_attributes` for Android devices. Only `device_manufacturer` and `device_model` are currently supported for Android devices. ([9f1b855](https://github.com/fingerprintjs/java-sdk/commit/9f1b8551f0e7c2fead793aabc60f821ff1070089))
- **events**: Enable `raw_device_attributes` for iOS devices. Only `device_manufacturer`, `device_model`, `hardware_concurrency`, `languages`, and `screen_resolution` are currently supported for iOS devices. ([9f1b855](https://github.com/fingerprintjs/java-sdk/commit/9f1b8551f0e7c2fead793aabc60f821ff1070089))
- **events**: Add `request_read_timeout` error code ([9f1b855](https://github.com/fingerprintjs/java-sdk/commit/9f1b8551f0e7c2fead793aabc60f821ff1070089))

## 8.1.0

### Minor Changes

- Add `Simulator` signal for iOS platform ([beaaea4](https://github.com/fingerprintjs/java-sdk/commit/beaaea410ed04f527b606d9b7074e1908b814ae4))
- Add `VirtualMachineMlScore` field for `VirtualMachine` signal ([beaaea4](https://github.com/fingerprintjs/java-sdk/commit/beaaea410ed04f527b606d9b7074e1908b814ae4))
- Add `highRecallId` and `simulator` filters for the `SearchEvents` method ([beaaea4](https://github.com/fingerprintjs/java-sdk/commit/beaaea410ed04f527b606d9b7074e1908b814ae4))
- Add `TamperingConfidence` and `TamperingMlScore` fields for `Tampering` smart signal ([beaaea4](https://github.com/fingerprintjs/java-sdk/commit/beaaea410ed04f527b606d9b7074e1908b814ae4))

### Patch Changes

- Remove `REQUEST_NOT_FOUND` value from the `ErrorCode` enum ([beaaea4](https://github.com/fingerprintjs/java-sdk/commit/beaaea410ed04f527b606d9b7074e1908b814ae4))

## 8.0.0

### Major Changes

- Migrate the Java SDK to Server API v4 and release `8.0.0`.

  ### Breaking changes

  - Upgraded from Server API v3 to [v4](https://docs.fingerprint.com/reference/server-api-v4). ([61db26f](https://github.com/fingerprintjs/java-sdk/commit/61db26fb232a5f446751470790876419ea7ff7fa))
  - Changed the root package from `com.fingerprint` to `com.fingerprint.v4`. ([2e3708a](https://github.com/fingerprintjs/java-sdk/commit/2e3708a1c7a34fc40ff3899f7cbc259f47d72854))
  - Removed the `GetVisits` and `GetRelatedVisitors` operations. ([61db26f](https://github.com/fingerprintjs/java-sdk/commit/61db26fb232a5f446751470790876419ea7ff7fa))
  - Updated the `GetEvent` and `SearchEvents` models to use a more concise shape and clearer names. ([61db26f](https://github.com/fingerprintjs/java-sdk/commit/61db26fb232a5f446751470790876419ea7ff7fa))

  ### Improvements

  - Use the Apache HTTP client connector by default to support the PATCH HTTP method. ([1b1f4ac](https://github.com/fingerprintjs/java-sdk/commit/1b1f4acf4e2672cd45372dac926bbafaaa0bb110))
  - Improved JitPack compatibility by updating the build environment handling. ([c9f6c5c](https://github.com/fingerprintjs/java-sdk/commit/c9f6c5c0f590d9e2c49808af4f6337fa1773ffb1))
  - Made the JitPack environment variable check case-insensitive. ([7d4be97](https://github.com/fingerprintjs/java-sdk/commit/7d4be977acca3803e9d6e62fc088caf1a7c4779a))

  For migration steps, see the [Java SDK v8 migration guide](https://docs.fingerprint.com/reference/java-server-sdk#migration-guide-for-java-sdk-v8-0-0). ([0be1870](https://github.com/fingerprintjs/java-sdk/commit/0be1870b7876370ac0d69d3eb263c7d8eb07e7fe))

## 8.0.0-rc.3

### Patch Changes

- fix jitpack env var check to ignore case ([d1369c5](https://github.com/fingerprintjs/java-sdk/commit/d1369c5c4bf79b2fd9faf99e0a65ddd431a22238))

## 8.0.0-rc.2

### Patch Changes

- Update build to support jitpack build environment ([c9f6c5c](https://github.com/fingerprintjs/java-sdk/commit/c9f6c5c0f590d9e2c49808af4f6337fa1773ffb1))

## 8.0.0-rc.1

### Patch Changes

- Change root package from `com.fingerprint` to `com.fingerprint.v4` ([7ba8295](https://github.com/fingerprintjs/java-sdk/commit/7ba8295154ef5389958f8d94e3e7f8b7f60b7aa7))

## 8.0.0-rc.0

### Major Changes

- Migrate to Server API v4

  **BREAKING CHANGES**: This release contains multiple breaking changes:

  - SDK version bumped to `8.0.0`
  - Server API version upgraded from v3 to v4
  - Removed `GetVisits` and `GetRelatedVisitors` operations.
  - Improved models used by the `GetEvent` and `SearchEvents` operations to use a more concise shape and clearer names.

  See [this page in the Fingerprint documentation](https://docs.fingerprint.com/reference/java-server-sdk#migration-guide-for-java-sdk-v8-0-0) for a migration guide. ([0be1870](https://github.com/fingerprintjs/java-sdk/commit/0be1870b7876370ac0d69d3eb263c7d8eb07e7fe))

## 7.10.0

### Minor Changes

- **events-search**: Event search now supports a new set of filter parameters: `developer_tools`, `location_spoofing`, `mitm_attack`, `proxy`, `sdk_version`, `sdk_platform`, `environment` ([9f98693](https://github.com/fingerprintjs/java-sdk/commit/9f9869302ff055045d379e83b9ea624bc03f2962))
- **webhook**: Add `supplementaryIds` property to the Webhooks schema. ([9f98693](https://github.com/fingerprintjs/java-sdk/commit/9f9869302ff055045d379e83b9ea624bc03f2962))
- Add `proximity` signal that represents a fixed geographical zone in a discrete global grid within which the device is observed. ([1fc1ec6](https://github.com/fingerprintjs/java-sdk/commit/1fc1ec614c43d738392740e9210d362d06cf0122))
- Add `environmentId` property to `identification` ([9f98693](https://github.com/fingerprintjs/java-sdk/commit/9f9869302ff055045d379e83b9ea624bc03f2962))

## 7.10.0-develop.1

### Minor Changes

- Add `proximity` signal that represents a fixed geographical zone in a discrete global grid within which the device is observed. ([1fc1ec6](https://github.com/fingerprintjs/java-sdk/commit/1fc1ec614c43d738392740e9210d362d06cf0122))

## 7.10.0-develop.0

### Minor Changes

- **events-search**: Event search now supports a new set of filter parameters: `developer_tools`, `location_spoofing`, `mitm_attack`, `proxy`, `sdk_version`, `sdk_platform`, `environment` ([9f98693](https://github.com/fingerprintjs/java-sdk/commit/9f9869302ff055045d379e83b9ea624bc03f2962))
- **webhook**: Add `supplementaryIds` property to the Webhooks schema. ([9f98693](https://github.com/fingerprintjs/java-sdk/commit/9f9869302ff055045d379e83b9ea624bc03f2962))
- Add `environmentId` property to `identification` ([9f98693](https://github.com/fingerprintjs/java-sdk/commit/9f9869302ff055045d379e83b9ea624bc03f2962))

## 7.9.0

### Minor Changes

- Add `details` object to the `proxy` signal. This field includes the `type` of the detected proxy (`residential` or `data_center`) and the `lastSeenAt` timestamp of when an IP was last observed to show proxy-like behavior. ([c4ccff0](https://github.com/fingerprintjs/java-sdk/commit/c4ccff044bcf967e3839027fc12c793814504853))

## 7.8.0

### Minor Changes

- Mark `replayed` field required in the `identification` product schema. This field will always be present. ([0a0a401](https://github.com/fingerprintjs/java-sdk/commit/0a0a40165031649be96ad9197e929409c642cfad))
- Add `sdk` field with platform metadata to `identification` ([0a0a401](https://github.com/fingerprintjs/java-sdk/commit/0a0a40165031649be96ad9197e929409c642cfad))

### Patch Changes

- Deprecate the Remote Control Detection Smart Signal. This signal is no longer available. ([0a0a401](https://github.com/fingerprintjs/java-sdk/commit/0a0a40165031649be96ad9197e929409c642cfad))

## 7.8.0-develop.0

### Minor Changes

- Mark `replayed` field required in the `identification` product schema. This field will always be present. ([0a0a401](https://github.com/fingerprintjs/java-sdk/commit/0a0a40165031649be96ad9197e929409c642cfad))
- Add `sdk` field with platform metadata to `identification` ([0a0a401](https://github.com/fingerprintjs/java-sdk/commit/0a0a40165031649be96ad9197e929409c642cfad))

### Patch Changes

- Deprecate the Remote Control Detection Smart Signal. This signal is no longer available. ([0a0a401](https://github.com/fingerprintjs/java-sdk/commit/0a0a40165031649be96ad9197e929409c642cfad))

## 7.7.0

### Minor Changes

- add `replayed` field to `identification` in Events and Webhooks ([ae4f9d9](https://github.com/fingerprintjs/java-sdk/commit/ae4f9d93d40881d02c66785adb989b711f12f96d))

## 7.6.0

### Minor Changes

- Add `confidence` property to the Proxy detection Smart Signal, which now supports both residential and public web proxies. ([90729b3](https://github.com/fingerprintjs/java-sdk/commit/90729b38f9ae45b78807720c946b4fe69891578d))

## 7.5.0

### Minor Changes

- **events-search**: Event search now supports a new set of filter parameters: `vpn`, `virtual_machine`, `tampering`, `anti_detect_browser`, `incognito`, `privacy_settings`, `jailbroken`, `frida`, `factory_reset`, `cloned_app`, `emulator`, `root_apps`, `vpn_confidence`, `min_suspect_score`. ([057c1bc](https://github.com/fingerprintjs/java-sdk/commit/057c1bc8bc87d080d22ee88b4e5b26d0737d3907))
- **events-search**: Event search now supports two new filter parameters: `ip_blocklist`, `datacenter` ([b6ef518](https://github.com/fingerprintjs/java-sdk/commit/b6ef5181f749eed24b0dfe031c3eb35d344ffb29))

### Patch Changes

- **events**: Update Tampering descriptions to reflect Android support. ([057c1bc](https://github.com/fingerprintjs/java-sdk/commit/057c1bc8bc87d080d22ee88b4e5b26d0737d3907))
- **webhook**: Add `environmentId` property ([057c1bc](https://github.com/fingerprintjs/java-sdk/commit/057c1bc8bc87d080d22ee88b4e5b26d0737d3907))

## 7.5.0-develop.0

### Minor Changes

- **events-search**: Event search now supports a new set of filter parameters: `vpn`, `virtual_machine`, `tampering`, `anti_detect_browser`, `incognito`, `privacy_settings`, `jailbroken`, `frida`, `factory_reset`, `cloned_app`, `emulator`, `root_apps`, `vpn_confidence`, `min_suspect_score`. ([057c1bc](https://github.com/fingerprintjs/java-sdk/commit/057c1bc8bc87d080d22ee88b4e5b26d0737d3907))
- **events-search**: Event search now supports two new filter parameters: `ip_blocklist`, `datacenter` ([b6ef518](https://github.com/fingerprintjs/java-sdk/commit/b6ef5181f749eed24b0dfe031c3eb35d344ffb29))

### Patch Changes

- **events**: Update Tampering descriptions to reflect Android support. ([057c1bc](https://github.com/fingerprintjs/java-sdk/commit/057c1bc8bc87d080d22ee88b4e5b26d0737d3907))
- **webhook**: Add `environmentId` property ([057c1bc](https://github.com/fingerprintjs/java-sdk/commit/057c1bc8bc87d080d22ee88b4e5b26d0737d3907))

## 7.4.0

### Minor Changes

- Add `mitmAttack` (man-in-the-middle attack) Smart Signal ([097bf99](https://github.com/fingerprintjs/java-sdk/commit/097bf99a628d08d3f528d32e5edbd412c975cfcf))

## 7.3.0

### Minor Changes

- **events-search**: Add a new `events/search` API endpoint. Allow users to search for identification events matching one or more search criteria, for example, visitor ID, IP address, bot detection result, etc. ([a276c75](https://github.com/fingerprintjs/java-sdk/commit/a276c75ded03addd8cffd602587c37447ace2e3a))

## 7.3.0-develop.1

### Minor Changes

- **events-search**: Add 'pagination_key' parameter ([22dd46a](https://github.com/fingerprintjs/java-sdk/commit/22dd46ae3c266427f289568276be7da90a1a5cc9))

### Patch Changes

- **events-search**: Improve parameter descriptions for `bot`, `suspect` ([cfacdcf](https://github.com/fingerprintjs/java-sdk/commit/cfacdcfa6c8752f08b9974295da3f423ca1f285b))

## 7.3.0-develop.0

### Minor Changes

- **events-search**: Add a new `events/search` API endpoint. Allow users to search for identification events matching one or more search criteria, for example, visitor ID, IP address, bot detection result, etc. ([a276c75](https://github.com/fingerprintjs/java-sdk/commit/a276c75ded03addd8cffd602587c37447ace2e3a))

## 7.2.0

### Minor Changes

- Add Related Visitors API ([e49248a](https://github.com/fingerprintjs/java-sdk/commit/e49248a8337df05f5eb573ddc5f74f88e8f17fed))

### Patch Changes

- Fix invalid phrasing for methods that append to lists in the models ([5d1431e](https://github.com/fingerprintjs/java-sdk/commit/5d1431e256e418d7c1de3261260f8c875026ce10))

## 7.1.0

### Minor Changes

- Add `relay` detection method to the VPN Detection Smart Signal ([3b6d78f](https://github.com/fingerprintjs/java-sdk/commit/3b6d78f162d06b3d3e633fce9227c7ee734e8722))
- **events**: Add a `suspect` field to the `identification` product schema ([3b6d78f](https://github.com/fingerprintjs/java-sdk/commit/3b6d78f162d06b3d3e633fce9227c7ee734e8722))

## 7.0.0

### Major Changes

The underlying Server API hasn’t changed, but we made SDK type and class generation more precise, resulting in small breaking changes for the SDK itself. This change should make the SDK API a lot more stable going forward

- Rename `Webhook` class to `WebhookValidation`.
  Right now, `Webhook` class points to the actual data model. ([817b444](https://github.com/fingerprintjs/java-sdk/commit/817b4443db7d9eea45ac36d3843335762ead01b5))
- - Remove the `BrowserDetails` field `botProbability`.
  - Update the `IdentificationConfidence` field `score` type format: `float` -> `double`.
  - Make the `RawDeviceAttributeError` field `name` **optional** .
  - Make the `RawDeviceAttributeError` field `message` **optional** .
  - **events**: Remove the `EventsResponse` field `error`.
    - [note]: The errors are represented by `ErrorResponse` model.
  - **events**: Update the `HighActivity` field `dailyRequests` type format: `number` -> `int64`.
  - **events**: Specify the `Tampering` field `anomalyScore` type format: `double`.
  - **webhook**: Make the `Webhook` fields **optional**: `visitorId`, `visitorFound`, `firstSeenAt`, `lastSeenAt`, `browserDetails`, `incognito`.
  - **webhook**: Make the `WebhookClonedApp` field `result` **optional**.
  - **webhook**: Make the `WebhookDeveloperTools` field `result` **optional**.
  - **webhook**: Make the `WebhookEmulator` field `result` **optional**.
  - **webhook**: Make the `WebhookFactoryReset` fields `time` and `timestamp` **optional**.
  - **webhook**: Make the `WebhookFrida` field `result` **optional**.
  - **webhook**: Update the `WebhookHighActivity` field `dailyRequests` type format: `number` -> `int64`.
  - **webhook**: Make the `WebhookIPBlocklist` fields `result` and `details` **optional**.
  - **webhook**: Make the `WebhookJailbroken` field `result` **optional**.
  - **webhook**: Make the `WebhookLocationSpoofing` field `result` **optional**.
  - **webhook**: Make the `WebhookPrivacySettings` field `result` **optional**.
  - **webhook**: Make the `WebhookProxy` field `result` **optional**.
  - **webhook**: Make the `WebhookRemoteControl` field `result` **optional**.
  - **webhook**: Make the `WebhookRootApps` field `result` **optional**.
  - **webhook**: Make the `WebhookSuspectScore` field `result` **optional**.
  - **webhook**: Make the `WebhookTampering` fields `result`, `anomalyScore` and `antiDetectBrowser` **optional**.
  - **webhook**: Specify the `WebhookTampering` field `anomalyScore` type format: `double`.
  - **webhook**: Make the `WebhookTor` field `result` **optional**.
  - **webhook**: Make the `WebhookVelocity` fields **optional**: `distinctIp`, `distinctLinkedId`, `distinctCountry`, `events`, `ipEvents`, `distinctIpByLinkedId`, `distinctVisitorIdByLinkedId`.
  - **webhook**: Make the `WebhookVirtualMachine` field `result` **optional**.
  - **webhook**: Make the `WebhookVPN` fields **optional**: `result`, `confidence`, `originTimezone`, `methods`. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))
- - Rename `BotdResult` -> `Botd`.
  - Rename `BotdDetectionResult` -> `BotdBot`:
    - Extract `result` type as `BotdBotResult`.
  - Rename `ClonedAppResult` -> `ClonedApp`.
  - Rename `DeveloperToolsResult` -> `DeveloperTools`.
  - Rename `EmulatorResult` -> `Emulator`.
  - Refactor error models:
    - Remove `ErrorCommon403Response`, `ErrorCommon429Response`, `ErrorEvent404Response`, `TooManyRequestsResponse`, `ErrorVisits403`, `ErrorUpdateEvent400Response`, `ErrorUpdateEvent409Response`, `ErrorVisitor400Response`, `ErrorVisitor404Response`, `IdentificationError`, `ProductError`.
    - Introduce `ErrorResponse` and `ErrorPlainResponse`.
      - [note]: `ErrorPlainResponse` has a different format `{ "error": string }` and it is used only in `GET /visitors`.
    - Extract `error` type as `Error`.
    - Extract `error.code` type as `ErrorCode`.
  - Rename `EventResponse` -> `EventsGetResponse`.
  - Rename `EventUpdateRequest` -> `EventsUpdateRequest`.
  - Rename `FactoryResetResult` -> `FactoryReset`.
  - Rename `FridaResult` -> `Frida`.
  - Rename `IPLocation` -> `Geolocation`:
    - Rename `IPLocationCity` -> `GeolocationCity`.
    - Extract `subdivisions` type as `GeolocationSubdivisions`.
    - Rename `Location` -> `GeolocationContinent`:
    - Introduce a dedicated type `GeolocationCountry`.
    - Rename `Subdivision` -> `GeolocationSubdivision`.
  - Rename `HighActivityResult` -> `HighActivity`.
  - Rename `Confidence` -> `IdentificationConfidence`.
  - Rename `SeenAt` -> `IdentificationSeenAt`.
  - Rename `IncognitoResult` -> `Incognito`.
  - Rename `IpBlockListResult` -> `IPBlocklist`:
    - Extract `details` type as `IPBlocklistDetails`.
  - Rename `IpInfoResult` -> `IPInfo`:
    - Rename `IpInfoResultV4` -> `IPInfoV4`.
    - Rename `IpInfoResultV6` -> `IPInfoV6`.
    - Rename `ASN` -> `IPInfoASN`.
    - Rename `DataCenter` -> `IPInfoDataCenter`.
  - Rename `JailbrokenResult` -> `Jailbroken`.
  - Rename `LocationSpoofingResult` -> `LocationSpoofing`.
  - Rename `PrivacySettingsResult` -> `PrivacySettings`.
  - Rename `ProductsResponse` -> `Products`:
    - Rename inner types: `ProductsResponseIdentification` -> `ProductIdentification`, `ProductsResponseIdentificationData` -> `Identification`, `ProductsResponseBotd` -> `ProductBotd`, `SignalResponseRootApps` -> `ProductRootApps`, `SignalResponseEmulator` -> `ProductEmulator`, `SignalResponseIpInfo` -> `ProductIPInfo`, `SignalResponseIpBlocklist` -> `ProductIPBlocklist`, `SignalResponseTor` -> `ProductTor`, `SignalResponseVpn` -> `ProductVPN`, `SignalResponseProxy` -> `ProductProxy`, `ProxyResult` -> `Proxy`, `SignalResponseIncognito` -> `ProductIncognito`, `SignalResponseTampering` -> `ProductTampering`, `SignalResponseClonedApp` -> `ProductClonedApp`, `SignalResponseFactoryReset` -> `ProductFactoryReset`, `SignalResponseJailbroken` -> `ProductJailbroken`, `SignalResponseFrida` -> `ProductFrida`, `SignalResponsePrivacySettings` -> `ProductPrivacySettings`, `SignalResponseVirtualMachine` -> `ProductVirtualMachine`, `SignalResponseRawDeviceAttributes` -> `ProductRawDeviceAttributes`, `RawDeviceAttributesResultValue` -> `RawDeviceAttributes`, `SignalResponseHighActivity` -> `ProductHighActivity`, `SignalResponseLocationSpoofing` -> `ProductLocationSpoofing`, `SignalResponseSuspectScore` -> `ProductSuspectScore`, `SignalResponseRemoteControl` -> `ProductRemoteControl`, `SignalResponseVelocity` -> `ProductVelocity`, `SignalResponseDeveloperTools` -> `ProductDeveloperTools`.
    - Extract `identification.data` type as `Identification`.
  - Rename `RawDeviceAttributesResult` -> `RawDeviceAttributes`:
    - Extract item type as `RawDeviceAttribute`.
    - Extract `error` type as `RawDeviceAttributeError`.
  - Rename `RemoteControlResult` -> `RemoteControl`.
  - Rename `RootAppsResult` -> `RootApps`.
  - Rename `SuspectScoreResult` -> `SuspectScore`.
  - Extract new model `Tag`.
  - Rename `TamperingResult` -> `Tampering`.
  - Rename `TorResult` -> `Tor`.
  - Rename `VelocityResult` -> `Velocity`:
    - Rename `VelocityIntervals` -> `VelocityData`.
    - Rename `VelocityIntervalResult` -> `VelocityIntervals`.
  - Rename `VirtualMachineResult` -> `VirtualMachine`.
  - Rename the `Visit` field `ipLocation` type `DeprecatedIPLocation` -> `DeprecatedGeolocation`.
    - Instead of `DeprecatedIPLocationCity` use common `GeolocationCity`
  - Rename `Response` -> `VisitorsGetResponse`.
    - Omit extra inner type `ResponseVisits`
  - Rename `VpnResult` -> `VPN`.
    - Extract `confidence` type as `VPNConfidence`.
    - Extract `methods` type as `VPNMethods`.
  - Rename `WebhookVisit` -> `Webhook`.
    - Introduce new inner types: `WebhookRootApps`, `WebhookEmulator`, `WebhookIPInfo`, `WebhookIPBlocklist`, `WebhookTor`, `WebhookVPN`, `WebhookProxy`, `WebhookTampering`, `WebhookClonedApp`, `WebhookFactoryReset`, `WebhookJailbroken`, `WebhookFrida`, `WebhookPrivacySettings`, `WebhookVirtualMachine`, `WebhookRawDeviceAttributes`, `WebhookHighActivity`, `WebhookLocationSpoofing`, `WebhookSuspectScore`, `WebhookRemoteControl`, `WebhookVelocity`, `WebhookDeveloperTools`. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))
- Rename `IsValidWebhookSignature` to `isSignatureValid` in `WebhookValidation` ([f49c1c2](https://github.com/fingerprintjs/java-sdk/commit/f49c1c2cd754af8e1f763559886d30ce69567a39))

### Minor Changes

- Added new `ipEvents`, `distinctIpByLinkedId`, and `distinctVisitorIdByLinkedId` fields to the `velocity` Smart Signal. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))
- - Make the `GeolocationCity` field `name` **required**.
  - Make the `GeolocationSubdivision` field `isoCode` **required**.
  - Make the `GeolocationSubdivision` field `name` **required**.
  - Make the `IPInfoASN` field `name` **required** .
  - Make the `IPInfoDataCenter` field `name` **required**.
  - Add **optional** `IdentificationConfidence` field `comment`.
  - **events**: Add **optional** `Botd` field `meta`.
  - **events**: Add **optional** `Identification` field `components`.
  - **events**: Make the `VPN` field `originCountry` **required**.
  - **visitors**: Add **optional** `Visit` field `components`.
  - **webhook**: Add **optional** `Webhook` field `components`. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))
- Remove `ipv4` format from `ip` field in `Botd`, `Identification`, `Visit` and `Webhook` models. ([d608cfe](https://github.com/fingerprintjs/java-sdk/commit/d608cfeb3d0007fff9f6742255f8110a5f4ae3e1))
- **events**: Add `antiDetectBrowser` detection method to the `tampering` Smart Signal. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))

### Patch Changes

- - Fix descriptions formatting:
    - Remove extra line breaks.
    - Fix block styles.
  - Fix links in descriptions. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))
- - Replace GET /events TooManyRequests examples with a single `get_event_200_too_many_requests_error.json`.
  - Update `products.identification.error.message` in `get_event_200_<...>.json` examples.
  - Rename GET /visitors example files. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))

## 7.0.0-develop.0

### Major Changes

- - Remove the `BrowserDetails` field `botProbability`.
  - Update the `IdentificationConfidence` field `score` type format: `float` -> `double`.
  - Make the `RawDeviceAttributeError` field `name` **optional** .
  - Make the `RawDeviceAttributeError` field `message` **optional** .
  - **events**: Remove the `EventsResponse` field `error`.
    - [note]: The errors are represented by `ErrorResponse` model.
  - **events**: Update the `HighActivity` field `dailyRequests` type format: `number` -> `int64`.
  - **events**: Specify the `Tampering` field `anomalyScore` type format: `double`.
  - **webhook**: Make the `Webhook` fields **optional**: `visitorId`, `visitorFound`, `firstSeenAt`, `lastSeenAt`, `browserDetails`, `incognito`.
  - **webhook**: Make the `WebhookClonedApp` field `result` **optional**.
  - **webhook**: Make the `WebhookDeveloperTools` field `result` **optional**.
  - **webhook**: Make the `WebhookEmulator` field `result` **optional**.
  - **webhook**: Make the `WebhookFactoryReset` fields `time` and `timestamp` **optional**.
  - **webhook**: Make the `WebhookFrida` field `result` **optional**.
  - **webhook**: Update the `WebhookHighActivity` field `dailyRequests` type format: `number` -> `int64`.
  - **webhook**: Make the `WebhookIPBlocklist` fields `result` and `details` **optional**.
  - **webhook**: Make the `WebhookJailbroken` field `result` **optional**.
  - **webhook**: Make the `WebhookLocationSpoofing` field `result` **optional**.
  - **webhook**: Make the `WebhookPrivacySettings` field `result` **optional**.
  - **webhook**: Make the `WebhookProxy` field `result` **optional**.
  - **webhook**: Make the `WebhookRemoteControl` field `result` **optional**.
  - **webhook**: Make the `WebhookRootApps` field `result` **optional**.
  - **webhook**: Make the `WebhookSuspectScore` field `result` **optional**.
  - **webhook**: Make the `WebhookTampering` fields `result`, `anomalyScore` and `antiDetectBrowser` **optional**.
  - **webhook**: Specify the `WebhookTampering` field `anomalyScore` type format: `double`.
  - **webhook**: Make the `WebhookTor` field `result` **optional**.
  - **webhook**: Make the `WebhookVelocity` fields **optional**: `distinctIp`, `distinctLinkedId`, `distinctCountry`, `events`, `ipEvents`, `distinctIpByLinkedId`, `distinctVisitorIdByLinkedId`.
  - **webhook**: Make the `WebhookVirtualMachine` field `result` **optional**.
  - **webhook**: Make the `WebhookVPN` fields **optional**: `result`, `confidence`, `originTimezone`, `methods`. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))
- - Rename `BotdResult` -> `Botd`.
  - Rename `BotdDetectionResult` -> `BotdBot`:
    - Extract `result` type as `BotdBotResult`.
  - Rename `ClonedAppResult` -> `ClonedApp`.
  - Rename `DeveloperToolsResult` -> `DeveloperTools`.
  - Rename `EmulatorResult` -> `Emulator`.
  - Refactor error models:
    - Remove `ErrorCommon403Response`, `ErrorCommon429Response`, `ErrorEvent404Response`, `TooManyRequestsResponse`, `ErrorVisits403`, `ErrorUpdateEvent400Response`, `ErrorUpdateEvent409Response`, `ErrorVisitor400Response`, `ErrorVisitor404Response`, `IdentificationError`, `ProductError`.
    - Introduce `ErrorResponse` and `ErrorPlainResponse`.
      - [note]: `ErrorPlainResponse` has a different format `{ "error": string }` and it is used only in `GET /visitors`.
    - Extract `error` type as `Error`.
    - Extract `error.code` type as `ErrorCode`.
  - Rename `EventResponse` -> `EventsGetResponse`.
  - Rename `EventUpdateRequest` -> `EventsUpdateRequest`.
  - Rename `FactoryResetResult` -> `FactoryReset`.
  - Rename `FridaResult` -> `Frida`.
  - Rename `IPLocation` -> `Geolocation`:
    - Rename `IPLocationCity` -> `GeolocationCity`.
    - Extract `subdivisions` type as `GeolocationSubdivisions`.
    - Rename `Location` -> `GeolocationContinent`:
    - Introduce a dedicated type `GeolocationCountry`.
    - Rename `Subdivision` -> `GeolocationSubdivision`.
  - Rename `HighActivityResult` -> `HighActivity`.
  - Rename `Confidence` -> `IdentificationConfidence`.
  - Rename `SeenAt` -> `IdentificationSeenAt`.
  - Rename `IncognitoResult` -> `Incognito`.
  - Rename `IpBlockListResult` -> `IPBlocklist`:
    - Extract `details` type as `IPBlocklistDetails`.
  - Rename `IpInfoResult` -> `IPInfo`:
    - Rename `IpInfoResultV4` -> `IPInfoV4`.
    - Rename `IpInfoResultV6` -> `IPInfoV6`.
    - Rename `ASN` -> `IPInfoASN`.
    - Rename `DataCenter` -> `IPInfoDataCenter`.
  - Rename `JailbrokenResult` -> `Jailbroken`.
  - Rename `LocationSpoofingResult` -> `LocationSpoofing`.
  - Rename `PrivacySettingsResult` -> `PrivacySettings`.
  - Rename `ProductsResponse` -> `Products`:
    - Rename inner types: `ProductsResponseIdentification` -> `ProductIdentification`, `ProductsResponseIdentificationData` -> `Identification`, `ProductsResponseBotd` -> `ProductBotd`, `SignalResponseRootApps` -> `ProductRootApps`, `SignalResponseEmulator` -> `ProductEmulator`, `SignalResponseIpInfo` -> `ProductIPInfo`, `SignalResponseIpBlocklist` -> `ProductIPBlocklist`, `SignalResponseTor` -> `ProductTor`, `SignalResponseVpn` -> `ProductVPN`, `SignalResponseProxy` -> `ProductProxy`, `ProxyResult` -> `Proxy`, `SignalResponseIncognito` -> `ProductIncognito`, `SignalResponseTampering` -> `ProductTampering`, `SignalResponseClonedApp` -> `ProductClonedApp`, `SignalResponseFactoryReset` -> `ProductFactoryReset`, `SignalResponseJailbroken` -> `ProductJailbroken`, `SignalResponseFrida` -> `ProductFrida`, `SignalResponsePrivacySettings` -> `ProductPrivacySettings`, `SignalResponseVirtualMachine` -> `ProductVirtualMachine`, `SignalResponseRawDeviceAttributes` -> `ProductRawDeviceAttributes`, `RawDeviceAttributesResultValue` -> `RawDeviceAttributes`, `SignalResponseHighActivity` -> `ProductHighActivity`, `SignalResponseLocationSpoofing` -> `ProductLocationSpoofing`, `SignalResponseSuspectScore` -> `ProductSuspectScore`, `SignalResponseRemoteControl` -> `ProductRemoteControl`, `SignalResponseVelocity` -> `ProductVelocity`, `SignalResponseDeveloperTools` -> `ProductDeveloperTools`.
    - Extract `identification.data` type as `Identification`.
  - Rename `RawDeviceAttributesResult` -> `RawDeviceAttributes`:
    - Extract item type as `RawDeviceAttribute`.
    - Extract `error` type as `RawDeviceAttributeError`.
  - Rename `RemoteControlResult` -> `RemoteControl`.
  - Rename `RootAppsResult` -> `RootApps`.
  - Rename `SuspectScoreResult` -> `SuspectScore`.
  - Extract new model `Tag`.
  - Rename `TamperingResult` -> `Tampering`.
  - Rename `TorResult` -> `Tor`.
  - Rename `VelocityResult` -> `Velocity`:
    - Rename `VelocityIntervals` -> `VelocityData`.
    - Rename `VelocityIntervalResult` -> `VelocityIntervals`.
  - Rename `VirtualMachineResult` -> `VirtualMachine`.
  - Rename the `Visit` field `ipLocation` type `DeprecatedIPLocation` -> `DeprecatedGeolocation`.
    - Instead of `DeprecatedIPLocationCity` use common `GeolocationCity`
  - Rename `Response` -> `VisitorsGetResponse`.
    - Omit extra inner type `ResponseVisits`
  - Rename `VpnResult` -> `VPN`.
    - Extract `confidence` type as `VPNConfidence`.
    - Extract `methods` type as `VPNMethods`.
  - Rename `WebhookVisit` -> `Webhook`.
    - Introduce new inner types: `WebhookRootApps`, `WebhookEmulator`, `WebhookIPInfo`, `WebhookIPBlocklist`, `WebhookTor`, `WebhookVPN`, `WebhookProxy`, `WebhookTampering`, `WebhookClonedApp`, `WebhookFactoryReset`, `WebhookJailbroken`, `WebhookFrida`, `WebhookPrivacySettings`, `WebhookVirtualMachine`, `WebhookRawDeviceAttributes`, `WebhookHighActivity`, `WebhookLocationSpoofing`, `WebhookSuspectScore`, `WebhookRemoteControl`, `WebhookVelocity`, `WebhookDeveloperTools`. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))

### Minor Changes

- Added new `ipEvents`, `distinctIpByLinkedId`, and `distinctVisitorIdByLinkedId` fields to the `velocity` Smart Signal. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))
- - Make the `GeolocationCity` field `name` **required**.
  - Make the `GeolocationSubdivision` field `isoCode` **required**.
  - Make the `GeolocationSubdivision` field `name` **required**.
  - Make the `IPInfoASN` field `name` **required** .
  - Make the `IPInfoDataCenter` field `name` **required**.
  - Add **optional** `IdentificationConfidence` field `comment`.
  - **events**: Add **optional** `Botd` field `meta`.
  - **events**: Add **optional** `Identification` field `components`.
  - **events**: Make the `VPN` field `originCountry` **required**.
  - **visitors**: Add **optional** `Visit` field `components`.
  - **webhook**: Add **optional** `Webhook` field `components`. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))
- Remove `ipv4` format from `ip` field in `Botd`, `Identification`, `Visit` and `Webhook` models. ([d608cfe](https://github.com/fingerprintjs/java-sdk/commit/d608cfeb3d0007fff9f6742255f8110a5f4ae3e1))
- **events**: Add `antiDetectBrowser` detection method to the `tampering` Smart Signal. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))

### Patch Changes

- - Fix descriptions formatting:
    - Remove extra line breaks.
    - Fix block styles.
  - Fix links in descriptions. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))
- - Replace GET /events TooManyRequests examples with a single `get_event_200_too_many_requests_error.json`.
  - Update `products.identification.error.message` in `get_event_200_<...>.json` examples.
  - Rename GET /visitors example files. ([a09ca88](https://github.com/fingerprintjs/java-sdk/commit/a09ca889b294900929a6aaab567a4f3a019f3e73))

## 6.2.0

### Minor Changes

- **visitors**: Add the confidence field to the VPN Detection Smart Signal ([aec1770](https://github.com/fingerprintjs/java-sdk/commit/aec1770034f91bef7fcd0775b99eb6baa74241de))

## 6.2.0-develop.0

### Minor Changes

- **visitors**: Add the confidence field to the VPN Detection Smart Signal ([aec1770](https://github.com/fingerprintjs/java-sdk/commit/aec1770034f91bef7fcd0775b99eb6baa74241de))

## [6.1.0](https://github.com/fingerprintjs/java-sdk/compare/v6.0.2...v6.1.0) (2024-09-11)

### Features

- don't use `jackson-databind-nullable` to fix serialization problems with `Jackson` default configuration ([979b800](https://github.com/fingerprintjs/java-sdk/commit/979b800c89d6ff9a44325043f99ec7fb7040f94a))

## [6.0.2](https://github.com/fingerprintjs/java-sdk/compare/v6.0.1...v6.0.2) (2024-09-09)

### Bug Fixes

- for `Sealed` use same `ObjectMapper` as for `FingerprintApi` ([7343655](https://github.com/fingerprintjs/java-sdk/commit/734365587dbc52a504d17c051ef03cd85f6c2d34))

## [6.0.1](https://github.com/fingerprintjs/java-sdk/compare/v6.0.0...v6.0.1) (2024-08-20)

### Bug Fixes

- fix supported Java versions in the readme ([f889f03](https://github.com/fingerprintjs/java-sdk/commit/f889f03918f26df3e83767a70f00bf147869875e))

## [6.0.0](https://github.com/fingerprintjs/java-sdk/compare/v5.1.1...v6.0.0) (2024-08-08)

### ⚠ BREAKING CHANGES

- use Jakarta EE 9
- use java 11 as minimal supported version

### Features

- add [Confidence Score v1.1](https://dev.fingerprint.com/docs/understanding-your-confidence-score-v11)
- add `remoteControl`, `velocity` and `developerTools` signals ([5648a7f](https://github.com/fingerprintjs/java-sdk/commit/5648a7faf93ee046f877a91c6b3400cf95b2401f))
- add `Webhook.IsValidWebhookSignature` function for validating webhook signature ([033a98f](https://github.com/fingerprintjs/java-sdk/commit/033a98f0a770fe7665ca2268e09b9d6292e07f47))
- add DELETE API ([db4832f](https://github.com/fingerprintjs/java-sdk/commit/db4832f724a76b0259c5a1144b0ab78692675ea0))

### Continuous Integration

- update jakarta annotation api to 2.0.0 ([ac41c7a](https://github.com/fingerprintjs/java-sdk/commit/ac41c7afa5673ce252eb74c07fdd902ef358a9dc))
- use java 11 for release build ([b9e9a00](https://github.com/fingerprintjs/java-sdk/commit/b9e9a001adf152186525142e5052aaa80cb7a3fe))

## [5.1.1](https://github.com/fingerprintjs/java-sdk/compare/v5.1.0...v5.1.1) (2024-06-27)

### Bug Fixes

- assemble the jar as a library not a fat jar ([b2a33d4](https://github.com/fingerprintjs/java-sdk/commit/b2a33d46228b9082435f05c9f67bd8586500b95b))

## [5.1.0](https://github.com/fingerprintjs/java-sdk/compare/v5.0.0...v5.1.0) (2024-03-27)

### Features

- support java versions 17 and 21 ([6398cfc](https://github.com/fingerprintjs/java-sdk/commit/6398cfc001cd59a188f867094fbaadf78e0881ce))

## [5.0.0](https://github.com/fingerprintjs/java-sdk/compare/v4.0.0...v5.0.0) (2024-03-04)

### ⚠ BREAKING CHANGES

- change `url` field type from URI to String

### Features

- change `url` field format to String ([700fa96](https://github.com/fingerprintjs/java-sdk/commit/700fa96e179be9f005466606887c8f8a6d832fc9))

## [4.0.0](https://github.com/fingerprintjs/java-sdk/compare/v3.1.0...v4.0.0) (2024-02-29)

### ⚠ BREAKING CHANGES

- change models for the most smart signals
- make identification field `confidence` optional
- deprecated `ipLocation` field uses `DeprecatedIpLocation` model

### Features

- add `linkedId` field to the `BotdResult` type ([044109e](https://github.com/fingerprintjs/java-sdk/commit/044109e37b77b37c9be489e457af874f79bd8a31))
- add `SuspectScore` smart signal support ([c66373e](https://github.com/fingerprintjs/java-sdk/commit/c66373e5ff3ee194d1fea05329ab10f1c21544cf))
- add missed errors structures ([efb8fd6](https://github.com/fingerprintjs/java-sdk/commit/efb8fd65ceb210b0b9113f38ef99e20e731078c6))
- fix `ipLocation` deprecation ([f61a78d](https://github.com/fingerprintjs/java-sdk/commit/f61a78d61e69b8abaf3f92f0c8174bc857ec1c81))
- make identification field `tag` required ([069d9c5](https://github.com/fingerprintjs/java-sdk/commit/069d9c506311e1bd0bd835ba46a4809658b107ab))
- update `originCountry` field to the `vpn` signal ([1a7451b](https://github.com/fingerprintjs/java-sdk/commit/1a7451b872d2725b0fe16a788f3f665e70c2c10b))
- use shared structures for webhooks and event ([69bfd84](https://github.com/fingerprintjs/java-sdk/commit/69bfd84b6d834c9957a584d7e6b1151172fa1930))

### Bug Fixes

- make fields required according to real API response ([a94fd56](https://github.com/fingerprintjs/java-sdk/commit/a94fd56417f5de340215f15eb0806006e157e4e6))

## [3.1.0](https://github.com/fingerprintjs/java-sdk/compare/v3.0.0...v3.1.0) (2024-02-14)

### Features

- add method for decoding sealed results ([04986dc](https://github.com/fingerprintjs/java-sdk/commit/04986dc77ef730de9163415065535061ed5dbc04))

## [3.0.0](https://github.com/fingerprintjs/java-sdk/compare/v2.2.0...v3.0.0) (2024-01-12)

### ⚠ BREAKING CHANGES

- `IpInfo` field `dataCenter` renamed to `datacenter`

### Features

- mark `IPLocation` as deprecated ([51bcc21](https://github.com/fingerprintjs/java-sdk/commit/51bcc21388320a5af91dcfb0fff39db587bd21fc))
- use `datacenter` instead of the wrong `dataCenter` ([33f7336](https://github.com/fingerprintjs/java-sdk/commit/33f733677cabe7b2ec94a6aad5f5b786070576f9))

## [2.2.0](https://github.com/fingerprintjs/java-sdk/compare/v2.1.1...v2.2.0) (2023-11-27)

### Features

- add `highActivity` and `locationSpoofing` signals, support `originTimezone` for `vpn` signal ([1d0e19d](https://github.com/fingerprintjs/java-sdk/commit/1d0e19df7a7e511f7490d48580b922f076f731fb))

## [2.1.1](https://github.com/fingerprintjs/java-sdk/compare/v2.1.0...v2.1.1) (2023-09-19)

### Bug Fixes

- update OpenAPI Schema with `asn` and `dataCenter` signals ([9fd2591](https://github.com/fingerprintjs/java-sdk/commit/9fd2591a20fd8ad8e451624b0e880a94dd715b21))
- update OpenAPI Schema with `auxiliaryMobile` method for VPN signal ([15ca8db](https://github.com/fingerprintjs/java-sdk/commit/15ca8db508448fcfc0cee90a18f7c513b3ccde4e))

## [2.1.0](https://github.com/fingerprintjs/java-sdk/compare/v2.0.0...v2.1.0) (2023-07-31)

### Features

- add RawDeviceAttributes signal ([ae12318](https://github.com/fingerprintjs/java-sdk/commit/ae12318beb679f4e5cbe4fa857fc007c295e3b8b))
- add smart signals support ([adaceb6](https://github.com/fingerprintjs/java-sdk/commit/adaceb69ef86b65eed0cb0f2ab2c2b4af218cdf8))

## [2.1.0](https://github.com/fingerprintjs/java-sdk/compare/v2.0.0...v2.1.0) (2023-07-31)

### Features

- add RawDeviceAttributes signal ([ae12318](https://github.com/fingerprintjs/java-sdk/commit/ae12318beb679f4e5cbe4fa857fc007c295e3b8b))
- add smart signals support ([adaceb6](https://github.com/fingerprintjs/java-sdk/commit/adaceb69ef86b65eed0cb0f2ab2c2b4af218cdf8))

## [2.0.0](https://github.com/fingerprintjs/java-sdk/compare/v1.1.0...v2.0.0) (2023-06-06)

### ⚠ BREAKING CHANGES

- `IpLocation` and it's fields are optional now.
  For `getVisits` method `before` argument is deprecated, use `paginationKey` instead.

### Features

- update schema with correct IpLocation format and doc updates ([1c9b895](https://github.com/fingerprintjs/java-sdk/commit/1c9b895c341340a299c612d01438d79ffa6fe49f))

### Bug Fixes

- fix backtick problem in comments and documentation ([10ade24](https://github.com/fingerprintjs/java-sdk/commit/10ade24eb537ac8b1bc435aefdac7308b2adaea3))

## [1.1.0](https://github.com/fingerprintjs/java-sdk/compare/v1.0.0...v1.1.0) (2023-05-16)

### Features

- update schema and add more signals ([c48bd62](https://github.com/fingerprintjs/java-sdk/commit/c48bd62812198a4dcdf0a42b8a98f7d8abc6a307))

### Bug Fixes

- remove wrong documentation links (swagger-codegen bug) ([ae5b376](https://github.com/fingerprintjs/java-sdk/commit/ae5b3765bd30b8273b7eb0f0da2e70c12c6b9aa4))
- **types:** don't fail on unknown fields ([5d66f12](https://github.com/fingerprintjs/java-sdk/commit/5d66f12988e9fa5a953518f638c9df75774b5232))
- update schema ([d4d1504](https://github.com/fingerprintjs/java-sdk/commit/d4d15042a8547136d47302b4ee86e6f5909b64fc))
- update schema ([7dd69c4](https://github.com/fingerprintjs/java-sdk/commit/7dd69c4b1a8d2d2c7e506632b8892553eebd86e7))
- update schema with correct Webhook Signals description ([6a0c48d](https://github.com/fingerprintjs/java-sdk/commit/6a0c48d1463e5e6671a944aaa45533063fbc4617))

## 1.0.0 (2023-02-17)

### Features

- **version:** initial version ([4c651e5](https://github.com/fingerprintjs/java-sdk/commit/4c651e5b70a943f367572dd433a6fd9d1b8aad96))
