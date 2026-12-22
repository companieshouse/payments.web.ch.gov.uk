package uk.gov.companieshouse.web.payments.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "welshLanguage.enabled=true")
class PaymentLanguageEnabledTest extends AbstractPaymentLanguagePageTest {

    @Test
    void shouldShowEnglishSelectorWhenNoLanguageIsSaved() throws Exception {
        paymentHasOneMethod();

        String page = render(get(PAYMENT_URL));

        assertLanguageSelector(page, "English", "cy");
        assertThat(page).contains("Review your payment");
    }

    @Test
    void shouldShowEnglishSelectorWhenEnglishIsSaved() throws Exception {
        paymentHasOneMethod();
        sessionData.put("lang", "en");

        String page = render(get(PAYMENT_URL));

        assertLanguageSelector(page, "English", "cy");
    }

    @Test
    void shouldShowWelshSelectorWhenWelshIsSaved() throws Exception {
        paymentHasOneMethod();
        sessionData.put("lang", "cy");

        String page = render(get(PAYMENT_URL));

        assertLanguageSelector(page, "Cymraeg", "en");
        assertThat(page).contains("Adolygu eich taliad");
    }

    @Test
    void shouldSwitchToWelshAndSaveTheChoice() throws Exception {
        paymentHasOneMethod();

        String page = render(get(PAYMENT_URL).param("lang", "cy"));

        assertLanguageSelector(page, "Cymraeg", "en");
        assertThat(sessionData).containsEntry("lang", "cy");
        verify(session).store();

        String nextPage = render(get(PAYMENT_URL));
        assertLanguageSelector(nextPage, "Cymraeg", "en");
    }

    @Test
    void shouldSwitchBackToEnglishAndSaveTheChoice() throws Exception {
        paymentHasOneMethod();
        sessionData.put("lang", "cy");

        String page = render(get(PAYMENT_URL).param("lang", "en"));

        assertLanguageSelector(page, "English", "cy");
        assertThat(sessionData).containsEntry("lang", "en");
        verify(session).store();

        String nextPage = render(get(PAYMENT_URL));
        assertLanguageSelector(nextPage, "English", "cy");
    }

    @Test
    void shouldKeepWelshAndSelectorOnValidationRerender() throws Exception {
        paymentHasMultipleMethods();
        sessionData.put("lang", "cy");

        String page = render(post(PAYMENT_URL));

        assertLanguageSelector(page, "Cymraeg", "en");
        assertThat(page)
                .contains("Sut ydych chi eisiau talu?")
                .contains("Mae yna broblem")
                .contains("Dewis dull talu");
    }
}