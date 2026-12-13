package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;

/**
 * @classname : SingleQuotePerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class SingleQuotePerformance extends ScreenPerformance {
    public SingleQuotePerformance(ScreenPerformance performance) {
        super(performance);
        new AddSubDecorator(new DecimalDecorator(new DivideDecorator(performance)));
    }
}
