package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;

/**
 * @classname : FuturePerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class FuturePerformance extends ScreenPerformance {
    public FuturePerformance(ScreenPerformance performance) {
        super(performance);
        new DivideDecorator(new DecimalDecorator(performance));
    }
}
