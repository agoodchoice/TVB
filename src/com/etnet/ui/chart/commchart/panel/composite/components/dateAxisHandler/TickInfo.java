package com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler;

import java.util.ArrayList;
import java.util.List;

import org.jfree.chart.axis.DateTick;

import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.AbstractDateAxisHandler.TickRule;

public class TickInfo {

    private List<DateTick> firstRowTickList = new ArrayList<DateTick>();
    private List<DateTick> secondRowTickList = new ArrayList<DateTick>();
    private TickRule rule;
    
    public TickRule getRule() {
        return rule;
    }

    public void setRule(TickRule rule) {
        this.rule = rule;
    }

    public List<DateTick> getFirstRowTickList() {
        return firstRowTickList;
    }

    public void setFirstRowTickList(List<DateTick> firstRowTickList) {
        this.firstRowTickList = firstRowTickList;
    }

    public List<DateTick> getSecondRowTickList() {
        return secondRowTickList;
    }

    public void setSecondRowTickList(List<DateTick> secondRowTickList) {
        this.secondRowTickList = secondRowTickList;
    }
    
    public void clear(){
        firstRowTickList.clear();
        secondRowTickList.clear();
    }

}
