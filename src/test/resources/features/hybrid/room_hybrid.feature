@hybrid
Feature: Cross-Layer Room Management Synchronization

  @regression
  Scenario: Room created via REST API is immediately visible in the Admin UI
    Given a test room named "742" with price 195 is created via the REST API
    When the admin logs into the back-office web portal
    Then room "742" should be listed in the Admin rooms overview

  @regression
  Scenario: Room created via REST API is displayed on the public Guest Home Page
    Given a test room named "815" with description "Panoramic Sunset Suite with Balcony" is created via the REST API
    When a guest opens the Shady Meadows home page
    Then the room description "Panoramic Sunset Suite with Balcony" should be visible to guests

  @regression
  Scenario: Room deleted via REST API is removed from the Admin UI
    Given a test room named "816" with price 210 is created via the REST API
    And the admin logs into the back-office web portal
    And room "816" should be listed in the Admin rooms overview
    When that test room is deleted via the REST API
    And the admin refreshes the back-office rooms overview
    Then room "816" should no longer be listed in the Admin rooms overview

  @regression
  Scenario: Contact inquiry submitted via the public UI is retrievable via the Messages API
    Given a guest opens the Shady Meadows home page
    When the guest submits a contact inquiry from "Lotte Janssen" with subject "Late Check-in Inquiry 904"
    Then the admin messages API should contain an inquiry from "Lotte Janssen" with subject "Late Check-in Inquiry 904"
