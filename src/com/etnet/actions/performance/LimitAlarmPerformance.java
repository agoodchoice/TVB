package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;

/**
 * @classname : LimitAlarmPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-9
 */
public class LimitAlarmPerformance extends ScreenPerformance {

    public LimitAlarmPerformance(ScreenPerformance performance) {
        new AddSubDecorator(performance);
    }
}
