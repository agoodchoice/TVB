package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;
import com.etnet.actions.performance.decorator.UpDownDecorator;

/**
 * @classname : BrokerTransPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class BrokerTransPerformance extends ScreenPerformance {
    public BrokerTransPerformance(ScreenPerformance performance) {
        super(performance);
        new DecimalDecorator(new UpDownDecorator(new AddSubDecorator(new DivideDecorator(performance))));
    }
}
