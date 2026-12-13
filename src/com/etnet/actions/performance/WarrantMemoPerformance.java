package com.etnet.actions.performance;

import com.etnet.actions.performance.decorator.AddSubDecorator;
import com.etnet.actions.performance.decorator.DivideDecorator;

/**
 * @classname : WarrantMemoPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class WarrantMemoPerformance extends ScreenPerformance {
    public WarrantMemoPerformance(ScreenPerformance performance) {
        super(performance);
        new AddSubDecorator(new DivideDecorator(performance));
    }
}
