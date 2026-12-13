package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DecimalDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;
import com.etnet.actions.performance.decorator.LeftRightDecorator;
import com.etnet.actions.performance.decorator.UpDownDecorator;

public class ShHkCompanyInfoPerformance extends ScreenPerformance {
    public ShHkCompanyInfoPerformance(ScreenPerformance performance) {
        super(performance);
        new UpDownDecorator(new LeftRightDecorator(new DivideDecorator(new AddSubDecorator(new DecimalDecorator(
                performance)))));
    }
}
