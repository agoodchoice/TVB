package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;
import com.etnet.actions.performance.decorator.LeftRightDecorator;
import com.etnet.actions.performance.decorator.UpDownDecorator;

/**
 * @classname : SetupPerformance.java
 * @author : Kenneth
 * @version :
 * @data : 2014-04-07
 */
public class SetupPerformance extends ScreenPerformance {
    public SetupPerformance(ScreenPerformance performance) {
        super(performance);
        new UpDownDecorator(new LeftRightDecorator(new DivideDecorator(new AddSubDecorator(new DecimalDecorator(
                performance)))));
    }
}
