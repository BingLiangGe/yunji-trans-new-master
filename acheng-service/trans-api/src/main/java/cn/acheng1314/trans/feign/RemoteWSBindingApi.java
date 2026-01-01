package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.WebSocketBinding;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(contextId = "remoteWSBindingApi", value = "acheng-trans")
public interface RemoteWSBindingApi {
    @PostMapping("ws/binding/bind")
    ResponseWrap<String> bind(@RequestBody WebSocketBindingAddDTO dto);

    @PostMapping("ws/binding/unBind")
    ResponseWrap<String> unBind(@RequestBody WSBindingRemoveDTO dto);

    @PostMapping("ws/binding/pages")
    ResponseWrap<IPage<WebSocketBinding>> page(@RequestBody WSBindingPageDTO dto);

    @PostMapping("ws/binding/serverList")
    ResponseWrap<List<String>> serverList();

    @PostMapping("ws/binding/update")
    ResponseWrap<String> update(@RequestBody WSBindingUpdateDTO dto);

    @PostMapping("ws/binding/query")
    ResponseWrap<WebSocketBinding> query(@RequestBody WSBindingQueryDTO dto);
}
