

# LabelSubmissionRejectedError

An `ErrorResponse` for a label submission that was rejected outright, returned with a `422` by `POST /labels` and `POST /labels/bulk`. Nothing in the submission was stored or queued. `error` can be handled like any other `ErrorResponse`; `label_submission_errors` adds the reasons for each event at fault, so they can all be fixed at once.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**error** | [**Error**](Error.md) |  |  |
|**sourceId** | **String** | The ID of this submission. Include it when contacting support for help. The submission was not accepted, so `GET /label-submissions/{source_id}` will return a 404. |  |
|**labelSubmissionErrors** | **Map&lt;String, List&lt;LabelSubmissionError&gt;&gt;** | Map of event IDs to the reasons the labels submitted for that event were rejected. |  |



