package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;

public class ShHkTransactionPerformance extends ScreenPerformance {
    public ShHkTransactionPerformance(ScreenPerformance performance) {
        super(performance);
        new AddSubDecorator(new DivideDecorator(performance));
    }
}
