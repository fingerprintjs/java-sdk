

# LabelSubmissionBulkEvent

The labels to apply (or unset) for a single event.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**eventId** | **String** | The event ID being labelled. Must be no more than 6 months old, and must appear only once in the submission. |  |
|**labels** | [**List&lt;LabelSubmissionLabel&gt;**](LabelSubmissionLabel.md) | The list of labels to submit. A label may appear only once per event. |  |



