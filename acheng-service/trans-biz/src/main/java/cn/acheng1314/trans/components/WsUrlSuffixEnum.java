package cn.acheng1314.trans.components;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WsUrlSuffixEnum {

    ATS("/ats/?isLast=0"),
    JH("/juhe/?isLast=0"),
    RASR("/rasr/");
//    ATS(":8004"),
//    JH(":8005"),
//    RASR(":8006");
    private final String path;
}
