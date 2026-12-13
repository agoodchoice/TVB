package com.etnet.ui.miq.mednewsbar.newsticker;

import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Map;

import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.plaf.basic.BasicComboPopup;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.miq.mednewsbar.MedNewsBarScreen;

/**
 * @classname : NewsCombobox.java
 * @author : chris
 * @version :
 * @data : 2011-4-7
 */
public class MedNewsCombobox extends IQComboBox {

    private MedNewsModel model;
    private ListCellRenderer renderer;
    private MedNewsBarScreen parent;
    private MedNewsDataAccess dataAccess;
    private MedNewsCombUI ui;

    public MedNewsCombobox(MedNewsBarScreen parent) {
        this.parent = parent;
        initUI();
    }

    protected void initUI() {
        model = new MedNewsModel();
        renderer = new MedNewsListRenderer(parent);
        dataAccess = new MedNewsDataAccess(model);
        ui = new MedNewsCombUI();
        this.setModel(model);
        this.setRenderer(renderer);
        this.setUI(ui);
        JList list = ui.getPopup().getList();
        list.addMouseListener(new MouseListener() {
            public void mouseClicked(MouseEvent event) {
                // Object item = model.getSelectedItem();
                // if (item != null) {
                // NewsInfo info = (NewsInfo) item;
                // Map map = IQController.getInstance().getParamMap(IQClient.NEWS_ID);
                // map.put(StaticConst.SCREENPARAM_NEWSID, info.getNewsID());
                // map.put(StaticConst.SCREENPARAM_NEWSTYPE, info.getNewsType());
                // IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
                // }
            }

            public void mousePressed(MouseEvent event) {
                // Object item = model.getSelectedItem();
                // if (item != null) {
                // NewsInfo info = (NewsInfo) item;
                // Map map = IQController.getInstance().getParamMap(IQClient.NEWS_ID);
                // map.put(StaticConst.SCREENPARAM_NEWSID, info.getNewsID());
                // map.put(StaticConst.SCREENPARAM_NEWSTYPE, info.getNewsType());
                // IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
                // }
            }

            public void mouseEntered(MouseEvent e) {
            }

            public void mouseExited(MouseEvent e) {
            }

            public void mouseReleased(MouseEvent e) {
                Object item = model.getSelectedItem();
                if (item != null) {
                    NewsInfo info = (NewsInfo) item;
                    Map map = IQController.getInstance().getParamMap(IQClient.NEWS_ID);
                    map.put(StaticConst.SCREENPARAM_NEWSID, info.getNewsID());
                    map.put(StaticConst.SCREENPARAM_NEWSTYPE, info.getNewsType());
                    IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
                }

            }
        });
        this.setMaximumRowCount(10);
    }

    public void update(DataStruct obj) {
        if (obj != null) {
            boolean needUpdate = dataAccess.update(obj);
            model.fireContentsChanged();
            // if(needUpdate){
            // validate();
            // repaint();
            // setSelectedIndex(0);
            // }
        }
    }

    public void firePopupMenuWillBecomeVisible() {
        int maxHight = 0;
        BasicComboPopup comboPopup = (BasicComboPopup) getUI().getAccessibleChild(this, 0);
        maxHight = comboPopup.getHeight();
        if (maxHight == 0) {
            maxHight = comboPopup.getPreferredSize().height;
        }
        comboPopup.setLocation(getLocationOnScreen().x, getLocationOnScreen().y - maxHight);
        super.firePopupMenuWillBecomeVisible();
    }

    public void clearData() {
        dataAccess.clearData();
    }

    public void setFont() {
        ((MedNewsListRenderer) renderer).setFont();
        
        // added by Rocky to fix the font size in MIQ's news bar; different jre with different init steps. 
        Font newsDateTimeFont = ResManager.getFont("NewsDateTimeFont"); // 12 font size by default 
        this.setBaseFont(newsDateTimeFont);
    }

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        if (renderer != null)
            ((MedNewsListRenderer) renderer).setFont(font);
    }

}
