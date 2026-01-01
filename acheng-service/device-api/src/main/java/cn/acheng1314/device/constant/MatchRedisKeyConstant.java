package cn.acheng1314.device.constant;

/**
 * 设备配对码redis常量
 */
public interface MatchRedisKeyConstant {

    //匹配码已使用池
    String MATCH_PAIR_CODE_USED = "MATCH_PAIR_CODE_USED";

    //匹配码未使用池
    String MATCH_PAIR_CODE_UNUSED = "MATCH_PAIR_CODE_UNUSED";

    //投屏码已使用池
    String SCREEN_PAIR_CODE_USED= "SCREEN_PAIR_CODE_USED";
}
