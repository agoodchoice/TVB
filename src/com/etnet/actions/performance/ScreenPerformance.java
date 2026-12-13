package com.etnet.actions.performance;

import java.awt.Container;

import com.etnet.actions.performance.decorator.StartFnDecorator;
import com.etnet.ui.comm.Screen;

/**
 * @classname : ScreenPerformance.java
 * @author : chris
 * @version :
 * @data : 2010-11-29
 */
public class ScreenPerformance implements Performance {
    public Screen focusPanel;
    public Container owner;

    // public ScreenPerformance(JPanel focusPanel){
    // this.focusPanel = focusPanel;
    // }
    //
    public ScreenPerformance() {

    }

    public ScreenPerformance(Screen focusPanel, Container owner) {
        this.focusPanel = focusPanel;
        this.owner = owner;
    }

    public ScreenPerformance(ScreenPerformance performance) {

        new StartFnDecorator(performance);
    }
}
