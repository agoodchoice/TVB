package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;

/**
 * @classname : BrokerListPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class BrokerListPerformance extends ScreenPerformance {
    public BrokerListPerformance(ScreenPerformance performance) {
        super(performance);
        new AddSubDecorator(performance);
    }
}
