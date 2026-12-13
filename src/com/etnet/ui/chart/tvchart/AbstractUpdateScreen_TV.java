package com.etnet.ui.chart.tvchart;

import java.util.List;
import java.util.Map;

import com.etnet.ui.chart.tvchart.TVTabSetupDialog.TabType;
import com.etnet.ui.comm.AbstractUpdateScreen;
import com.etnet.ui.comm.IQPanel;


//public abstract class AbstractUpdateScreen extends Screen {
public abstract class AbstractUpdateScreen_TV extends AbstractUpdateScreen{
	
    public abstract void removeTVBLayerAllComponent();
    public abstract void modifyTabName(Map<String, Object> modifyTabMap, String tabName, int modifyIndex, boolean isCodeAsName);

    
	public AbstractUpdateScreen_TV() {
		 super();
	}
	
	public AbstractUpdateScreen_TV(Integer ID) {
		 super(ID);
	}
	
    public abstract void changeTab(int index);
    
    public abstract void removeTab(int clickIndex, int selectedIndex);
    public abstract void refreshTabName(List<Map<String, Object>> tabsList);
    public abstract void addTabToTVBLayer(IQPanel iqPanel);
    
    public abstract IQPanel removeTabInTVBLayer(String key, boolean b);
    public abstract void addDynamicNameTab(TabType tabType, String tabName);
    public abstract void addFixNameTab(TabType tabType, String tcName, String scName, String enName, String defaultCode);


}
