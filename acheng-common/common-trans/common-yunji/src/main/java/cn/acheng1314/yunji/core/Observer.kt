package cn.acheng1314.yunji.core

interface Observer<T : Any> {

    fun update(msg: T)
}