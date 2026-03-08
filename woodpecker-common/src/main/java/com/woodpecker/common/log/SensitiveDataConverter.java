package com.woodpecker.common.log;

import com.woodpecker.common.utils.PasswordFilterUtils;

import java.util.regex.Pattern;

import ch.qos.logback.classic.pattern.MessageConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

/**
 * sensitive data log converter
 */
public class SensitiveDataConverter extends MessageConverter {

    /**
     * dataSource sensitive param
     */
    public static final String DATASOURCE_PASSWORD_REGEX = "(?<=(\\\\\"password\\\\\":\\\\\")).*?(?=(\\\\\"))";

    /**
     * dataSource sensitive param
     */
    public static final String DATASOURCE_PASSWORD_REGEX_1 = "(?<=(\"password\":\")).*?(?=(\"))";

    /**
     * password pattern
     */
    public static final Pattern PWD_PATTERN = Pattern.compile(DATASOURCE_PASSWORD_REGEX);

    /**
     * password pattern
     */
    public static final Pattern PWD_PATTERN_1 = Pattern.compile(DATASOURCE_PASSWORD_REGEX_1);

    @Override
    public String convert(ILoggingEvent event) {

        // get original log
        String requestLogMsg = event.getFormattedMessage();
        // desensitization log
        return PasswordFilterUtils.convertPassword(PWD_PATTERN, requestLogMsg);
    }

}
