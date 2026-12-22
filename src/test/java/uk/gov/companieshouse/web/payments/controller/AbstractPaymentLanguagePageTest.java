package uk.gov.companieshouse.web.payments.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import uk.gov.companieshouse.session.Session;
import uk.gov.companieshouse.session.handler.SessionHandler;
import uk.gov.companieshouse.web.payments.interceptor.LoggingInterceptor;
import uk.gov.companieshouse.web.payments.interceptor.UserDetailsInterceptor;
import uk.gov.companieshouse.web.payments.model.Payment;
import uk.gov.companieshouse.web.payments.model.PaymentSummary;
import uk.gov.companieshouse.web.payments.service.payment.PaymentService;
import uk.gov.companieshouse.web.payments.util.PaymentMethodReadable;
import uk.gov.companieshouse.web.payments.util.PaymentStatus;

@SpringBootTest(properties = {
        "CHS_URL=https://chs.example.test",
        "DEVELOPER_URL=https://developer.example.test",
        "CHS_MONITOR_GUI_URL=https://monitor.example.test",
        "CDN_HOST=cdn.example.test",
        "PIWIK_URL=https://piwik.example.test",
        "PIWIK_SITE_ID=1",
        "CHS_PAYMENT_PRIVILEGE_API_KEY=test-key",
        "OTEL_EXPORTER_OTLP_ENDPOINT=http://localhost:4318",
        "management.opentelemetry.enabled=false"
})
abstract class AbstractPaymentLanguagePageTest {

    static final String PAYMENT_ID = "paymentId";
    static final String PAYMENT_URL = "/payments/" + PAYMENT_ID + "/pay";

    private static final Pattern LANGUAGE_SELECTOR = Pattern.compile(
            "<nav\\b[^>]*class=\"[^\"]*\\bgovuk-language-select\\b[^\"]*\""
                    + "[^>]*>(.*?)</nav>",
            Pattern.DOTALL);

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private PaymentService paymentService;

    @MockitoBean
    private LoggingInterceptor loggingInterceptor;

    @MockitoBean
    private UserDetailsInterceptor userDetailsInterceptor;

    @MockitoBean(name = "healthcheckSecurityFilterChain")
    private SecurityFilterChain healthcheckSecurityFilterChain;

    @MockitoBean(name = "webKeySecurityFilterChain")
    private SecurityFilterChain webKeySecurityFilterChain;

    MockMvc mockMvc;
    Map<String, Object> sessionData;
    Session session;

    private MockedStatic<SessionHandler> sessionHandler;

    @BeforeEach
    void setUpJourney() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        sessionData = new HashMap<>();
        session = mock(Session.class);

        when(session.getData()).thenReturn(sessionData);
        when(loggingInterceptor.preHandle(any(), any(), any())).thenReturn(true);
        when(userDetailsInterceptor.preHandle(any(), any(), any())).thenReturn(true);

        sessionHandler = mockStatic(SessionHandler.class);
        sessionHandler.when(SessionHandler::getSessionDataFromContext)
                .thenReturn(sessionData);
        sessionHandler.when(SessionHandler::getSessionFromContext)
                .thenReturn(session);
    }

    @AfterEach
    void closeSessionHandlerMock() {
        sessionHandler.close();
    }

    void paymentHasOneMethod() throws Exception {
        stubPayment(List.of(PaymentMethodReadable.GOVPAY.getPaymentMethod()));
    }

    void paymentHasMultipleMethods() throws Exception {
        stubPayment(List.of(
                PaymentMethodReadable.GOVPAY.getPaymentMethod(),
                PaymentMethodReadable.PAYPAL.getPaymentMethod()));
    }

    private void stubPayment(List<String> methods) throws Exception {
        var payment = new Payment("Example payment", "7.50", methods);
        var summary = new PaymentSummary();
        summary.setStatus(PaymentStatus.PAYMENT_STATUS_PENDING.paymentStatus());
        summary.setTotal("7.50");
        summary.setPayments(List.of(payment));

        when(paymentService.getPayment(PAYMENT_ID, false)).thenReturn(summary);
    }

    String render(MockHttpServletRequestBuilder request) throws Exception {
        var result = mockMvc.perform(request)
                .andExpect(status().isOk())
                .andReturn();

        return result.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    void assertNoLanguageSelector(String html) {
        assertThat(LANGUAGE_SELECTOR.matcher(html).find()).isFalse();
    }

    void assertLanguageSelector(String html, String currentLanguage, String otherLanguageTag) {
        var selector = LANGUAGE_SELECTOR.matcher(html);
        assertThat(selector.find()).as("language selector is present").isTrue();

        String selectorHtml = selector.group(1);
        assertThat(selectorHtml).contains("lang=" + otherLanguageTag);
        assertThat(selectorHtml).containsPattern(
                "(?s)<span\\b[^>]*aria-current=\"true\"[^>]*>\\s*"
                        + Pattern.quote(currentLanguage) + "\\s*</span>");
    }
}