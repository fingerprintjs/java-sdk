

# LabelsInner


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**label** | **String** | Customer-facing label name defined by the customer. |  |
|**category** | **String** | The fraud category of the label, chosen when the label was created, for example `payment_fraud` or `account_takeover`. |  [optional] |
|**prediction** | **Boolean** |  |  [optional] |
|**mlScore** | **Double** | Raw model score between 0 and 1. |  [optional] |
|**version** | **String** | The version of the model that produced this prediction. Each label has a separate model for each platform (web, iOS and Android) with its own version, so compare versions only for the same label and platform. |  [optional] |
|**threshold** | **Double** | The threshold this prediction used. `prediction` is `true` when `ml_score` is greater than or equal to `threshold`. You can change the threshold for each label in the Dashboard. |  [optional] |



