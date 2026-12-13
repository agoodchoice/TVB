package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;
import com.etnet.actions.performance.decorator.LeftRightDecorator;
import com.etnet.actions.performance.decorator.UpDownDecorator;

/**
 * @classname : CompinfoPerformance.java
 * @author : Kenneth
 * @version :
 * @data : 2012-12-12
 */
public class CompinfoPerformance extends ScreenPerformance {
    public CompinfoPerformance(ScreenPerformance performance) {
        super(performance);
        new UpDownDecorator(new LeftRightDecorator(new DivideDecorator(new AddSubDecorator(new DecimalDecorator(
                performance)))));
    }
}
