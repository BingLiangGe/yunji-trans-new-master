package cn.acheng1314.admin.security.config;

import acheng1314.cn.util.EncryptUtils;
import acheng1314.cn.util.MD5;
import cn.acheng1314.config.SaltConfig;
import com.github.houbb.heaven.util.secrect.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class YunJiPasswordEncoder implements PasswordEncoder {

    @Autowired
    private SaltConfig saltConfig;

    @Override
    public String encode(CharSequence charSequence) {
        return EncryptUtils.encryptPassword((String) charSequence, saltConfig.getSalt());
    }

    @Override
    public boolean matches(CharSequence charSequence, String s) {
        return EncryptUtils.checkPwd(s, saltConfig.getSalt(), (String) charSequence);
    }

    public static void main(String[] args) {
        String s = "123456";
        YunJiPasswordEncoder yunJiPasswordEncoder = new YunJiPasswordEncoder();
        String md5 = MD5.MD5Encode(s);
        System.out.println(md5);
        SaltConfig saltConfig = new SaltConfig();
        saltConfig.setSalt("b934d55bd7120e5d");
        yunJiPasswordEncoder.saltConfig = saltConfig;
        System.out.println(yunJiPasswordEncoder.encode(md5));
    }
}
