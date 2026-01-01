package acheng1314.cn.util;

import java.util.Base64;

public interface Encrypt {
    /**
     * encrypt
     *
     * @param src
     * @return
     * @throws Exception
     */
    byte[] encrypt(byte[] src) throws Exception;

    /**
     * decrypt
     *
     * @param src
     * @return
     * @throws Exception
     */
    byte[] decrypt(byte[] src) throws Exception;

    /**
     * encrypt
     *
     * @param src
     * @param charset
     * @return
     * @throws Exception
     */
    default String encrypt(String src, String charset) throws Exception {
        byte[] srcBytes = src.getBytes(charset);
        byte[] enBytes = encrypt(srcBytes);
        return Base64.getEncoder().encodeToString(enBytes);
    }

    /**
     * decrypt
     *
     * @param src
     * @param charset
     * @return
     * @throws Exception
     */
    default String decrypt(String src, String charset) throws Exception {
        byte[] srcBytes = Base64.getDecoder().decode(src);
        byte[] deBytes = decrypt(srcBytes);
        return new String(deBytes, charset);
    }
}
