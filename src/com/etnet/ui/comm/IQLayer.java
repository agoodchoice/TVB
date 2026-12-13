package com.etnet.ui.comm;

import java.awt.CardLayout;
import java.awt.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.etnet.ui.chart.tvchart.TVDualChartPanel;
import com.etnet.ui.chart.tvchart.TVPortfolioPanel;
import com.etnet.ui.chart.tvchart.TVSingleChartPanel;

/**
 * This class subclass of IQPanel, <br>
 * it can add many IQPanels, and switch to every IQPanel.
 * 
 * @author IQ team
 */
public class IQLayer extends IQPanel {

    // index of current active panel
    protected int currIdx = 0;
    // this map store all IQPanels for the IQLayer
    protected final Map<String, IQPanel> layerMap = new HashMap<String, IQPanel>();
    protected CardLayout cardLayout = new CardLayout();

    public void regFieldsToScreen(boolean bSubmit) {
        getActivePanel().regFieldsToScreen(bSubmit);
    }

    public IQLayer() {
        setLayout(cardLayout);
    }

    /**
     * Add IQPanel into IQLayer.
     * 
     * @param key
     * @param panel
     */
    public void addLayer(String key, IQPanel panel) {
        layerMap.put(key, panel);
        this.add(key, panel);
    }

    @Override
    public void clearData() {
        Component comps[] = getComponents();
        IQPanel iqPanel = null;
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] instanceof IQPanel) {
                iqPanel = ((IQPanel) comps[i]);
                iqPanel.clearData();
            }
        }
    }

    @Override
    public void mappingFieldToComponent() {
        // do nothing here
    }

    @Override
    public void refresh(String fieldID, Object value) {
        // do nothing here
    }

    public Set<String> getAllLayers() {
    	Set<String>  set =layerMap .keySet();
    	return set;
    }
	
    public IQPanel getLayer(String key) {
    	IQPanel newPanel = (IQPanel) layerMap.get(key);
    	return newPanel;
    }
	
    /**
     * Switch the active panel of this IQLayer by according to newIdx.
     * 
     * @param newIdx
     *            the new active panel index
     */
    public void switchLayer(int newIdx) {
        if (currIdx == newIdx) {
            // return;
        }

        String key = newIdx + "";
        if (layerMap.containsKey(key) == false) {
            return;
        }

        IQPanel newPanel = (IQPanel) layerMap.get(key);
        IQPanel oldPanel = (IQPanel) layerMap.get(currIdx + "");
        if (newPanel == null) {
            return;
        }
        
        // System.err.println("~~~~oldPanel=" + oldPanel);
        boolean isNeedAlwaysActive = false;
        if(oldPanel instanceof TVSingleChartPanel) {
        	TVSingleChartPanel single = (TVSingleChartPanel)oldPanel;
        	if(single.isTV_Mode3) {
        		isNeedAlwaysActive = true;
        	}
        } else if(oldPanel instanceof TVDualChartPanel) {
        	TVDualChartPanel dual = (TVDualChartPanel)oldPanel;
        	if(dual.isTV_Mode3) {
        		isNeedAlwaysActive = true;
        	}
        } else {
        	isNeedAlwaysActive = false;
        }
        
        if(!isNeedAlwaysActive) {
        	oldPanel.setActive(false);
        	oldPanel.inactive();
            if(!newPanel.isActive()) {
     			newPanel.setActive(true);
            	newPanel.active();
            }
        } else {
        	oldPanel.setActive(false);
        	newPanel.setActive(true);
        	newPanel.active();
        }

        currIdx = newIdx;
        cardLayout.show(this, newIdx + "");
    }

    /**
     * Get current active panel of IQLayer, the active panel is a IQPanel.
     * 
     * @return current active panel
     */
    public IQPanel getActivePanel() {
        IQPanel panel = layerMap.get(currIdx + "");
        return panel;
    }

    public void setColor() {
        Component comps[] = getComponents();
        IQPanel iqPanel = null;
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] instanceof IQPanel) {
                iqPanel = ((IQPanel) comps[i]);
                iqPanel.setColor();
            }
        }
    }

    public void setFont() {
        Component comps[] = getComponents();
        IQPanel iqPanel = null;
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] instanceof IQPanel) {
                iqPanel = ((IQPanel) comps[i]);
                iqPanel.setFont();
                // iqPanel.invalidate();
            }
        }
    }

    public void setRatio(double ratio, double xRatio, double yRatio) {
        Component comps[] = getComponents();
        IQPanel iqPanel = null;
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] instanceof IQPanel) {
                iqPanel = ((IQPanel) comps[i]);
                if (!(comps[i] instanceof TVPortfolioPanel)) {
                	iqPanel.setFont();
                }
            }
        }
    }
    
    public void setText() {
        Component comps[] = getComponents();
        IQPanel iqPanel = null;
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] instanceof IQPanel) {
                iqPanel = ((IQPanel) comps[i]);
                iqPanel.setText();
            }
        }
    }
}
