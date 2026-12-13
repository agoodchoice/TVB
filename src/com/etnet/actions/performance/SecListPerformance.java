package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;

/**
 * @classname : SecListPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-9
 */
public class SecListPerformance extends ScreenPerformance {

    public SecListPerformance(ScreenPerformance performance) {
        super(performance);
        new AddSubDecorator((performance));
    }
}
