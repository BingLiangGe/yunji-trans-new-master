package acheng1314.cn.util;

import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.exceptions.BusinessException;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.ByteBuffer;

public class AudioUtil {

    /**
     * 音频文件流的byte[],转换为double[]
     *
     * @param bytes 音频文件流的byte[]
     * @return
     */
    public static double[] byteArrayToDoubleArray(byte[] bytes) {
        ByteBuffer reader = ByteBuffer.wrap(bytes);
        double[] audioData;
        //如果是奇数的话给数组加1
        if (bytes.length % 2 == 0) {
            audioData = new double[bytes.length / 2];
        } else {
            audioData = new double[bytes.length / 2 + 1];
        }
        for (int i = 0; i < audioData.length; i++) {
            audioData[i] = reader.getShort();
        }
        return audioData;
    }

    /**
     * 音频文件流的double[],转换为byte[]
     *
     * @param doubles 音频文件流的double[]
     * @return
     */
    public static byte[] doubleArrayToByteArray(double[] doubles) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            for (double item : doubles) {
                long value = Double.doubleToRawLongBits(item);
                byte[] byteRet = new byte[8];
                for (int i = 0; i < 8; i++) {
                    byteRet[i] = (byte) ((value >> 8 * i) & 0xff);
                }
                outputStream.write(byteRet);
            }
            return outputStream.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        throw new BusinessException("静音检测，结果集收集失败");
    }

    /**
     * 获取音频时长
     * 如果是静音检测的切片后的音频不存在音频头，因此无法识别为音频文件。
     * 需要将切片后的音频流格式化为音频文件流。
     * 例如：PCM流，给加上WAV头，才能够使用该方法获取该音频的时间
     *
     * @param audioByteArray 文件流（必须是标准音频文件流）
     * @return
     */
    public static double audioTime(byte[] audioByteArray){
//        Clip clip = AudioSystem.getClip();
//        AudioInputStream ais = AudioSystem.getAudioInputStream(new ByteArrayInputStream(audioByteArray));
//        clip.open(ais);
//        return clip.getMicrosecondLength() / 1000000D;
        double byteBySecond = AudioRateEnum.RATE_16000.getRate() * 16 / 8D;
        return BigDecimal.valueOf((audioByteArray.length - 44) / byteBySecond).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
    }
}
