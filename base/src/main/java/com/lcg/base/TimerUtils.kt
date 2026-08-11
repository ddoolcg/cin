package com.lcg.base

/**
 * Created by prada on 2017/6/28.
 */

class TimerUtils {
    private var startTime: Long = 0 //开始记录时间 开始节点
    private var totalTime: Long = 0 //总时间
    private var isRecording = false //是否正在记录

    fun start() {
        if (!isRecording) {
            isRecording = true
            startTime = System.currentTimeMillis()
        }
    }

    fun pause() {
        if (isRecording) {
            isRecording = false
            totalTime += System.currentTimeMillis() - startTime
        }
    }

    fun reSet() {
        //重置总时间，做保存操作一定要在此方法之前
        isRecording = false
        totalTime = 0
    }

    fun getTotalTime(): Long {
        if (isRecording) {
            pause()
        }
        return totalTime
    }
}
