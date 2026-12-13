package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;
import com.etnet.actions.performance.decorator.LeftRightDecorator;
import com.etnet.actions.performance.decorator.UpDownDecorator;

/**
 * @classname : SectorPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-11-29
 */
public class SectorPerformance extends ScreenPerformance {
    public SectorPerformance(ScreenPerformance performance) {
        super(performance);
        new UpDownDecorator(new LeftRightDecorator(new DivideDecorator(new AddSubDecorator(new DecimalDecorator(
                performance)))));
    }
}
