package acheng1314.cn.util;

import acheng1314.cn.exceptions.ParamsException;
import org.apache.commons.lang3.StringUtils;

public class Assert {
    public static void check(boolean b, String msg) {
        if (b) {
            throw new ParamsException(msg);
        }
    }

    public static void isNull(Object obj, String msg) {
        if (null == obj) {
            throw new ParamsException(msg);
        }

        if (obj instanceof String && StringUtils.isBlank(obj.toString())) {
            throw new ParamsException(msg);
        }
    }
}
