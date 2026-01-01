package cn.acheng1314.handler;

import acheng1314.cn.exceptions.AuthException;
import acheng1314.cn.exceptions.ParamsException;
import acheng1314.cn.model.ResponseWrap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 全局异常拦截处理
 */
@ControllerAdvice
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(value = Exception.class)
    @ResponseBody
    public ResponseWrap defaultErrorHandler(Exception e) {
        if (e instanceof ParamsException) {
            return ResponseWrap.instance().wrap(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        if (e instanceof AuthException){
            return ResponseWrap.instance().wrap(HttpStatus.METHOD_FAILURE, e.getMessage());
        }
        log.info("出现异常：", e);
        return ResponseWrap.instance().wrap(e, null);
    }

    /**
     * validation Exception
     *
     * @param exception
     * @return R
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    @ResponseStatus(HttpStatus.OK)
    public ResponseWrap handleBodyValidException(MethodArgumentNotValidException exception) {
        List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();
        log.error("参数绑定异常,ex = {}", fieldErrors.get(0).getDefaultMessage());
        return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, fieldErrors.get(0).getDefaultMessage());
    }
}
