package cn.acheng1314.alefen.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AleFenUpTTSVoicesRequest {

    private final String languageCode;

    private final int voiceId;
}