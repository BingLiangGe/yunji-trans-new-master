package acheng1314.cn.util;

import acheng1314.cn.constants.PasswordConstants;

public class YunJiPasswordEncoder {

    public static String encode(CharSequence charSequence) {
        return EncryptUtils.encryptPassword((String) charSequence, PasswordConstants.SALT);
    }

    public static boolean matches(CharSequence charSequence, String s) {
        return EncryptUtils.checkPwd(s, PasswordConstants.SALT, (String) charSequence);
    }
}
