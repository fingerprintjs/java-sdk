

# LabelSubmissionError

A stable error code and message describing why labels in a submission could not be applied.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**code** | **String** | A stable, machine-readable code for the problem, such as `invalid_event_id` or `invalid_header`. The operation that returns the error lists the codes it can report. Branch on this rather than on `message`. |  |
|**message** | **String** | A human-readable explanation of the problem, for logs and display. Its wording can change, so don't parse it. |  |



