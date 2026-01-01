package cn.acheng1314.operator.annotations.validator;

import cn.acheng1314.operator.annotations.CheckEnumParam;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.lang.reflect.Method;

public class EnumParamValidator implements ConstraintValidator<CheckEnumParam, String> {

    private Class<?> clazz;

    private String methodName;

    @Override
    public void initialize(CheckEnumParam constraintAnnotation) {
        this.clazz = constraintAnnotation.clazz();
        this.methodName = constraintAnnotation.methodName();
    }

    @SneakyThrows
    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if (StringUtils.isBlank(value)) {
            return true;
        }
        Method checkCode = clazz.getMethod(methodName, String.class);
        Object obj = checkCode.invoke(clazz, value);
        if (null != obj) {
            return true;
        }
        return false;
    }
}
