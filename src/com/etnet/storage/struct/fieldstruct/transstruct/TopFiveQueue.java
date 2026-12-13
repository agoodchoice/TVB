package com.etnet.storage.struct.fieldstruct.transstruct;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Used in TransQueue. To store the top five block code.
 * 
 * @classname : TopFiveQueue.java
 * @author : Chris
 * @version :
 * @date : 2009-12-16
 */

public class TopFiveQueue {

    public static void main(String[] args) {

    }

    List<TopFiveStruct> topFiveQueue = new ArrayList();

    public void addToTopQueue(TopFiveStruct topFive) {
        if (topFiveQueue.size() < 5) {
            topFiveQueue.add(topFive);
        } else {
            TopFiveStruct fewestStruct = getFewestStruct();
            if (fewestStruct.compareTo(topFive) >= 1 && !includePrice(topFive.getPrice())) {
                topFiveQueue.set(4, topFive);
            }
        }
        Collections.sort(topFiveQueue);
    }

    public boolean includePrice(int price) {
        for (int i = 0; i < topFiveQueue.size(); i++) {
            if (price == topFiveQueue.get(i).getPrice()) {
                return true;
            }

        }
        return false;
    }

    public TopFiveStruct get(int i) {
        return topFiveQueue.get(i);
    }

    public TopFiveStruct getFewestStruct() {
        return topFiveQueue.get(topFiveQueue.size() - 1);
    }

    public List<TopFiveStruct> getTopFiveQueue() {
        return topFiveQueue;
    }

    public int size() {
        return topFiveQueue.size();
    }
}
