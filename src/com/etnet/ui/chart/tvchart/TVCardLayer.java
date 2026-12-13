package com.etnet.ui.chart.tvchart;

import java.util.ArrayList;
import java.util.List;

import com.etnet.ui.comm.IQLayer;
import com.etnet.ui.comm.IQPanel;

public class TVCardLayer extends IQLayer {

    private static final long serialVersionUID = 1L;
    private List<IQPanel> panelList = new ArrayList<IQPanel>();

    public synchronized int getLayerCount() {
        return layerMap.size();
    }

    public int getCurrentIndex() {
        return this.currIdx;
    }

    @Override
    public void addLayer(String key, IQPanel panel) {
        super.addLayer(key, panel);
        this.panelList.add(panel);
    }

    public void removeAllComponent() {
        this.removeAll();
        currIdx = 0;
        layerMap.clear();
        panelList.clear();
    }

    public synchronized IQPanel removeCard(String key, boolean isRemoveCurrIndex) {
        int tabId = Integer.parseInt(key);
        IQPanel panel = this.layerMap.get(key);
        if (panel != null && panel == super.getActivePanel() && isRemoveCurrIndex) {
            panel.inactive();
        }
        boolean isLast = tabId == this.panelList.size() - 1;
        boolean isOnlyOne = panelList.size() == 1;
        if (tabId < this.currIdx) {
            this.currIdx = this.currIdx - 1;
        } else if ((tabId == this.currIdx) && isLast && !isOnlyOne) {
            this.currIdx = this.currIdx - 1;
        }
        this.layerMap.clear();
        this.panelList.remove(tabId);
        this.removeAll();
        for (int i = 0; i < this.panelList.size(); i++) {
            super.addLayer(String.valueOf(i), this.panelList.get(i));
        }
        this.revalidate();
        if (currIdx >= 0 && currIdx < this.panelList.size()) {
            this.cardLayout.show(this, String.valueOf(this.currIdx));
            if (currIdx < this.panelList.size() && isRemoveCurrIndex) {
                this.panelList.get(currIdx).active();
            }
        }
        return panel;
    }

    public IQPanel getPanel(String key) {
        return this.layerMap.get(key);
    }
}
