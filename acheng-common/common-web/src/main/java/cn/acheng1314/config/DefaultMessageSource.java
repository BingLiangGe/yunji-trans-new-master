package cn.acheng1314.config;


import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.context.support.ResourceBundleMessageSource;

public class DefaultMessageSource extends ResourceBundleMessageSource {
    // ~ Constructors
    // ===================================================================================================

    public DefaultMessageSource() {
        setBasename("i18n.messages");
    }

    // ~ Methods
    // ========================================================================================================

    public static MessageSourceAccessor getAccessor() {
        return new MessageSourceAccessor(new DefaultMessageSource());
    }
}