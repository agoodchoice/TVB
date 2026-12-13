package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;
import com.etnet.actions.performance.decorator.LeftRightDecorator;

/**
 * @classname : NewsPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-11-29
 */
public class NewsPerformance extends ScreenPerformance {

    public NewsPerformance(ScreenPerformance performance) {
        super(performance);
        new LeftRightDecorator(new DecimalDecorator(new AddSubDecorator(new DivideDecorator(performance))));
    }

}
