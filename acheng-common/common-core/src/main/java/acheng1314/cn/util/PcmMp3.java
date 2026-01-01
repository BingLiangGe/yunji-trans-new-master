package acheng1314.cn.util;

import javazoom.spi.mpeg.sampled.file.MpegAudioFileReader;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

public class PcmMp3 {

    /**
     * mp3转Pcm
     *
     * @param mp3
     * @return
     */
    public static byte[] mp3ToPcm(byte[] mp3) {
        try {
            //读取音频文件的类
            MpegAudioFileReader mp = new MpegAudioFileReader();
            AudioInputStream in = mp.getAudioInputStream(new ByteArrayInputStream(mp3));
            AudioFormat baseFormat = in.getFormat();

            //设定输出格式为pcm格式的音频文件
            AudioFormat targetFormat = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                    baseFormat.getSampleRate(),
                    16,
                    baseFormat.getChannels(),
                    baseFormat.getChannels() * 2,
                    baseFormat.getSampleRate(),
                    false);

            //输出到音频
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(targetFormat, in);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            int ch;
            while ((ch = audioInputStream.read()) != -1) {
                outputStream.write(ch);
            }
            outputStream.flush();
            in.close();
            outputStream.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}