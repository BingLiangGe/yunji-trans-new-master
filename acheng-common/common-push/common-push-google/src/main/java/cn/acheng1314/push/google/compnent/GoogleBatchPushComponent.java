package cn.acheng1314.push.google.compnent;

import cn.acheng1314.push.google.GooglePushServer;
import cn.acheng1314.push.google.model.GooglePushDelayed;
import cn.acheng1314.push.google.model.GooglePushModel;
import com.github.houbb.heaven.util.util.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class GoogleBatchPushComponent {

    @Autowired
    private BatchPushConsumer batchPushConsumer;

    //单次批量推送最大支持数量为500
    private final static int PUSH_MAX_NUM = 450;

    //批量推送任务队列
    private final DelayQueue<GooglePushDelayed> queue = new DelayQueue<>();

    public void addAndRun(GooglePushModel model) {

        if (CollectionUtils.isEmpty(model.getTokens())){
            return;
        }

        if (model.getTokens().size() < PUSH_MAX_NUM) {
            queue.add(new GooglePushDelayed(model, 1, TimeUnit.SECONDS));
        } else {
            List<GooglePushDelayed> grouping = grouping(model);
            queue.addAll(grouping);
        }

        batchPushConsumer.run(() -> {
            if (checkNum()) {
                batchPushConsumer.shutdown();
                return;
            }
            try {
                GooglePushModel pushModel = getTask().getModel();
                List<String> fails = GooglePushServer.batchSendMessage(pushModel.getTokens(), pushModel.getMessage(), pushModel.getTitle(), pushModel.getImgUrl(), pushModel.getData());
                //记录失败次数并重发
                if (CollectionUtil.isNotEmpty(fails) && pushModel.getTimes() <= 3) {
                    pushModel.setTokens(fails);
                    pushModel.setTimes(pushModel.getTimes() + 1);
                    addAndRun(pushModel);
                }
            } catch (InterruptedException e) {
                log.info("获取推送任务失败");
            }
        }, 1, TimeUnit.SECONDS);

    }

    public GooglePushDelayed getTask() throws InterruptedException {
        return queue.take();
    }

    public boolean checkNum() {
        return queue.size() <= 0;
    }

    //推送数量切成多段
    private List<GooglePushDelayed> grouping(GooglePushModel model) {
        List<String> tokens = model.getTokens();
        List<GooglePushDelayed> result = new ArrayList<>();
        int index = PUSH_MAX_NUM;
        GooglePushModel pushModel;
        for (int i = 0; i < tokens.size(); i += PUSH_MAX_NUM) {
            if (i + PUSH_MAX_NUM > tokens.size()) {
                index = tokens.size() - 1;
            }
            pushModel = new GooglePushModel();
            BeanUtils.copyProperties(model, pushModel);
            pushModel.setTokens(tokens.subList(i, i + index));
            result.add(new GooglePushDelayed(pushModel, 10, TimeUnit.SECONDS));
        }
        return result;
    }
}
