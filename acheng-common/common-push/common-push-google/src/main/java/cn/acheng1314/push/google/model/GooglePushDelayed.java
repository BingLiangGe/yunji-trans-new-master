package cn.acheng1314.push.google.model;

import lombok.Data;

import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

@Data
public class GooglePushDelayed implements Delayed {


    private long time;

    private GooglePushModel model;

    public GooglePushDelayed(GooglePushModel model, long time, TimeUnit unit) {
        this.model = model;
        this.time = System.currentTimeMillis() + (time > 0? unit.toMillis(time): 0);
    }

    private GooglePushDelayed() {
    }

    @Override
    public long getDelay(TimeUnit unit) {
        return this.time - System.currentTimeMillis();
    }

    @Override
    public int compareTo(Delayed delayed) {
        if (null == delayed) {
            return 0;
        }
        GooglePushDelayed googlePushDelayed = (GooglePushDelayed) delayed;
        if (this.time - googlePushDelayed.time < 0) {
            return 1;
        }
        return 0;
    }
}
