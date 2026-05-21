package com.blog.listener;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import org.springframework.stereotype.Component;

/**
 * 在线人数统计监听器。
 * 基于 HTTP Session 生命周期：创建时 +1，销毁时 -1。
 * 所有操作加 synchronized 以保证多线程下的计数准确性。
 */
@Component
@WebListener
public class OnlineCountListener implements HttpSessionListener {

    private int count = 0;

    @Override
    public synchronized void sessionCreated(HttpSessionEvent se) {
        count++;
    }

    @Override
    public synchronized void sessionDestroyed(HttpSessionEvent se) {
        if (count > 0) count--;
    }

    public synchronized int getCount() {
        return count;
    }
}
