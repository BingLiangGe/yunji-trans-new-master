package cn.acheng1314.operator.annotations.validator;

import cn.acheng1314.operator.annotations.CheckExpireTime;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class ExpireTimeValidator implements ConstraintValidator<CheckExpireTime, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if (StringUtils.isBlank(value)) {
            return true;
        }
        if (value.length() == 21 && value.contains("-")) {
            String[] expireTimeStrs = value.split("-");
            if (expireTimeStrs.length < 2) {
                return false;
            }
            String beginTime = expireTimeStrs[0];
            String endTime = expireTimeStrs[1];
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd");
            try {
                LocalDateTime beginDate = LocalDate.parse(beginTime, formatter).atStartOfDay();
                LocalDateTime now = LocalDateTime.now().toLocalDate().atStartOfDay();
                if (beginDate.isBefore(now)) {
                    //检查过期时间，小于当前时间则返回false
                    return false;
                }
                LocalDate endDate = LocalDate.parse(endTime, formatter);
                boolean before = endDate.isBefore(beginDate.toLocalDate());
                boolean equal = endDate.isEqual(beginDate.toLocalDate());
                if (before || equal) {
                    return false;
                }
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }

}
