package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;

/**
 * @classname : IndexPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class IndexPerformance extends ScreenPerformance {
    public IndexPerformance(ScreenPerformance performance) {
        super(performance);
        new AddSubDecorator(new DivideDecorator(performance));
    }
}
