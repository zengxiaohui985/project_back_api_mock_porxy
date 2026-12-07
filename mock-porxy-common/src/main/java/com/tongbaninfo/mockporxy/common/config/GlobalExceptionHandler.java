package com.tongbaninfo.mockporxy.common.config;

import com.tongbaninfo.commons.enums.ResponseCodeEnum;
import com.tongbaninfo.commons.model.context.Response;
import com.tongbaninfo.framework.exception.BusinessException;
import com.tongbaninfo.mockporxy.common.util.CustomDateEditor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 拦截全局异常
 *
 * @author wyh
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    private static final String EXDATETIME = "DateTime";
    private static final String EXSTR = " `java.lang.Integer` from String";

    @ExceptionHandler
    @ResponseBody
    public Response<String> defaultErrorHandler(HttpServletRequest request, Exception ex) {
        String message = "操作失败!";
        if (ex instanceof MethodArgumentNotValidException) {
            message = ((MethodArgumentNotValidException) ex).getBindingResult().getFieldErrors().stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .collect(Collectors.joining(";"));
        } else if (ex instanceof IllegalArgumentException || ex instanceof IllegalStateException
                || ex instanceof BusinessException) {
            message = ex.getMessage();
        }
        log.error("---GlobalException--->uri:{}}", request.getRequestURI(), ex);
        return Response.error(ResponseCodeEnum.FAIL, message);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class})
    @ResponseBody
    public Response<String> dateTimeParseException(HttpServletRequest request, Exception ex) {
        String message = "操作失败!";
        if (ex.getMessage().contains(EXDATETIME)) {
            message = "时间、日期不合法";
        } else {
            if (ex.getMessage().contains(EXSTR)) {
                message = "数字类型不合法";
            }
        }
        log.error("---GlobalException--->uri:{}}", request.getRequestURI(), ex);
        return Response.error(ResponseCodeEnum.FAIL, message);
    }

    @InitBinder
    public void initDataBinder(WebDataBinder binder) {
        binder.registerCustomEditor(LocalDateTime.class, new CustomDateEditor());
    }
}
