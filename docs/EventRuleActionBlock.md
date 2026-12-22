

# EventRuleActionBlock

Informs the client the request should be blocked using the response described by this rule action.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**rulesetId** | **String** | The ID of the evaluated ruleset. |  |
|**rulesetUpdatedAt** | **String** | When the ruleset was last updated in the Dashboard, as an RFC 3339 timestamp in UTC with millisecond precision. Ruleset updates take effect asynchronously, so a recently updated ruleset may still use its previous configuration for a short time. |  [optional] |
|**ruleId** | **String** | The ID of the rule that matched the identification event. |  [optional] |
|**ruleExpression** | **String** | The expression of the rule that matched the identification event. |  [optional] |
|**type** | [**RuleActionType**](RuleActionType.md) |  |  |
|**statusCode** | **Integer** | A valid HTTP status code. |  [optional] |
|**headers** | [**List&lt;RuleActionHeaderField&gt;**](RuleActionHeaderField.md) | A list of headers to send. |  [optional] |
|**body** | **String** | The response body to send to the client. |  [optional] |


## Implemented Interfaces

* EventRuleAction


