Feature: Negative weather test

  Scenario Outline: Check API errors

    Given error response "<errorType>" is configured
    When user sends invalid request
    Then response status should be <statusCode>
    And error code should be <errorCode>

    Examples:
      | errorType    | statusCode | errorCode |
      | no-city      | 400        | 1003      |
      | wrong-city   | 400        | 1006      |
      | invalid-key  | 401        | 2006      |
      | internal     | 500        | 9999      |