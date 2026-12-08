package com.woodpecker.core.utils;

import com.woodpecker.common.entity.TokenInfo;
import com.woodpecker.core.constant.WoodpeckerConstants;
import com.woodpecker.core.exception.WoodpeckerServerException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.CompressionCodecs;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 令牌管理器。
 * 基于 jjwt 0.9.1，claims 中携带用户名(un)/密码(up)/创建时间(ct)。
 * 配置项：jwt.token.secret / jwt.token.timeout / jwt.token.algorithm。
 */
@Slf4j
@Component
public class TokenManager {

    @Value("${jwt.token.secret:asdqwe}")
    private String tokenSecret;

    @Value("${jwt.token.timeout:8640000}")
    private Long timeout;

    @Value("${jwt.token.algorithm:HS256}")
    private String algorithm;

    public String generateToken(String username, String password) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(WoodpeckerConstants.TOKEN_USER_NAME, StringUtils.isEmpty(username) ? WoodpeckerConstants.EMPTY : username);
        claims.put(WoodpeckerConstants.TOKEN_USER_PASSWORD, StringUtils.isEmpty(password) ? WoodpeckerConstants.EMPTY : password);
        claims.put(WoodpeckerConstants.TOKEN_CREATE_TIME, System.currentTimeMillis());
        return generate(claims);
    }

    public String generateToken(TokenInfo tokenInfo) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(WoodpeckerConstants.TOKEN_USER_NAME, StringUtils.isEmpty(tokenInfo.getUsername()) ? WoodpeckerConstants.EMPTY : tokenInfo.getUsername());
        claims.put(WoodpeckerConstants.TOKEN_USER_PASSWORD, StringUtils.isEmpty(tokenInfo.getPassword()) ? WoodpeckerConstants.EMPTY : tokenInfo.getPassword());
        claims.put(WoodpeckerConstants.TOKEN_CREATE_TIME, System.currentTimeMillis());
        return generate(claims);
    }

    public String generateToken(String token, Long timeOutMillis) {
        Map<String, Object> claims = new HashMap<>();

        String username = getUsername(token);
        String password = getPassword(token);
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password)) {
            throw new WoodpeckerServerException("can not get the user info from token");
        }
        Long createTime = System.currentTimeMillis();
        claims.put(WoodpeckerConstants.TOKEN_USER_NAME, username);
        claims.put(WoodpeckerConstants.TOKEN_USER_PASSWORD, password);
        claims.put(WoodpeckerConstants.TOKEN_CREATE_TIME, createTime);

        return toTokenString(createTime, timeOutMillis, claims);
    }

    public String refreshToken(String token) {
        Claims claims = getClaims(token);
        claims.put(WoodpeckerConstants.TOKEN_CREATE_TIME, System.currentTimeMillis());
        return generate(claims);
    }

    public String generateToken(TokenInfo tokenInfo, Long timeOutMillis) {
        Map<String, Object> claims = new HashMap<>();
        Long createTime = System.currentTimeMillis();
        claims.put(WoodpeckerConstants.TOKEN_USER_NAME, StringUtils.isEmpty(tokenInfo.getUsername()) ? WoodpeckerConstants.EMPTY : tokenInfo.getUsername());
        claims.put(WoodpeckerConstants.TOKEN_USER_PASSWORD, StringUtils.isEmpty(tokenInfo.getPassword()) ? WoodpeckerConstants.EMPTY : tokenInfo.getPassword());
        claims.put(WoodpeckerConstants.TOKEN_CREATE_TIME, createTime);

        return toTokenString(createTime, timeOutMillis, claims);
    }

    public String generateContinuousToken(TokenInfo tokenInfo) {
        Map<String, Object> claims = new HashMap<String, Object>();
        claims.put(WoodpeckerConstants.TOKEN_USER_NAME, StringUtils.isEmpty(tokenInfo.getUsername()) ? WoodpeckerConstants.EMPTY : tokenInfo.getUsername());
        claims.put(WoodpeckerConstants.TOKEN_USER_PASSWORD, StringUtils.isEmpty(tokenInfo.getPassword()) ? WoodpeckerConstants.EMPTY : tokenInfo.getPassword());
        claims.put(WoodpeckerConstants.TOKEN_CREATE_TIME, System.currentTimeMillis());
        SignatureAlgorithm.valueOf(algorithm);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(claims.get(WoodpeckerConstants.TOKEN_USER_NAME).toString())
                .signWith(SignatureAlgorithm.valueOf(algorithm), tokenSecret.getBytes(StandardCharsets.UTF_8))
                .compressWith(CompressionCodecs.DEFLATE)
                .compact();
    }

    private String generate(Map<String, Object> claims) {
        return toTokenString(Long.parseLong(claims.get(WoodpeckerConstants.TOKEN_CREATE_TIME) + WoodpeckerConstants.EMPTY), timeout, claims);
    }

    public String toTokenString(Long createTime, Long timeOutMillis, Map<String, Object> claims) {

        long expiration = createTime + timeOutMillis * 1000;

        SignatureAlgorithm.valueOf(algorithm);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(null == claims.get(WoodpeckerConstants.TOKEN_USER_NAME) ? null : claims.get(WoodpeckerConstants.TOKEN_USER_NAME).toString())
                .setExpiration(new Date(expiration))
                .signWith(SignatureAlgorithm.valueOf(algorithm), tokenSecret.getBytes(StandardCharsets.UTF_8))
                .compressWith(CompressionCodecs.DEFLATE)
                .compact();
    }

    public String getUsername(String token) {
        String username = null;
        try {
            final Claims claims = getClaims(token);
            username = claims.get(WoodpeckerConstants.TOKEN_USER_NAME).toString();
        } catch (Exception e) {
            log.error("get username from token error : ", e);
        }
        return username;
    }

    public String getPassword(String token) {
        String password = null;
        try {
            final Claims claims = getClaims(token);
            password = claims.get(WoodpeckerConstants.TOKEN_USER_PASSWORD).toString();
        } catch (Exception e) {
            log.error("get password from token error : ", e);
        }
        return password;
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .setSigningKey(tokenSecret.getBytes(StandardCharsets.UTF_8))
                .parseClaimsJws(token.startsWith(WoodpeckerConstants.TOKEN_PREFIX) ?
                        token.substring(token.indexOf(WoodpeckerConstants.TOKEN_PREFIX) + WoodpeckerConstants.TOKEN_PREFIX.length()).trim() :
                        token.trim())
                .getBody();
    }

    public boolean validateToken(String token, String username, String password) {
        String tokenUsername = getUsername(token);
        String tokenPassword = getPassword(token);
        return (username.equals(tokenUsername) && password.equals(tokenPassword) && !(isExpired(token)));
    }

    private Date getCreatedDate(String token) {
        Date created = null;
        try {
            final Claims claims = getClaims(token);
            created = new Date((Long) claims.get(WoodpeckerConstants.TOKEN_CREATE_TIME));
        } catch (Exception e) {
            log.error("get create time from token error : ", e);
        }
        return created;
    }

    private Date getExpirationDate(String token) {
        Date expiration = null;
        try {
            final Claims claims = getClaims(token);
            expiration = claims.getExpiration();
        } catch (Exception e) {
            log.error("get expiration time from token error : ", e);
        }
        return expiration;
    }

    private Boolean isExpired(String token) {
        final Date expiration = getExpirationDate(token);
        return null != expiration && expiration.before(new Date(System.currentTimeMillis()));
    }

}
