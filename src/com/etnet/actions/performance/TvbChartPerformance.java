package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;

public class TvbChartPerformance extends ScreenPerformance {
    public TvbChartPerformance(ScreenPerformance performance) {
        super(performance);
        new DivideDecorator(new AddSubDecorator(new DecimalDecorator(performance)));
    }
}
