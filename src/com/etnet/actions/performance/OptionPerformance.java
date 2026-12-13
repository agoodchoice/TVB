package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;
import com.etnet.actions.performance.decorator.UpDownDecorator;

/**
 * @classname : OptionPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class OptionPerformance extends ScreenPerformance {
    public OptionPerformance(ScreenPerformance performance) {
        super(performance);
        new AddSubDecorator(new UpDownDecorator(new DivideDecorator(performance)));
    }
}
