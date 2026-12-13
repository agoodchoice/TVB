package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;
import com.etnet.actions.performance.decorator.LeftRightDecorator;
import com.etnet.actions.performance.decorator.UpDownDecorator;

/**
 * @classname : PortfolioPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-11-29
 */
public class PortfolioPerformance extends ScreenPerformance {

    public PortfolioPerformance(ScreenPerformance performance) {
        super(performance);
        new DivideDecorator(new AddSubDecorator(new LeftRightDecorator(new UpDownDecorator(new DecimalDecorator(
                performance)))));

    }

}
