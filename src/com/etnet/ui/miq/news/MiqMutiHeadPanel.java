package com.etnet.ui.miq.news;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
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

/**
 * @classname : QuarterHeadPanel.java
 * @author : chris
 * @version :
 * @data : 2010-12-14
 */
public class MiqMutiHeadPanel extends IQPanel {
    IQComboBox comboBox;
    private ComboBoxModel comboBoxModel;
    private IQButton viewBtn;
    private IQButton zoominBtn;
    private IQButton zoomoutBtn;
    // private IQViewPortControlBar controlBar;
    MiqMutiNewsScreen parent;
    String posViewTarget;

    private ImageIcon zoomInIc = ResManager.getIcon(StaticConst.ICON_ZOOM_IN);
    private ImageIcon zoomOutIc = ResManager.getIcon(StaticConst.ICON_ZOOM_OUT);

    public MiqMutiHeadPanel(MiqMutiNewsScreen parent, String posViewTarget) {
        this.parent = parent;
        // this.controlBar = controlBar;
        this.posViewTarget = posViewTarget;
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
        zoominBtn = new IQButton(zoomInIc);
        zoomoutBtn = new IQButton(zoomOutIc);
        viewBtn.setMargin(new Insets(0, 2, 0, 2));
        zoominBtn.setMargin(new Insets(0, 0, 0, 0));
        zoomoutBtn.setMargin(new Insets(0, 0, 0, 0));
        double BW = 600d;
        // double BH = 26d;
        double BH = 20d;
        // double[][] size = { { 5, 240 / BW, 5, 108 / BW, TableLayout.FILL, 20 / BW, 2, 20 / BW, 2,
        // MutiQuoteScreen.getControllBarWidth() }, { 5 / BH, TableLayoutConstants.FILL, 8 / BH } };
        // this.setLayout(new TableLayout(size));
        // this.add(comboBox, "1, 1");
        // this.add(viewBtn, "3, 1");
        // this.add(zoominBtn, "5, 1");
        // this.add(zoomoutBtn, "7, 1");
        double[][] size = { { 5, 160 / BW, TableLayout.FILL }, { 1 / BH, TableLayoutConstants.FILL, 1 / BH } };
        this.setLayout(new TableLayout(size));
        this.add(comboBox, "1, 1");
        // this.add(viewBtn, "3, 1");
        // this.add(zoominBtn, "5, 1");
        // this.add(zoomoutBtn, "7, 1");
        // if (controlBar != null)
        // {
        // controlBar.setBackground(Color.RED);
        // this.add(controlBar, "9, 1");
        // }
        // this.setBorder(Util.createTitleBarBorder());

        viewBtn.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                Map map = IQController.getInstance().getParamMap(IQClient.NEWS_ID);
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_NEWS_ETNETNEWS_ALL);
                IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
            }

        });

        zoominBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jbZoomInText_actionPerformed();
            }
        });
        zoomoutBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jbZoomOutText_actionPerformed();
            }
        });
    }

    public void setComboboxSelected(int index) {
        comboBox.setSelectedIndex(index);
    }

    public void jbZoomOutText_actionPerformed() {
        parent.fontIndex++;
        // if (MutiNewsScreen.fontIndex < MutiNewsScreen.MAX_INDEX) {
        // FONTSIZE = nFontSizeList[nCurrentSizeID];
        // }

        if (parent.fontIndex == MiqMutiNewsScreen.MAX_INDEX) {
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
        parent.fontIndex--;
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

    public void setColor() {
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        this.setBackground(titleBarBGColor);
    }

    public void setFont() {
        Font wordFont = ResManager.getFont("MiqFuturesScreen.TopPanel.ComboBoxWordFont");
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
