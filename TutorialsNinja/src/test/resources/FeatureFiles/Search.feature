@regression
Feature: Search functionality scenarios

  @Search @One @smoke
  Scenario Outline: Search returns the requested product
    Given I launch the application
    When I search for product "<product>"
    Then I should see product "<product>" in the search results

    Examples:
      | product |
      | MacBook |
      | iPhone  |

  @Search @Two @smoke
  Scenario: Verify whether the User is informed when the product being searched is not available
    Given I launch the application
    When I search for a product missing
    Then I should see the page displaying the message

