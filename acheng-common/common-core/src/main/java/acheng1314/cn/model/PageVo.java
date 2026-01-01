package acheng1314.cn.model;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class PageVo<S> implements Serializable {

    private List<S> data;

    private Long pageNum;

    private Long pageSize;

    private Long total;

    public static <T> PageVo<T> convert(IPage<T> page) {
        PageVo<T> vo = new PageVo<>();
        vo.setData(page.getRecords());
        vo.setPageNum(page.getCurrent());
        vo.setPageSize(page.getSize());
        vo.setTotal(page.getTotal());
        return vo;
    }

    public static <T> PageVo<T> convert(List<T> list, Long pageNum, Long pageSize, Long total) {
        PageVo<T> vo = new PageVo<>();
        vo.setData(list);
        vo.setPageNum(pageNum);
        vo.setPageSize(pageSize);
        vo.setTotal(total);
        return vo;
    }
}
