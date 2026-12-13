package com.etnet.utilities;

import java.util.Collection;
import java.util.Vector;

/**
 * @classname : Stack.java
 * @author : chris
 * @version :
 * @data : 2010-7-6
 */
public class Stack<T> {

    private Vector<T> stack = new Vector<T>();
    private int size = 0;

    public Stack(int size) {
        this.size = size;
    }

    public synchronized void add(T o) {
        if (!contains(o)) {
            stack.add(0, o);
            if (stack.size() > this.size) {
                stack.remove(size);
            }
        }
    }

    public synchronized void addAll(Collection<T> c) {
        stack.addAll(c);
    }

    private boolean contains(T o) {
        boolean contains = false;
        if (stack != null && stack.size() != 0) {
            for (int i = 0; i < stack.size(); i++) {
                if (stack.get(i).toString().equals(o.toString())) {
                    stack.remove(i);
                    stack.add(0, o);
                    return true;
                }
            }
        }
        return contains;
    }

    public int size() {
        return this.size;
    }

    public Vector<T> getVector() {
        return this.stack;
    }
}
