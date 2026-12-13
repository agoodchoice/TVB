package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.DivideDecorator;

/**
 * @classname : DualFuturePerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class DualFuturePerformance extends ScreenPerformance {
    public DualFuturePerformance(ScreenPerformance performance) {
        super(performance);
        new DivideDecorator(performance);
    }

}
