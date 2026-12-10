

# LabelSubmissionBulkResult

The result of a bulk label submission.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**sourceId** | **String** | The ID of this submission. |  |
|**sourceType** | **String** | How the labels were submitted. Always `server_api` for `POST /labels/bulk`. See `source_type` on `GET /label-submissions/{source_id}` for every value. |  |
|**status** | [**LabelSubmissionBulkOutcome**](LabelSubmissionBulkOutcome.md) |  |  |
|**errors** | **Map&lt;String, List&lt;LabelSubmissionError&gt;&gt;** | Map of Event IDs to the reasons they were rejected. Omitted when `status` is `queued`. |  [optional] |



