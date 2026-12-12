package com.woodpecker.engine.executor.utils;

import lombok.extern.slf4j.Slf4j;

import java.net.URLDecoder;
import java.net.URLEncoder;

import static java.nio.charset.StandardCharsets.UTF_8;

@Slf4j
public class ParserUtils {

    private ParserUtils() {
        throw new UnsupportedOperationException("Construct ParserUtils");
    }

    public static String encode(String str) {
        String rs = str;
        try {
            rs = URLEncoder.encode(str, UTF_8.toString());
        } catch (Exception e) {
            log.error("encode str exception!", e);
        }

        return rs;
    }

    public static String decode(String str) {
        String rs = str;
        try {
            rs = URLDecoder.decode(str, UTF_8.toString());
        } catch (Exception e) {
            log.error("decode str exception!", e);
        }

        return rs;
    }
}
