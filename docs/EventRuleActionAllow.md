

# EventRuleActionAllow

Informs the client that the request should be forwarded to the origin with optional request header modifications.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**rulesetId** | **String** | The ID of the evaluated ruleset. |  |
|**rulesetUpdatedAt** | **String** | When the ruleset was last updated in the Dashboard, as an RFC 3339 timestamp in UTC with millisecond precision. Ruleset updates take effect asynchronously, so a recently updated ruleset may still use its previous configuration for a short time. |  [optional] |
|**ruleId** | **String** | The ID of the rule that matched the identification event. |  [optional] |
|**ruleExpression** | **String** | The expression of the rule that matched the identification event. |  [optional] |
|**type** | [**RuleActionType**](RuleActionType.md) |  |  |
|**requestHeaderModifications** | [**RequestHeaderModifications**](RequestHeaderModifications.md) |  |  [optional] |


## Implemented Interfaces

* EventRuleAction


