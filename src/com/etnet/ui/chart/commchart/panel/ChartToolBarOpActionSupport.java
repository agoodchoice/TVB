package com.etnet.ui.chart.commchart.panel;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import com.etnet.ui.chart.commchart.panel.composite.iface.IChartToolBarOpAction;

public class ChartToolBarOpActionSupport {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private List<IChartToolBarOpAction> actionList = new ArrayList<IChartToolBarOpAction>();
    private IChartToolBarOpAction proxyListnerSupport;

    public ChartToolBarOpActionSupport() {
        proxyListnerSupport = (IChartToolBarOpAction) Proxy
                .newProxyInstance(this.getClass().getClassLoader(), new Class[] { IChartToolBarOpAction.class },
                                  new InvocationHandler() {
                                      public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                                          for (int i = 0; i < actionList.size(); i++) {
                                              IChartToolBarOpAction listener = actionList.get(i);
                                              method.invoke(listener, args);
                                          }
                                          return null;
                                      }
                                  });
    }

    public IChartToolBarOpAction getFireSupport() {
        return this.proxyListnerSupport;
    }

    public void addOpChangeListener(IChartToolBarOpAction listener) {
        if (listener == null) {
            throw new NullPointerException("listener can't be null");
        }
        if (!this.actionList.contains(listener)) {
            actionList.add(listener);
        }
    }

    public boolean removeOpChangeListener(IChartToolBarOpAction listener) {
        return actionList.remove(listener);
    }

    public void clearListner() {
        this.actionList.clear();
    }
}
