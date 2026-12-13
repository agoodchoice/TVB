package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;

public class ShHkQuotePerformance extends ScreenPerformance {
    public ShHkQuotePerformance(ScreenPerformance performance) {
        super(performance);
        new AddSubDecorator(new DecimalDecorator(new DivideDecorator(performance)));
    }
}
