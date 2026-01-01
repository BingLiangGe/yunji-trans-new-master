package com.yunji.utils;


import com.yunji.common.enums.ResultEnum;
import com.yunji.common.vo.ResultVO;

public class ResultUtil {


    public static ResultVO success(String token, Object object) {
        ResultVO resultVO = success(object);

        resultVO.setToken(token);
        resultVO.setResult(object);
        return resultVO;
    }

    public static ResultVO success(Object object) {
        ResultVO resultVO = new ResultVO(ResultEnum.SUCCESS);
        resultVO.setResult(object);
        return resultVO;
    }

    public static ResultVO success() {
        return success(null);
    }
//    public static ResultVO success(String token) {
//        ResultVO resultVO= new ResultVO(ResultEnum.SUCCESS);
//        resultVO.setToken(token);
//        return resultVO;
//    }


    public static ResultVO error() {

        return error(ResultEnum.ERROR);
    }

    public static ResultVO error(ResultEnum resultEnum) {
        return error(resultEnum.getCode(), resultEnum.getMessage());
    }

    public static ResultVO error(Integer code, String msg) {
        ResultVO resultVO = new ResultVO();
        resultVO.setCode(code);
        resultVO.setMsg(msg);
        return resultVO;
    }
}
