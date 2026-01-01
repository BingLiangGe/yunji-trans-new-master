package acheng1314.cn.model;

import acheng1314.cn.exceptions.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;

import java.util.List;

public interface Operator<T> {

    /**
     * 返回数据的异常封装
     */
    default ResponseWrap<T> exception(Exception throwable) {
        ResponseWrap<T> wrap = ResponseWrap.instance();
        wrap.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());

        wrap.setMsg(StringUtils.isBlank(throwable.getMessage()) ?
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() : throwable.getMessage());

        if (throwable instanceof NotFoundException) {
            return notFound(throwable.getMessage());
        }
        if (throwable instanceof ValidFailedException) {
            wrap.setCode(HttpStatus.BAD_REQUEST.value());
        }
        if (throwable instanceof UnauthorizedException) {
            wrap.setCode(HttpStatus.UNAUTHORIZED.value());
        }
        if (throwable instanceof ForbiddenException) {
            wrap.setCode(HttpStatus.FORBIDDEN.value());
        }
        if (throwable instanceof BusinessException) {
            wrap.setCode(HttpStatus.BAD_REQUEST.value());
        }
        return wrap;
    }

    /**
     * 未找到
     *
     * @return
     */
    default ResponseWrap<T> notFound() {
        return notFound(null);
    }

    /**
     * 未找到
     *
     * @param msg 提示内容
     * @return
     */
    default ResponseWrap<T> notFound(String msg) {
        ResponseWrap<T> wrap = ResponseWrap.instance();
        wrap.setCode(HttpStatus.NOT_FOUND.value());
        wrap.setMsg(StringUtils.isBlank(msg) ?
                HttpStatus.NOT_FOUND.getReasonPhrase() : msg);
        return wrap;
    }

    /**
     * 服务维护中！
     *
     * @return
     */
    default ResponseWrap<T> stopService() {
        ResponseWrap<T> wrap = ResponseWrap.instance();
        wrap.setCode(HttpStatus.SERVICE_UNAVAILABLE.value());
        wrap.setMsg("该服务暂时维护！");
        return wrap;
    }


    /**
     * 包装状态码
     *
     * @param httpStatus
     * @return
     */
    default ResponseWrap<T> initHttpCode(HttpStatus httpStatus, String msg) {
        ResponseWrap<T> wrap = ResponseWrap.instance();
        wrap.setCode(httpStatus.value());
        wrap.setMsg(StringUtils.isBlank(msg) ? HttpStatus.OK.getReasonPhrase() : msg);
        return wrap;
    }

    /**
     * 包装状态码
     *
     * @param code
     * @return
     */
    default ResponseWrap<T> init(Integer code, String msg) {
        ResponseWrap<T> wrap = ResponseWrap.instance();
        wrap.setCode(null == code ? HttpStatus.OK.value() : code);
        wrap.setMsg(StringUtils.isBlank(msg) ? HttpStatus.OK.getReasonPhrase() : msg);
        return wrap;
    }

    /**
     * 包装列表
     *
     * @param data
     * @param msg
     * @return
     */
    default ResponseWrap<PageVo<T>> coverToPage(IPage<T> data, String msg) {
        PageVo<T> vo = new PageVo<T>();
        vo.setData(data.getRecords());
        vo.setPageNum(data.getCurrent());
        vo.setPageSize(data.getSize());
        vo.setTotal(data.getTotal());

        ResponseWrap<PageVo<T>> wrap = ResponseWrap.instance();
        wrap.setCode(HttpStatus.OK.value());
        wrap.setMsg(StringUtils.isBlank(msg) ?
                HttpStatus.OK.getReasonPhrase() : msg);
        wrap.setData(vo);
        return wrap;
    }

    /**
     * 包装列表
     *
     * @param data
     * @return
     */
    default ResponseWrap<PageVo<T>> coverToPage(IPage<T> data) {
        return coverToPage(data, "成功");
    }

    /**
     * 包装列表
     *
     * @param data
     * @param msg
     * @return
     */
    default ResponseWrap<List<T>> list(List<T> data, String msg) {
        ResponseWrap<List<T>> wrap = ResponseWrap.instance();
        if (CollectionUtils.isEmpty(data)) {
            wrap.setCode(HttpStatus.NOT_FOUND.value());
            wrap.setMsg(HttpStatus.NOT_FOUND.getReasonPhrase());
        } else {
            wrap.setCode(HttpStatus.OK.value());
            wrap.setMsg(StringUtils.isBlank(msg) ?
                    HttpStatus.OK.getReasonPhrase() : msg);
            wrap.setData(data);
        }
        return wrap;
    }

    /**
     * 包装列表
     *
     * @param data
     * @return
     */
    default ResponseWrap<List<T>> list(List<T> data) {
        return list(data, "成功");
    }

    default ResponseWrap<T> ok(T data, String msg) {
        ResponseWrap<T> wrap = ResponseWrap.instance();
        wrap.setCode(HttpStatus.OK.value());
        wrap.setMsg(StringUtils.isBlank(msg) ? HttpStatus.OK.getReasonPhrase() : msg);
        if (data instanceof Boolean || Boolean.TRUE.equals(data) || Boolean.FALSE.equals(data)) {
            wrap.setData(null);
        } else {
            wrap.setData(data);
        }
        return wrap;
    }

    default ResponseWrap<T> ok(T data) {
        ResponseWrap<T> wrap = ResponseWrap.instance();
        wrap.setCode(HttpStatus.OK.value());
        wrap.setMsg("成功");
        wrap.setData(data);
        return wrap;
    }

    default ResponseWrap<T> ok() {
        ResponseWrap<T> wrap = ResponseWrap.instance();
        wrap.setCode(HttpStatus.OK.value());
        wrap.setMsg("成功");
        return wrap;
    }

}