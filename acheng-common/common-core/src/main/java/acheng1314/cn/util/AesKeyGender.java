package acheng1314.cn.util;


import acheng1314.cn.exceptions.ValidFailedException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * AES秘钥组生成工具
 */
@Slf4j
public class AesKeyGender {

    private static final String[] dictionary = new String[]{
            "1", "2", "3", "4", "5", "6", "7", "8", "9", "a",
            "b", "c", "d", "e", "f", "g", "h", "i", "j", "k",
            "l", "m", "n", "o", "p", "q", "r", "s", "t", "u",
            "v", "w", "x", "y", "z",
            "A", "B", "C", "D", "E", "F", "G", "H", "I", "J",
            "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T",
            "U", "V", "W", "X", "Y", "Z"
//            "_", "-", "/", "!", "@", "#", "$", "%", "^", "&",
//            "*", "+", "=", ".", ",", "?", "<", ">", "~"
    };

    private static final String errorChar = "�";

    /**
     * 秘钥长度
     */
    private static final int length = 16;

    /**
     * @return
     */
    public static String check(String str, List<JSONObject> aesGroup) throws ValidFailedException {
        Random random = new Random();
        try {
            do {
                int size = aesGroup.size();
                int index = size > 1 ? random.nextInt(size - 1) : 0;
                JSONObject aes = aesGroup.remove(index);
                String s = AesUtils.decryptCbcMode(str, aes.getString("key"), aes.getString("iv"));
                if (StringUtils.isNotBlank(s) && !s.contains(errorChar)) return s;
            } while (aesGroup.size() != 0);
            throw new ValidFailedException("解密失败");
        } catch (Exception e) {
            log.error("解密异常：", e);
            throw new ValidFailedException("解密失败");
        }
    }

    /**
     * @return
     */
    public static List<JSONObject> make(int groupLength) {
        List<JSONObject> list = new ArrayList<>();
        for (int i = 0; i < groupLength; i++) list.add(makeLocationGroup());
        return list;
    }

    /**
     * 生成秘钥
     *
     * @return
     */
    public static String genderKey(int len) {
        StringBuilder stringBuilder = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < len; i++) stringBuilder.append(dictionary[random.nextInt(dictionary.length - 1)]);
        return stringBuilder.toString();
    }

    /**
     * 生成一次取位数组值
     *
     * @return
     */
    private static JSONObject makeLocationGroup() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("key", genderKey(length));
        jsonObject.put("iv", genderKey(length));
        return jsonObject;
    }
}
