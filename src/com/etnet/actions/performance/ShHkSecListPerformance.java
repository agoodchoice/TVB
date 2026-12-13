package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;

public class ShHkSecListPerformance extends ScreenPerformance {

    public ShHkSecListPerformance(ScreenPerformance performance) {
        super(performance);
        new AddSubDecorator(new DecimalDecorator(performance));
    }

}
