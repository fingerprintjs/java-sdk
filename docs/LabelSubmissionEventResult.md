

# LabelSubmissionEventResult

The result of a synchronous label submission.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**sourceId** | **String** | The ID of this submission. |  |
|**sourceType** | **String** | How the labels were submitted. Always `server_api` for `POST /labels`. See `source_type` on `GET /label-submissions/{source_id}` for every value. |  |
|**eventId** | **String** | The event ID that was labelled. |  |
|**status** | [**LabelSubmissionEventOutcome**](LabelSubmissionEventOutcome.md) |  |  |
|**errors** | [**List&lt;LabelSubmissionError&gt;**](LabelSubmissionError.md) | The reasons the labels were rejected. Omitted unless `status` is `rejected`. |  [optional] |



