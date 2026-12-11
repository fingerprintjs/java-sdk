

# LabelSubmissionEventOutcome
The result of labelling the event:
* `applied` - The labels were stored, changing the event's labelled state.
* `unchanged` - The event's labelled state already matched every submitted label, nothing was changed.
* `rejected` - The labels could not be stored, and the event's labelled state is unchanged. See `errors`.


## Enum


* `APPLIED` (value: `"applied"`)

* `UNCHANGED` (value: `"unchanged"`)

* `REJECTED` (value: `"rejected"`)

* `UNSUPPORTED_VALUE_SDK_UPGRADE_REQUIRED` (value: `"unsupported_value_sdk_upgrade_required"`)



