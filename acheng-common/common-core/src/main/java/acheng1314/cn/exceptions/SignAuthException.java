package acheng1314.cn.exceptions;

import acheng1314.cn.constants.SignErrorCodeEnum;
import lombok.Getter;

/**
 * 验证失败异常
 */
@Getter
public class SignAuthException extends RuntimeException {


    private final SignErrorCodeEnum signErrorCodeEnum;

    public SignAuthException(SignErrorCodeEnum signErrorCodeEnum) {
        super(signErrorCodeEnum.getMsg());
        this.signErrorCodeEnum = signErrorCodeEnum;
    }
}
