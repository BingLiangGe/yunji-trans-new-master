package cn.acheng1314.trans.translation.common.enums;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.microsoft.utils.Gender;
import com.google.cloud.texttospeech.v1.SsmlVoiceGender;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Title: TTS音频男女声发声
 * @Author: X-TAN
 * @Date: 2020/5/13 11:24
 * @Version: 1.0
 */
@Getter
@AllArgsConstructor
public enum TTSGenderEnum {

    /**
     * 男
     */
    MAN(SsmlVoiceGender.MALE, Gender.Male, 1,106),

    /**
     * 女
     */
    WOMAN(SsmlVoiceGender.FEMALE, Gender.Female, 0, 103);

    private final SsmlVoiceGender google;

    private final String microsoft;

    private final Integer youDao;

    private final Integer baidu;

    /**
     * 获取性别
     *
     * @param name
     * @return
     */
    public static TTSGenderEnum getTTSGenderEnum(String name) {
        return Stream.of(TTSGenderEnum.values()).filter(item -> item.name().equals(name)).findFirst().orElseThrow(() -> new BusinessException("无法匹配：" + name));
    }
}
