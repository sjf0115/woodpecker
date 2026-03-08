package com.woodpecker.common.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PasswordFilterUtils {

    /**
     * deal with sensitive log
     *
     * @param msg msg
     */
    public static String convertPassword(Pattern pwdPattern, final String msg) {

        String tempMsg = msg;

        if (StringUtils.isNotEmpty(tempMsg)) {
            tempMsg = passwordHandler(pwdPattern, tempMsg, false);
        }

        return tempMsg;
    }

    public static String convertPasswordToNULL(Pattern pwdPattern, final String msg) {

        String tempMsg = msg;

        if (StringUtils.isNotEmpty(tempMsg)) {
            tempMsg = passwordHandler(pwdPattern, tempMsg, true);
        }

        return tempMsg;
    }

    /**
     * password regex
     *
     * @param logMsg original log
     */
    private static String passwordHandler(Pattern pwdPattern, String logMsg, boolean convertToNull) {

        Matcher matcher = pwdPattern.matcher(logMsg);
        StringBuffer sb = new StringBuffer(logMsg.length());
        while (matcher.find()) {
            String password = matcher.group();
            String maskPassword = "";
            if (!convertToNull) {
                maskPassword = SensitiveLogUtils.maskDataSourcePwd(password);
            }
            matcher.appendReplacement(sb, maskPassword);
        }
        matcher.appendTail(sb);

        return sb.toString();
    }

}
