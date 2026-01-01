package cn.acheng1314.yunji.core

class Subject {

    //存放观察者
    private var observers = ArrayList<Observer<Any>>()

    //订阅观察者
    fun attach(ob: Observer<Any>) {
        observers.add(ob)
    }

    //设置数据
    fun <T : Any> setMsg(msg: T) {
        this.notify(msg)
    }

    //更新数据
    private fun <T : Any> notify(msg: T) {
        for (iOb in this.observers) {
            iOb.update(msg)
        }
    }
}
