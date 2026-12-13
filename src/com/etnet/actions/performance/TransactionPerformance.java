package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;

/**
 * @classname : TransactionPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class TransactionPerformance extends ScreenPerformance {
    public TransactionPerformance(ScreenPerformance performance) {
        super(performance);
        new AddSubDecorator(new DivideDecorator(performance));
    }
}
