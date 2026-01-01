package cn.acheng1314.operator.annotations;

import cn.acheng1314.operator.annotations.validator.EnumParamValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Constraint(validatedBy = EnumParamValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CheckEnumParam {

    String message() default "格式不合法";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    Class<?> clazz();

    String methodName() default "checkCode";
}
