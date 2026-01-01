package cn.acheng1314.operator.annotations;

import cn.acheng1314.operator.annotations.validator.ExpireTimeValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Constraint(validatedBy = ExpireTimeValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CheckExpireTime {
    String message() default "时间格式不合法";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
