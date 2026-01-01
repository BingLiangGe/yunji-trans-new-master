package acheng1314.cn.model;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;

import java.io.Serializable;
import java.util.List;

/**
 * 使用懒汉单例的多线程创建多个对象的特性，解决外部大量new关键字
 *
 * @param <T>
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ResponseWrap<T> implements Serializable, Operator<T> {
    private Integer code = 200;
    private String msg = "OK";

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private T data = null;


    private ResponseWrap() {
    }

    public static <T> ResponseWrap<T> instance() {
        return new ResponseWrap<T>();
    }

    public ResponseWrap<T> wrap(T data, String msg) {
        if (null == data) {
            return notFound();
        }
        if (data instanceof HttpStatus) {
            return initHttpCode((HttpStatus) data, msg);
        }
        if (data instanceof Exception) {
            return exception((Exception) data);
        }

        return ok(data, msg);
    }

    public ResponseWrap<List<T>> wrap(List<T> data, String msg) {
        return list(data, msg);
    }

    public ResponseWrap<PageVo<T>> wrap(IPage<T> data, String msg) {
        return coverToPage(data, msg);
    }

    public ResponseWrap<T> fail(T data, String msg) {
        return fail(msg);
    }

    public ResponseWrap<T> fail(String msg) {
        return notFound(msg);
    }

    public String toJSONString() {
        return JSON.toJSONString(this);
    }
}
