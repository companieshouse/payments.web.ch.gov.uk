package uk.gov.companieshouse.web.payments.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "welshLanguage.enabled=false")
class PaymentLanguageDisabledTest extends AbstractPaymentLanguagePageTest {

    @Test
    void shouldHideSelectorWhenNoLanguageIsSaved() throws Exception {
        paymentHasOneMethod();

        String page = render(get(PAYMENT_URL));

        assertNoLanguageSelector(page);
        assertThat(page).contains("Review your payment");
    }

    @Test
    void shouldShowSelectorWhenEnglishIsSaved() throws Exception {
        paymentHasOneMethod();
        sessionData.put("lang", "en");

        String page = render(get(PAYMENT_URL));

        assertLanguageSelector(page, "English", "cy");
    }

    @Test
    void shouldShowSelectorWhenWelshIsSaved() throws Exception {
        paymentHasOneMethod();
        sessionData.put("lang", "cy");

        String page = render(get(PAYMENT_URL));

        assertLanguageSelector(page, "Cymraeg", "en");
        assertThat(page).contains("Adolygu eich taliad");
    }

    @Test
    void shouldAllowAnExistingEnglishJourneyToSwitchToWelsh() throws Exception {
        paymentHasOneMethod();
        sessionData.put("lang", "en");

        String page = render(get(PAYMENT_URL).param("lang", "cy"));

        assertLanguageSelector(page, "Cymraeg", "en");
        assertThat(sessionData).containsEntry("lang", "cy");
        verify(session).store();
    }

    @Test
    void shouldKeepWelshAndSelectorOnValidationRerender() throws Exception {
        paymentHasMultipleMethods();
        sessionData.put("lang", "cy");

        String page = render(post(PAYMENT_URL));

        assertLanguageSelector(page, "Cymraeg", "en");
        assertThat(page)
                .contains("Mae yna broblem")
                .contains("Dewis dull talu");
    }
}