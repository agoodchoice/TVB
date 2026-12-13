package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.DivideDecorator;

/**
 * @classname : FutureDepthPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class FutureDepthPerformance extends ScreenPerformance {
    public FutureDepthPerformance(ScreenPerformance performance) {
        super(performance);
        new DivideDecorator(performance);
    }

}
