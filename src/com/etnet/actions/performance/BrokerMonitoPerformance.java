package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;
import com.etnet.actions.performance.decorator.UpDownDecorator;

/**
 * @classname : BrokerMonitoPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class BrokerMonitoPerformance extends ScreenPerformance {
    public BrokerMonitoPerformance(ScreenPerformance performance) {
        super(performance);
        new UpDownDecorator(new AddSubDecorator(new DivideDecorator(performance)));
    }
}
