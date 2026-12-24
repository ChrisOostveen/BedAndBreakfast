package nl.portfolio.qa.utils;

import io.qameta.allure.Allure;

import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;

public final class AssertionAudit {

    private AssertionAudit() {
    }

    public static <T> void assertEqualsWithAudit(String checkName, T expected, T actual) {
        String details = String.format(
                "Check:    %s%nExpected: %s%nActual:   %s",
                checkName, expected, actual
        );
        Allure.addAttachment("Assertion: " + checkName, "text/plain", details);
        assertThat(actual).as(checkName).isEqualTo(expected);
    }

    public static <T> void assertInWithAudit(String checkName, Collection<T> expectedOptions, T actual) {
        String details = String.format(
                "Check:    %s%nExpected: one of %s%nActual:   %s",
                checkName, expectedOptions, actual
        );
        Allure.addAttachment("Assertion: " + checkName, "text/plain", details);
        assertThat(actual).as(checkName).isIn(expectedOptions);
    }

    public static void assertNotBlankWithAudit(String checkName, String actual) {
        String masked = (actual == null || actual.isBlank())
                ? "(blank)"
                : actual.substring(0, Math.min(4, actual.length())) + "*** (length=" + actual.length() + ")";
        String details = String.format(
                "Check:    %s%nExpected: non-blank value%nActual:   %s",
                checkName, masked
        );
        Allure.addAttachment("Assertion: " + checkName, "text/plain", details);
        assertThat(actual).as(checkName).isNotBlank();
    }

    public static void assertElementVisibleWithAudit(String checkName, String expectedDescription, com.microsoft.playwright.Locator locator) {
        com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat(locator).isVisible();
        String actualText = locator.innerText().trim().replaceAll("\\s+", " ");
        String details = String.format(
                "Check:           %s%nExpected State:  Visible (%s)%nActual DOM Text: %s",
                checkName, expectedDescription, actualText
        );
        Allure.addAttachment("UI Assertion: " + checkName, "text/plain", details);
    }

    public static void assertElementHiddenWithAudit(String checkName, String expectedDescription, com.microsoft.playwright.Locator locator) {
        com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat(locator).isHidden();
        String details = String.format(
                "Check:          %s%nExpected State: Hidden (%s)%nActual State:   Hidden (0 visible matches)",
                checkName, expectedDescription
        );
        Allure.addAttachment("UI Assertion: " + checkName, "text/plain", details);
    }
}
