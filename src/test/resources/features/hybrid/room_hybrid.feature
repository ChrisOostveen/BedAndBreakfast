@hybrid
Feature: Cross-Layer Room Management Synchronization

  @regression
  Scenario: Room created via REST API is immediately visible in the Admin UI
    Given a test room named "742" with price 195 is created via the REST API
    When the admin logs into the back-office web portal
    Then room "742" should be listed in the Admin rooms overview
