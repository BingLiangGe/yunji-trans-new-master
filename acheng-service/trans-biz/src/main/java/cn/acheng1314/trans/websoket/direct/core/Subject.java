package cn.acheng1314.trans.websoket.direct.core;

import cn.acheng1314.trans.websoket.direct.core.model.MessageInfo;

import java.util.ArrayList;
import java.util.List;

public class Subject {

    //存放观察者
    private final List<Observer> observers = new ArrayList<>();

    //订阅观察者
    public Subject attach(Observer ob) {
        observers.add(ob);
        return this;
    }

    //设置数据
    public void setMsg(MessageInfo msg) {
        this.notify(msg);
    }

    //更新数据
    private void notify(MessageInfo msg) {
        for (Observer observer : this.observers) {
            observer.update(msg);
        }
    }
}
