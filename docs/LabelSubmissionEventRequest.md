

# LabelSubmissionEventRequest

Submits labels for a single event, processed synchronously.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**eventId** | **String** | The event ID being labelled. Must be no more than 30 days old. |  |
|**labels** | [**List&lt;LabelSubmissionLabel&gt;**](LabelSubmissionLabel.md) | The list of labels to submit. A label may appear only once. |  |



