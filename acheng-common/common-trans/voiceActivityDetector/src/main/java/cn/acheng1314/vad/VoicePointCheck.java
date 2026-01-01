package cn.acheng1314.vad;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.AudioUtil;
import acheng1314.cn.util.Pcm2Wav;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import be.tarsos.dsp.SilenceDetector;
import be.tarsos.dsp.io.TarsosDSPAudioFloatConverter;
import be.tarsos.dsp.io.TarsosDSPAudioFormat;
import cn.acheng1314.vad.model.SlicesModel;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * 静音检测
 */
@Slf4j
public class VoicePointCheck {

    private int limitTime = 80;

    private List<byte[]> list = new LinkedList<>();

    private Long lastTime = null;

    private CallBack callBack;

    private ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

    private VoicePointCheck() {

    }

    /**
     * 设置静音超时时间
     *
     * @param limitTime
     */
    public VoicePointCheck limitTime(int limitTime) {
        this.limitTime = limitTime;
        return this;
    }

    public static VoicePointCheck instance() {
        return new VoicePointCheck();
    }

    /**
     * 声音回调
     */
    public interface CallBack {
        void callBack(SlicesModel model);
    }

    private void add(byte[] bytes) {
        if (null == byteArrayOutputStream) {
            byteArrayOutputStream = new ByteArrayOutputStream();
        }
        try {
            byteArrayOutputStream.write(bytes);
            if (byteArrayOutputStream.size() > 20480) {
                byte[] array = byteArrayOutputStream.toByteArray();
                byteArrayOutputStream.reset();
                check(array);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 切片音频结束时间
    private BigDecimal end = BigDecimal.ZERO;

    private void check(byte[] bytes) {
        list.add(bytes);

        long tmp = System.currentTimeMillis();

        if (null == lastTime) {
            lastTime = tmp;
        }
        // 去检验静音
        TarsosDSPAudioFormat tdspFormat = new TarsosDSPAudioFormat(16000, 16, 1, true, false);
        float[] voiceFloatArr = new float[bytes.length / tdspFormat.getFrameSize()];
        TarsosDSPAudioFloatConverter audioFloatConverter = TarsosDSPAudioFloatConverter.getConverter(tdspFormat);
        audioFloatConverter.toFloatArray(bytes.clone(), voiceFloatArr);
        SilenceDetector silenceDetector = new SilenceDetector();
        if (silenceDetector.isSilence(voiceFloatArr) && tmp - lastTime >= limitTime) {
            List<byte[]> list = this.list;
            this.list = new ArrayList<>();
            if (null != callBack) callback(list);
            lastTime = null;
        }
        bytes = null;
    }

    public void execute(byte[] bytes, CallBack callBack) {
        this.callBack = callBack;
        byte[] byteArr = new byte[512];
        ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);
        try {
            while (inputStream.read(byteArr) != -1) {
                add(byteArr);
                Thread.sleep(10);
            }
            end();
        } catch (Exception e) {
            log.error("vad识别异常：", e);
        }
    }

    private void callback(List<byte[]> list) {
        try (ByteArrayOutputStream callbackOut = new ByteArrayOutputStream()) {
            for (byte[] item : list) {
                callbackOut.write(item);
            }
            byte[] result = callbackOut.toByteArray();
            //切片时长
            double slicesDuration = AudioUtil.audioTime(result);
            //切片音频开始时间戳
            // 切片音频开始时间
            BigDecimal start = end;
            //切片音频结束时间戳
            end = end.add(BigDecimal.valueOf(slicesDuration)).setScale(2, BigDecimal.ROUND_HALF_UP);
            BigDecimal finalEnd = end;
            log.info("一句话切片完成，文件大小:{}", result.length);
            callBack.callBack(SlicesModel.Builder(AudioFormatEnum.PCM, result, slicesDuration, start.doubleValue(), finalEnd.doubleValue()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 停止
     */
    public void end() {
        byte[] array = byteArrayOutputStream.toByteArray();
        byteArrayOutputStream.reset();
        check(array);
        if (!CollectionUtils.isEmpty(this.list)) {
            List<byte[]> list = this.list;
            callback(list);
        }
        this.list = new ArrayList<>();
        lastTime = null;
        try {
            this.byteArrayOutputStream.flush();
            this.byteArrayOutputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws Exception {
        byte[] file2byte = FileUtil.file2byte("/Users/x-tan/Desktop/20200905062116.pcm");
        VoicePointCheck instance = VoicePointCheck.instance();
        instance.limitTime(800)
                .execute(file2byte, model -> {
                    try {
                        FileUtil.bytes2File(Pcm2Wav.parse(model.getBytes(), 16000), "/Users/x-tan/Desktop/" + System.currentTimeMillis() + ".wav");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    model.setBytes(null);
                    System.out.println(JSON.toJSONString(model));
                });
    }
}
