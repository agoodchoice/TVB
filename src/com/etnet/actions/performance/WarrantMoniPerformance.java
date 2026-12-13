package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;
import com.etnet.actions.performance.decorator.LeftRightDecorator;
import com.etnet.actions.performance.decorator.UpDownDecorator;

/**
 * @classname : WarrantMoniPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class WarrantMoniPerformance extends ScreenPerformance {
    public WarrantMoniPerformance(ScreenPerformance performance) {
        super(performance);
        new UpDownDecorator(new AddSubDecorator(new LeftRightDecorator(new DivideDecorator(new DecimalDecorator(
                performance)))));
    }
}
