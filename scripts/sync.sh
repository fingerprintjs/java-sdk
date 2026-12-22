#!/usr/bin/env bash
set -euo pipefail

# Resolve paths relative to the repository root, so the script can be run from
# any working directory.
cd "$(dirname "${BASH_SOURCE[0]}")/.."

defaultBaseUrl="https://fingerprintjs.github.io/openapi"
schemaUrl="${1:-$defaultBaseUrl/schemas/fingerprint-server-api-v4.yaml}"
examplesBaseUrl="${2:-$defaultBaseUrl/examples}"

CURL_OPTS=(-fSL --retry 3 --proto-redir '=https' --connect-timeout 10 --max-time 300)
if [[ "${TRACE:-}" != "true" && "${ACTIONS_STEP_DEBUG:-}" != "true" ]]; then
  CURL_OPTS+=(-s)
fi

schemaDestination="./res/fingerprint-server-api.yaml"
exampleBaseDestination="./sdk/src/test/resources/mocks"

mkdir -p "$(dirname "$schemaDestination")"

echo "Downloading $schemaUrl to $schemaDestination"
curl "${CURL_OPTS[@]}" -o "$schemaDestination" "$schemaUrl"

examples=(
  'webhook/webhook_event.json'
  'events/get_event_200.json'
  'events/get_event_200_with_unknown_field.json'
  'events/get_event_with_bot_info_200.json'
  'events/get_event_with_edge_200.json'
  'events/get_event_ruleset_200.json'
  'events/search/get_event_search_200.json'
  'events/search/get_event_search_edge_200.json'
  'events/update_event_multiple_fields_request.json'
  'events/update_event_one_field_request.json'
  'labels/labels.json'
  'labels/labels_200.json'
  'labels/labels_422_rejected.json'
  'labels/bulk.json'
  'labels/bulk_202.json'
  'labels/bulk_422_rejected.json'
  'labels/upload.json'
  'labels/upload_200.json'
  'labels/label_submission_200.json'
  'labels/label_submissions_200.json'
  'errors/400_bot_type_invalid.json'
  'errors/400_edge_event_not_updatable.json'
  'errors/400_edge_ip_required.json'
  'errors/400_edge_unknown_field.json'
  'errors/400_end_time_invalid.json'
  'errors/400_event_id_invalid.json'
  'errors/400_event_too_old.json'
  'errors/400_ip_address_invalid.json'
  'errors/400_label_submission_status_invalid.json'
  'errors/400_limit_invalid.json'
  'errors/400_linked_id_invalid.json'
  'errors/400_pagination_key_invalid.json'
  'errors/400_request_body_invalid.json'
  'errors/400_request_read_timeout.json'
  'errors/400_reverse_invalid.json'
  'errors/400_ruleset_not_found.json'
  'errors/400_start_time_invalid.json'
  'errors/400_visitor_id_invalid.json'
  'errors/400_visitor_id_required.json'
  'errors/403_feature_not_enabled.json'
  'errors/403_secret_api_key_not_found.json'
  'errors/403_secret_api_key_required.json'
  'errors/403_subscription_not_active.json'
  'errors/403_wrong_region.json'
  'errors/404_event_not_found.json'
  'errors/404_label_submission_not_found.json'
  'errors/404_visitor_not_found.json'
  'errors/409_state_not_ready.json'
  'errors/413_payload_too_large.json'
  'errors/429_too_many_requests.json'
  'errors/429_too_many_search_requests.json'
  'errors/500_internal_server_error.json'
  'errors/503_service_unavailable.json'
  'errors/504_search_timeout_exceeded.json'
)

for example in "${examples[@]}"; do
  destinationPath="$exampleBaseDestination/$example"
  mkdir -p "$(dirname "$destinationPath")"

  exampleUrl="$examplesBaseUrl/$example"
  echo "Downloading $exampleUrl to $destinationPath"
  curl "${CURL_OPTS[@]}" -o "$destinationPath" "$exampleUrl"
done

echo "All OpenAPI schema downloads complete."
