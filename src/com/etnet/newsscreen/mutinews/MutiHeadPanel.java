package com.etnet.newsscreen.mutinews;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQImageLabel;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.translog.Util;

/**
 * @classname : QuarterHeadPanel.java
 * @author : chris
 * @version :
 * @data : 2010-12-14
 */
public class MutiHeadPanel extends IQPanel {
    IQComboBox comboBox;
    private ComboBoxModel comboBoxModel;
    private IQButton viewBtn;
//    private IQButton zoominBtn;
//    private IQButton zoomoutBtn;
    private IQImageLabel zoominBtn = new IQImageLabel();
    private IQImageLabel zoomoutBtn = new IQImageLabel();

    private IQViewPortControlBar controlBar;
    private boolean enableLock;
    // private boolean isLockerAction;

    MutiNewsScreen parent;
    String posViewTarget;

    private ImageIcon zoomInIc = ResManager.getIcon(StaticConst.ICON_ZOOM_IN_MUTI);
    private ImageIcon zoomOutIc = ResManager.getIcon(StaticConst.ICON_ZOOM_OUT_MUTI);
    double autoResizeRatio = IQController.getInstance().monitorRatio;
    ImageIcon zoomOutIc1 =new ImageIcon();
    ImageIcon zoomInIc1 =new ImageIcon();

    public MutiHeadPanel(MutiNewsScreen parent, IQViewPortControlBar controlBar, boolean enableLock,
            String posViewTarget) {
        this.parent = parent;
        this.controlBar = controlBar;
        this.posViewTarget = posViewTarget;
        this.enableLock = enableLock;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private void createGUI() {
        comboBox = new IQComboBox();
        comboBoxModel = new ComboBoxModel();

        comboBox.setModel(comboBoxModel);
        comboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = comboBox.getSelectedIndex();
                    parent.changeState(index);
                }
            }
        });
        
        viewBtn = new IQButton(ResManager.getText("MutiNews.NewsWindow"));
//        zoominBtn = new IQButton(zoomInIc1);
//        zoomInIc1. setImage(zoomInIc.getImage()
//                .getScaledInstance(Math.max((int) (zoomInIc.getIconWidth() * autoResizeRatio), 1),
//                                   Math.max((int) (zoomInIc.getIconHeight() * autoResizeRatio), 1),
//                                   Image.SCALE_DEFAULT));
        
        zoominBtn.setImageDigitalResize(true);
        zoominBtn.setImage(zoomInIc);
        
//        zoomoutBtn = new IQButton(zoomOutIc1);
//        zoomOutIc1. setImage(zoomOutIc.getImage()
//                .getScaledInstance(Math.max((int) (zoomOutIc.getIconWidth() * autoResizeRatio), 1),
//                                   Math.max((int) (zoomOutIc.getIconHeight() * autoResizeRatio), 1),
//                                   Image.SCALE_DEFAULT));
        zoomoutBtn.setImageDigitalResize(true);
        zoomoutBtn.setImage(zoomOutIc);
        
        viewBtn.setMargin(new Insets(0, 2, 0, 2));
        //zoominBtn.setMargin(new Insets(0, 0, 0, 0));
        //zoomoutBtn.setMargin(new Insets(0, 0, 0, 0));
        double BW = 0d;
        double BH = 0d;
        if (parent.getViewType() == IQViewPort.QUARTER_VIEW_PORT) {
            BW = (890D - MutiQuoteScreen.getDividerSize()) / 2;
            BH = 40D;
        } else if (parent.getViewType() == IQViewPort.HORIZONTAL_VIEW_PORT) {
            BW = (890D - MutiQuoteScreen.getDividerSize());
            BH = 40D;
        }

        // double[][] size = {
        // { 5, 240 / BW, 5, 108 / BW, TableLayout.FILL, 20 / BW, 2, 20 / BW, 2,
        // MutiQuoteScreen.getControllBarWidth() }, { 5 / BH, TableLayoutConstants.FILL, 8 / BH } };

//        TableLayout thisLayout = new TableLayout(new double[][] {
//                { 3, 10, 2, 230 / BW, 5, 113 / BW, TableLayout.FILL, 20 / BW, 2, 20 / BW, 2,
//                        MutiQuoteScreen.getControllBarWidth() }, { 5 / BH, TableLayoutConstants.FILL, 8 / BH } });
        
        TableLayout thisLayout = new TableLayout(new double[][] {
                { 3, 10, 2, 230 / BW, 5, 113 / BW, TableLayout.FILL, 28 / BW, 1, 28 / BW, 1,
                        MutiQuoteScreen.getControllBarWidth() }, { 5 / BH, TableLayoutConstants.FILL, 8 / BH } });

        this.setLayout(thisLayout);
        if (this.enableLock) {
            thisLayout.setColumn(1, 25);
            this.add(controlBar.getUnLockButton(), "1, 1, CENTER, CENTER");

            // controlBar.getUnLockButton().addMouseListener(new MouseAdapter() {
            // @Override
            // public void mouseClicked(MouseEvent e) {
            // if (isLocked) {
            // isLocked = false;
            // setLockButtonStatus(isLocked);
            // //parent.setLocked(isLocked);
            // //parent.changeSecCode(null);
            // parent.changeState(1);
            //
            // mutiQuoteScreen.removeLockedScreen((PluginScreen) screen);
            // mutiQuoteScreen.changeLock(viewPort, isLocked);
            // } else {
            // isLocked = true;
            // setLockButtonStatus(isLocked);
            // screen.setLocked(isLocked);
            //
            // mutiQuoteScreen.addLockedScreen((PluginScreen) screen);
            // mutiQuoteScreen.changeLock(viewPort, isLocked);
            // }
            // }
            // });
        }
        this.add(comboBox, "3, 1");
        this.add(viewBtn, "5, 1");
        this.add(zoominBtn, "7, 1");
        this.add(zoomoutBtn, "9, 1");
       

        
        if (controlBar != null) {
            controlBar.setBackground(Color.RED);
            this.add(controlBar, "11, 1");
        }
        this.setBorder(Util.createTitleBarBorder());

        viewBtn.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                Map map = IQController.getInstance().getParamMap(IQClient.NEWS_ID);
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_NEWS_ETNETNEWS_ALL);
                IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
            }

        });

//        zoominBtn.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                jbZoomInText_actionPerformed();
//            }
//        });
        zoominBtn.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                jbZoomInText_actionPerformed();
            }
        });
        
//        zoomoutBtn.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                jbZoomOutText_actionPerformed();
//            }
//        });
        zoomoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                jbZoomOutText_actionPerformed();
            }
        });
    }

    public void setComboboxSelected(int index) {
        comboBox.setSelectedIndex(index);
    }

    public void jbZoomOutText_actionPerformed() {
    	if (parent.fontIndex<4){
    		parent.fontIndex++;
    		
    	}
        // if (MutiNewsScreen.fontIndex < MutiNewsScreen.MAX_INDEX) {
        // FONTSIZE = nFontSizeList[nCurrentSizeID];
        // }

        if (parent.fontIndex == MutiNewsScreen.MAX_INDEX) {
            zoomoutBtn.setEnabled(false);
        }
        if (zoominBtn.isEnabled() == false) {
            zoominBtn.setEnabled(true);
        }

        parent.setZoomFont();
        // parent.setContentFont(new Font(contentFont.getFontName(), contentFont.getStyle(), FONTSIZE), nCurrentSizeID);
        // parent.setHeadLineFont(new Font(hlFont.getFontName(), hlFont.getStyle(), FONTSIZE), nCurrentSizeID);
    }

    public void jbZoomInText_actionPerformed() {
        if (parent.fontIndex>0){
        	parent.fontIndex--;
        	
        }
        // if (MutiNewsScreen.fontIndex < MutiNewsScreen.MAX_INDEX) {
        // FONTSIZE = nFontSizeList[nCurrentSizeID];
        // }
        if (parent.fontIndex == 0) {
            zoominBtn.setEnabled(false);
        }
        if (zoomoutBtn.isEnabled() == false) {
            zoomoutBtn.setEnabled(true);
        }
        // parent.setContentFont(new Font(contentFont.getFontName(), contentFont.getStyle(), FONTSIZE), nCurrentSizeID);
        // parent.setHeadLineFont(new Font(hlFont.getFontName(), hlFont.getStyle(), FONTSIZE), nCurrentSizeID);
        parent.setZoomFont();
    }

    public void setFocus() {
        comboBox.requestFocusInWindow();
    }

    @Override
    public void clearData() {
        // TODO Auto-generated method stub

    }

    public void setParent(MutiNewsScreen parent) {
        this.parent = parent;
    }

    public void setColor() {
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        this.setBackground(titleBarBGColor);
    }

    public void setFont() {
        Font wordFont = ResManager.getFont("FuturesScreen.wordFont");
        comboBox.setBaseFont(wordFont);
        viewBtn.setBaseFont(wordFont);
    }

    public void setText() {

    }

    class ComboBoxModel extends DefaultComboBoxModel {
        List<NewsComboInfo> infoList = new ArrayList<NewsComboInfo>();
        private int m_index = -1;

        public ComboBoxModel() {
            removeAllElements();
            initInfoList();
        }

        private void initInfoList() {
            NewsComboInfo infoRelate = new NewsComboInfo();
            String relateTc = ResManager.getText("MutiNews.Related_News", ResManager.TC);
            String relateSc = ResManager.getText("MutiNews.Related_News", ResManager.SC);
            String relateEn = ResManager.getText("MutiNews.Related_News", ResManager.ENG);
            infoRelate.setTcName(relateTc);
            infoRelate.setScName(relateSc);
            infoRelate.setEnName(relateEn);
            infoList.add(infoRelate);
            addElement(infoRelate);
            NewsComboInfo infoChiNews = new NewsComboInfo();
            String chiNewsTc = ResManager.getText("MutiNews.ETNet_News_Chi", ResManager.TC);
            String chiNewsSc = ResManager.getText("MutiNews.ETNet_News_Chi", ResManager.SC);
            String chiNewsEn = ResManager.getText("MutiNews.ETNet_News_Chi", ResManager.ENG);
            infoChiNews.setTcName(chiNewsTc);
            infoChiNews.setScName(chiNewsSc);
            infoChiNews.setEnName(chiNewsEn);
            infoList.add(infoChiNews);
            addElement(infoChiNews);
            NewsComboInfo infoEngNews = new NewsComboInfo();
            String engNewsTc = ResManager.getText("MutiNews.ETNet_News_Eng", ResManager.TC);
            String engNewsSc = ResManager.getText("MutiNews.ETNet_News_Eng", ResManager.SC);
            String engNewsEn = ResManager.getText("MutiNews.ETNet_News_Eng", ResManager.ENG);
            infoEngNews.setTcName(engNewsTc);
            infoEngNews.setScName(engNewsSc);
            infoEngNews.setEnName(engNewsEn);
            infoList.add(infoEngNews);
            addElement(infoChiNews);
        }

        public Object getElementAt(int index) {
            m_index = index;
            NewsComboInfo newsInfo = (NewsComboInfo) infoList.get(index);
            return newsInfo.getName(ResManager.getLanguage());
        }

    }

    public IQComboBox getComboBox() {
        return comboBox;
    }

}

class NewsComboInfo {
    private String scName = "";
    private String tcName = "";
    private String enName = "";
    private int lang = ResManager.getLanguage();

    public String getName(int seq) {
        String name = null;
        switch (seq) {
        case ResManager.ENG:
            name = getEnName();
            break;
        case ResManager.SC:
            name = getScName();
            break;
        case ResManager.TC:
            name = getTcName();
            break;

        default:
            break;
        }
        return name;
    }

    public String getScName() {
        return scName;
    }

    public void setScName(String scName) {
        this.scName = "  " + scName;
    }

    public String getTcName() {
        return tcName;
    }

    public void setTcName(String tcName) {
        this.tcName = "  " + tcName;
    }

    public String getEnName() {
        return enName;
    }

    public void setEnName(String enName) {
        this.enName = "  " + enName;
    }

    public int getLang() {
        return lang;
    }

    public void setLang(int lang) {
        this.lang = lang;
    }

    public String toString() {
        String value = getName(this.lang);
        return value;
    }

}
