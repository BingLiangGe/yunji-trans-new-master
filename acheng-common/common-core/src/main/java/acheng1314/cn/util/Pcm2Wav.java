package acheng1314.cn.util;

import com.baomidou.mybatisplus.core.toolkit.IOUtils;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.*;
import java.util.Arrays;

public class Pcm2Wav {

    /**
     * pcm 转 wav
     *
     * @param pcm
     * @param sampleRate 采样率
     * @throws Exception
     */
    public static byte[] parse(byte[] pcm, float sampleRate){
        int sampleSizeInBits = 16;
        int channels = 1;
        boolean signed = true;
        boolean bigEndian = false;
        AudioFormat af = new AudioFormat(sampleRate, sampleSizeInBits, channels, signed, bigEndian);
        ByteArrayOutputStream wavBaos = new ByteArrayOutputStream();
        AudioInputStream audioInputStream = new AudioInputStream(new ByteArrayInputStream(pcm), af, pcm.length);
        try {
            AudioSystem.write(audioInputStream, AudioFileFormat.Type.WAVE, wavBaos);
            audioInputStream.close();
            wavBaos.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }finally {
            IOUtils.closeQuietly(wavBaos);
        }

        return wavBaos.toByteArray();
    }

    /**
     * wav转pcm
     *
     * @param wav
     * @return
     */
    public static byte[] wavToPcm(byte[] wav) {
        try {
            //wav 和pcm的区别就是wav在pcm的前面多了44字节
            byte[] bytes = Arrays.copyOfRange(wav, 44, wav.length);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            baos.write(bytes);
            IOUtils.closeQuietly(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Convert an array of bytes into an array of 16-bit integers.
     * It's assumed the input array contains an even amount of bytes,
     * and for each pair of bytes, the first byte is the least-significant.
     *
     * @param pcmAudio the array to convert
     * @return the converted array
     */
    public static int[] convertPcmBytesTo16bitIntArray(byte[] pcmAudio)
    {
        int[] converted = new int[pcmAudio.length / 2];

        for(int i = 0; i < converted.length; i++)
        {
            /*
             * We convert 2 bytes to a 16 bit integer into the following manner:
             *
             * We assume big-endian, so the first bit is the highest value
             * (256) and the last bit is the lowest value (1).
             *
             * We also assume that the byte-pair the byte pair comes in least-
             * significant order. That is, byte 1 contains the bits for 2^0
             * to 2^7 and byte 2 contains the bits for 2^8 to 2^15.
             *
             * For this example, let's assume:
             *
             * b1: 0000 0001
             * b2: 0010 0000
             *
             * In order to create the integer, we first shift the second byte
             * 8 bits to the left (with b2 << 8). An example:
             *
             *           0010 0000 << 8 =
             * 0010 0000 0000 0000
             *
             * We then simply do inclusive OR on the resulting byte + 16 bit int
             *
             * b1: 0000 0000 0000 0001 (implicitly converted)
             * b2: 0010 0000 0000 0000
             *
             *  r: 0010 0000 0000 0001
             *
             * where r is now our converted 16 bit integer!
             */
            byte b1 = pcmAudio[i*2];
            byte b2 = pcmAudio[i*2+1];
            converted[i] = b1 | (b2 << 8);
        }

        return converted;
    }
}