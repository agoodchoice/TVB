package com.etnet.utilities;

import java.util.List;
import java.util.Vector;

/**
 * It's a list will be locked if size = 0;
 * 
 * @classname : Queue.java
 * @author : Chris
 * @version :
 * @date : 2009-12-9
 */

public class Queue implements Cloneable {
    List m_list = new Vector();
    // Vector v = new Vector();
    boolean isRunning = true;

    @Override
    public synchronized Object clone() {
        try {
            Queue v = (Queue) super.clone();
            return v;
        } catch (CloneNotSupportedException e) {
            // this shouldn't happen, since we are Cloneable
            throw new InternalError();
        }
    }

    public synchronized Object dequeue() throws InterruptedException {
        int size = m_list.size();
        Object o = null;

        if (!isRunning) {
            return null;
        }

        if (size == 0) {
            wait();
        }
        /*
         * if(!isRunning) { return null; }
         */

        if (m_list != null && m_list.size() > 0) {
            o = m_list.remove(0);
        }
        return o;
    }

    public synchronized Object dequeue(long lWaitIntervals) throws InterruptedException {
        int size = m_list.size();
        Object o = null;

        if (!isRunning) {
            return null;
        }

        if (size == 0) {
            System.out.println("{sys} WAit QFG_SD+V2E+W^RTVS#ARY@#DHAHG$6HHJ@##4DDSFSD$%^$HSh" + lWaitIntervals);
            wait(lWaitIntervals);
        }
        /*
         * if(!isRunning) { return null; }
         */

        if (m_list.size() > 0) {
            o = m_list.remove(0);
        }
        return o;
    }

    public synchronized void destroy() {
        isRunning = false;
        m_list.clear();
        m_list = null;
        notifyAll();
    }

    public synchronized void enqueue(Object item) {
        if (isRunning) {
            m_list.add(item);
        } else {
            if (m_list != null) {
                m_list.add(null);
            }
        }
        notifyAll();
    }

    public synchronized int size() {
        int size = 0;
        if (m_list.size() != 0) {
            size = m_list.size();
        }
        return size;
    }
}