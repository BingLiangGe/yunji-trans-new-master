package cn.acheng1314.iflytek.responce;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApiResponse {

    private int ok;
    private int err_no;
    private String failed;
    private String data;
}