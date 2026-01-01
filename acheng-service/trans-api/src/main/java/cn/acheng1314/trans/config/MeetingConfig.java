package cn.acheng1314.trans.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.Serializable;

@Data
@Component
@ConfigurationProperties("meeting")
public class MeetingConfig implements Serializable {

    private String callbackurl;
}
