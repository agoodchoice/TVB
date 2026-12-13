package com.etnet.ui.miq.mednewsbar.newsticker;

import java.util.List;

import javax.swing.DefaultComboBoxModel;

import com.etnet.storage.struct.newsstruct.NewsInfo;

/**
 * @classname : NewsListModel.java
 * @author : chris
 * @version :
 * @data : 2011-4-7
 */

public class MedNewsModel extends DefaultComboBoxModel {

    List<NewsInfo> infoList;
    
    public Object getElementAt(int index) {
    	NewsInfo info = null;
    	
    	if(infoList != null && index < infoList.size()) {
    		info = infoList.get(index);
    	}
    	
        return info;
    }

    public synchronized void setInfoList(List<NewsInfo> infoList) {
        this.infoList = infoList;
        removeAllElements();
        for (int i = 0; i < infoList.size(); i++) {
            NewsInfo info = (NewsInfo) infoList.get(i);
            addElement(info);
        }
    }

    public void fireContentsChanged() {
        super.fireContentsChanged(this, 0, super.getSize() - 1);
    }
}
