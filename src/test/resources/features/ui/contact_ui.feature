@ui
Feature: Shady Meadows B&B Guest Contact Form

  @smoke
  Scenario: Guest can submit a contact inquiry via the public home page
    Given a guest opens the Shady Meadows home page
    When the guest submits a contact inquiry from "Willem Bakker" with subject "Weekend Availability"
    Then a confirmation message thanking "Willem Bakker" should be displayed
