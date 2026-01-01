package cn.acheng1314.im.message;

import lombok.Data;

import java.io.Serializable;

@Data
public class BaseMessage implements Serializable {

    private String event;

}
