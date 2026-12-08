package com.data.woodpecker.api.exception;

import com.woodpecker.core.constant.WoodpeckerConstants;
import com.woodpecker.core.entity.ResultMap;
import com.woodpecker.core.enums.Status;
import com.woodpecker.core.exception.WoodpeckerServerException;
import com.woodpecker.core.utils.TokenManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 全局异常处理器。
 * 统一将异常转换为 ResultMap 响应；token 失效/为空时返回 PLEASE_LOGIN，并尽量刷新 token。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @Resource
    private TokenManager tokenManager;

    @ExceptionHandler(WoodpeckerServerException.class)
    public ResponseEntity<ResultMap> woodpeckerServerExceptionHandler(WoodpeckerServerException e,
                                                                     HttpServletRequest request) {
        log.error("WoodpeckerServerException:", e);
        ResultMap resultMap = new ResultMap(tokenManager);
        Status status = e.getStatus();

        if (Status.INVALID_TOKEN.equals(status) || Status.TOKEN_IS_NULL_ERROR.equals(status)) {
            return ResponseEntity.ok(new ResultMap().fail(Status.PLEASE_LOGIN.getCode())
                    .message(Status.PLEASE_LOGIN.getMsg()));
        }

        if (!Objects.isNull(status)) {
            resultMap.fail(status.getCode());
        } else {
            resultMap.fail();
        }
        tryRefreshToken(request, resultMap);
        resultMap.message(e.getMessage());
        return ResponseEntity.ok(resultMap);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ResultMap> constraintViolationExceptionHandler(Exception e, HttpServletRequest request) {
        log.error("ConstraintViolationException:", e);
        ResultMap resultMap = new ResultMap(tokenManager);
        resultMap.fail();
        tryRefreshToken(request, resultMap);
        resultMap.message(buildValidFailMessage((ConstraintViolationException) e));
        return ResponseEntity.ok(resultMap);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResultMap> methodArgumentNotValidExceptionHandler(Exception e, HttpServletRequest request) {
        log.error("MethodArgumentNotValidException:", e);
        ResultMap resultMap = new ResultMap(tokenManager);
        resultMap.fail();
        tryRefreshToken(request, resultMap);
        resultMap.message(buildValidFailMessage((MethodArgumentNotValidException) e));
        return ResponseEntity.ok(resultMap);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResultMap> commonExceptionHandler(Exception e, HttpServletRequest request) {
        log.error("Exception:", e);
        ResultMap resultMap = new ResultMap(tokenManager);
        resultMap.fail();
        tryRefreshToken(request, resultMap);
        resultMap.message(e.getMessage());
        return ResponseEntity.ok(resultMap);
    }

    private void tryRefreshToken(HttpServletRequest request, ResultMap resultMap) {
        try {
            String token = request.getHeader(WoodpeckerConstants.TOKEN_HEADER_STRING);
            if (!StringUtils.hasText(token)) {
                token = (String) request.getAttribute(WoodpeckerConstants.TOKEN_HEADER_STRING);
                if (!StringUtils.hasText(token)) {
                    token = request.getParameter(WoodpeckerConstants.TOKEN_HEADER_STRING);
                }
            }
            if (StringUtils.hasText(token) && tokenManager != null) {
                resultMap.put("token", tokenManager.refreshToken(token));
            }
        } catch (Exception ex) {
            log.debug("Token refresh skipped: {}", ex.getMessage());
        }
    }

    private String buildValidFailMessage(ConstraintViolationException violationException) {
        Set<ConstraintViolation<?>> constraintViolationSet = violationException.getConstraintViolations();
        StringBuilder messageBuilder = new StringBuilder();
        if (CollectionUtils.isEmpty(constraintViolationSet)) {
            return messageBuilder.append("invalid param").toString();
        }
        Iterator<ConstraintViolation<?>> iterator = constraintViolationSet.iterator();
        while (iterator.hasNext()) {
            ConstraintViolation<?> next = iterator.next();
            messageBuilder.append(next.getMessage());
            if (iterator.hasNext()) {
                messageBuilder.append(System.lineSeparator());
            }
        }
        return messageBuilder.toString();
    }

    private String buildValidFailMessage(MethodArgumentNotValidException notValidException) {
        BindingResult bindingResult = notValidException.getBindingResult();
        List<ObjectError> errorList = bindingResult.getAllErrors();
        StringBuilder messageBuilder = new StringBuilder();
        if (CollectionUtils.isEmpty(errorList)) {
            return messageBuilder.append("invalid param").toString();
        }
        Iterator<ObjectError> iterator = errorList.iterator();
        while (iterator.hasNext()) {
            ObjectError next = iterator.next();
            messageBuilder.append(next.getDefaultMessage());
            if (iterator.hasNext()) {
                messageBuilder.append(System.lineSeparator());
            }
        }
        return messageBuilder.toString();
    }
}
