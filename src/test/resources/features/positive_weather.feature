Feature: Positive weather test

  Scenario Outline: Check weather for city

    Given weather service is running
    When user requests weather for "<city>"
    Then response status should be 200
    And city name should be "<city>"
    And country should be "<country>"
    And temperature should be <temperature>

    Examples:
      | city   | country        | temperature |
      | Moscow | Russia         | 25          |
      | London | United Kingdom | 18          |
      | Paris  | France         | 22          |
      | Berlin | Germany        | 15          |