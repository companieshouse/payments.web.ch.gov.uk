package uk.gov.companieshouse.web.payments.configuration;

import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import uk.gov.companieshouse.common.web.internationalisation.ChSessionLocaleResolver;
import uk.gov.companieshouse.common.web.internationalisation.SessionProvider;

@Configuration
public class MessageConfig implements WebMvcConfigurer {

    @Bean("messageSource")
    public MessageSource messageSource() {
        var messageSource = new ResourceBundleMessageSource();

        // This will match the resources folder files that begin with 'messages'
        // e.g. messages_wl.properties, messages_fr.properties
        messageSource.setBasenames("locales/messages", "locales/common-messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    /**
     * Provides access to the current CH session.
     *
     * @return the shared session provider
     */
    @Bean
    public SessionProvider sessionProvider() {
        return new SessionProvider();
    }

    /**
     * Creates a locale resolver that reads the language preference from the
     * shared CH session, defaulting to English when no preference is present.
     *
     * @param sessionProvider the provider of the current CH session
     * @return the shared session locale resolver
     */
    @Bean
    public LocaleResolver localeResolver(SessionProvider sessionProvider) {
        return new ChSessionLocaleResolver(sessionProvider, Locale.ENGLISH);
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        var interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        // Ignore malformed values such as ?lang=<script> instead of returning a 500 error page.
        interceptor.setIgnoreInvalidLocale(true);
        return interceptor;
    }

    /**
     * Registers language switching, excluding the health check.
     *
     * @param registry the interceptor registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor())
                .excludePathPatterns("/payments-web/healthcheck");
    }
}