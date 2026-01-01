package cn.acheng1314.trans.translation.transfer.async.transfers.iflytek;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.util.Pcm2Wav;
import cn.acheng1314.iflytek.IflytekServer;
import cn.acheng1314.iflytek.util.SliceIdGenerator;
import cn.acheng1314.natives.components.OpusComponent;
import cn.acheng1314.trans.translation.common.model.params.IflytekParams;
import lombok.SneakyThrows;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.util.Arrays;

/**
 * @Title: 异步执行上传与合并任务
 * @Author: X-TAN
 * @Date: 2020/6/8 14:12
 */
@Component
public class IflytekAsyncTransferAsync {

    /**
     * 异步上传文件并且合并文件
     *
     * @param taskId  任务id
     * @param size    切片每片大小
     * @param data    需要转写的整个音频文件流
     * @param iParams api地址与认证参数
     */
    @Async
    @SneakyThrows
    public void uploadAndMerge(String fileName, String taskId, int size, byte[] data, IflytekParams iParams) {
        String[] split = fileName.split("\\.");
        // 分片上传文件
        int len;
        byte[] sliceData = new byte[size];

        ByteArrayInputStream bais;
        if (split[1].equals(AudioFormatEnum.OPUS.getValue())) {
            byte[] wav = Pcm2Wav.parse(OpusComponent.decode(data), AudioRateEnum.RATE_16000.getRate());
            bais = new ByteArrayInputStream(wav);
        } else
            bais = new ByteArrayInputStream(data);

        SliceIdGenerator sliceIdGenerator = new SliceIdGenerator();
        while ((len = bais.read(sliceData)) > 0) {
            if (bais.available() == 0) {
                sliceData = Arrays.copyOfRange(sliceData, 0, len);
            }
            IflytekServer.upload(iParams.getHost(), iParams.getAppId(), iParams.getSecretKey(), taskId, sliceIdGenerator.getNextSliceId(), sliceData);
        }

        // 合并文件
        IflytekServer.merge(iParams.getHost(), iParams.getAppId(), iParams.getSecretKey(), taskId);
    }

}
