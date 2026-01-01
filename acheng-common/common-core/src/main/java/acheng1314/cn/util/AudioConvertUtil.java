package acheng1314.cn.util;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Slf4j
public enum AudioConvertUtil {

    INSTANCE;

    //文件临时存放地址
    private static final String path = System.getProperty("user.dir").concat("/convertFile/");

    private static final ExecutorService pool = Executors.newCachedThreadPool();


    /**
     * FFmpeg转换音频文件
     *
     * @param data              音频内容
     * @param sourceAudioFormat 转换前音频内容格式
     * @param targetAudioFormat 转换后音频内容格式
     * @param audioRate         转换后音频格式采样率
     * @return
     */
    public byte[] formatConvert(
            byte[] data
            , AudioFormatEnum sourceAudioFormat
            , AudioFormatEnum targetAudioFormat
            , AudioRateEnum audioRate
    ) {
        byte[] body = null;
        String endPath = path + new SimpleDateFormat("MM-dd").format(new Date()) + "/";
        String fileNamePrefix = SnowFlake.nextId() + "";
        String sourceFileName = fileNamePrefix.concat("." + sourceAudioFormat.getValue());
        String targetFileName = fileNamePrefix.concat("." + (targetAudioFormat.equals(AudioFormatEnum.OPUS_OGG) ? "ogg" : targetAudioFormat.getValue()));
        try {
            if (FileUtil.save(endPath, sourceFileName, data)) {
                String command;
                // 转换前音频转换为目标音频文件并设置采样率
                if (AudioFormatEnum.PCM.equals(targetAudioFormat))
                    command = String.format("ffmpeg -i %s -f s16le -ar %d -acodec pcm_s16le %s", endPath + sourceFileName, audioRate.getRate(), endPath + targetFileName);
                else if (AudioFormatEnum.OPUS_OGG.equals(targetAudioFormat)) {
                    command = String.format("ffmpeg -i %s -acodec libopus -ar %d %s", endPath + sourceFileName, audioRate.getRate(), endPath + targetFileName);}
                else {
                    command = String.format("ffmpeg -i %s -ar %d %s", endPath + sourceFileName, audioRate.getRate(), endPath + targetFileName);
                }
                //执行
                int n = execCommand(command);
                // 获取文件流
                if (n == 0) body = FileUtil.getFileByteArray(endPath, targetFileName);
            }
        } catch (Exception e) {
            log.error("文件类型转换失败", e);
        } finally {
            //删除转换的目标文件
            new Thread(() -> FileUtil.del(endPath, targetFileName)).start();
        }
        return body;
    }

    @SneakyThrows
    public static void main(String[] args) {
        byte[] bytes = FileUtil.file2byte("/Users/x-tan/Desktop/test.wav");
        long l = System.currentTimeMillis();
        byte[] bytes1 = AudioConvertUtil.INSTANCE.formatConvert(bytes, AudioFormatEnum.WAV, AudioFormatEnum.OPUS_OGG, AudioRateEnum.RATE_16000);
        System.out.println(System.currentTimeMillis() - l);
        FileUtil.bytes2File(bytes1, "/Users/x-tan/Desktop/test.ogg");
    }

    /**
     * 使用线程池异步执行FFmpeg转换
     *
     * @param command
     * @return
     */
    private int execCommand(String command) {
        Process process = null;
        Future<Integer> executeFuture = null;
        try {
            process = Runtime.getRuntime().exec(command);
            final Process p = process;
            //使用线程池防止Process阻塞
            executeFuture = pool.submit(() -> {
                p.waitFor();
                return p.exitValue();
            });
            //最多等待5秒转换
            return executeFuture.get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("java exec liunx command error -> ", e);
            return 1;
        } finally {
            if (executeFuture != null) {
                try {
                    executeFuture.cancel(true);
                } catch (Exception ignore) {
                }
            }
            if (process != null) {

                process.destroy();
            }
        }
    }
}
