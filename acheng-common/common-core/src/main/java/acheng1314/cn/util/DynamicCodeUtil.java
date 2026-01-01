package acheng1314.cn.util;


import lombok.Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * 动态码生成工具
 */
public class DynamicCodeUtil {

    private static final String[] dictionary = new String[]{
            "1", "2", "3", "4", "5", "6", "7", "8", "9", "a",
            "b", "c", "d", "e", "f", "g", "h", "i", "j", "k",
            "l", "m", "n", "o", "p", "q", "r", "s", "t", "u",
            "v", "w", "x", "y", "z",
            "A", "B", "C", "D", "E", "F", "G", "H", "I", "J",
            "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T",
            "U", "V", "W", "X", "Y", "Z",
    };

    /**
     * 秘钥长度
     */
    private static final int keyLength = 200;

    /**
     * 秘钥取位数组长度
     */
    private static final int arrayLength = 5;

    /**
     * 校验速度（0-1ms）
     *
     * @param code             校验码
     * @param key              秘钥串
     * @param keyLocationGroup 秘钥串位置组（用于在秘钥串中找到校验码）
     * @return
     */
    public static boolean check(String code, String key, List<Integer[]> keyLocationGroup) {
        Random random = new Random();
        do {
            int size = keyLocationGroup.size();
            int index = size > 1 ? random.nextInt(size - 1) : 0;
            Integer[] locations = keyLocationGroup.remove(index);
            StringBuilder builder = new StringBuilder();
            for (Integer i : locations) builder.append(key.charAt(i));
            if (code.equals(builder.toString())) return true;
        } while (keyLocationGroup.size() != 0);
        return false;
    }

    /**
     * 生成秘钥与动态码组
     * 生成速度（50-60ms）
     *
     * @param groupLength 动态码组长度
     * @return
     */
    public static KeyGroups make(int groupLength) {
        Random random = new Random();
        KeyGroups keyGroups = new KeyGroups();
        List<Integer[]> list = new ArrayList<>();
        keyGroups.setKey(genderKey(random));
        for (int i = 0; i < groupLength; i++) list.add(makeLocationGroup(random));
        keyGroups.setKeyLocationGroup(list);
        return keyGroups;
    }

    /**
     * 生成秘钥
     *
     * @return
     */
    private static String genderKey(Random random) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < keyLength; i++) stringBuilder.append(dictionary[random.nextInt(dictionary.length)]);
        return stringBuilder.toString();
    }

    /**
     * 生成一次取位数组值
     *
     * @return
     */
    private static Integer[] makeLocationGroup(Random random) {
        boolean flag = false;
        Integer[] arr = new Integer[arrayLength];
        do {
            for (int i = 0; i < arrayLength; i++) arr[i] = random.nextInt(keyLength - 1);
            if (Arrays.stream(arr).distinct().count() == arrayLength) flag = true;
        } while (!flag);
        return arr;
    }

    @Data
    public static class KeyGroups {

        /**
         * 秘钥
         */
        private String key;

        /**
         * 秘钥位置组
         */
        private List<Integer[]> keyLocationGroup;

    }

}
