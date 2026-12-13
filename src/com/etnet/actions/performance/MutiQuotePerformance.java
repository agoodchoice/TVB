package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;
import com.etnet.actions.performance.decorator.LeftRightDecorator;
import com.etnet.actions.performance.decorator.UpDownDecorator;

/**
 * @classname : MutiQuotePerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class MutiQuotePerformance extends ScreenPerformance {
    public MutiQuotePerformance(ScreenPerformance performance) {
        super(performance);
        new LeftRightDecorator(new UpDownDecorator(new AddSubDecorator(new DecimalDecorator(new DivideDecorator(
                performance)))));
    }
}
