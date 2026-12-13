package com.etnet.ui.monitorlist;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.BevelBorder;
import javax.swing.border.LineBorder;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.screen.ShHkSectorScreen;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.comm.ToolKitMouseEvent;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.componets.ScalePanel;

public class CodeSearchJPanel extends ScalePanel {
    public final static int SCREEN_TYPE_FULL = 0;
    public final static int SCREEN_TYPE_MED_NORMAL = 1;
    public final static int SCREEN_TYPE_MED_HORI = 2;
    public final static int SCREEN_TYPE_MED_QUARTER = 3;
    public final static int SCREEN_TYPE_FUTURE = 4;
    public final static int SCREEN_TYPE_OPTION = 5;

    private int screenType = SCREEN_TYPE_FULL;

    Color titleBGColor;
    Color titleColor;
    Color bgColor;

    Font titleFont;
    Font categoryFont;
    Font topicFont;

    JPanel jpCdSearch;

    Screen parent;
    public HeaderPanel headerPanel;

    private CodeSearchListTablePanel codeSearchListTablePanel;
    private CodeAShareSearchListTablePanel codeAShareSearchListTablePanel;
    String[] AShareTabTxt = new String[3];
    String[] HKTabTxt = new String[3];
    CodeSearchTabbedPane stockTabbedPane;
    private List<TabPanel> enableStockTabList = new ArrayList<TabPanel>();

    int jpCategoryH = 30;
    private String tempFilterStr = "";
    private boolean haveAShare = true;
    private ToolKitMouseEvent toolKitMouseEvent;
    double autoResizeRatio= IQController.monitorRatio;
    boolean isTV_Mode3 =false;
    
    public CodeSearchJPanel(Screen parent, boolean haveAShare, boolean isTV_Mode3) {
    	//  System.err.println("--CodeSearchJPanel_2(),isTV_Mode3=" + isTV_Mode3);

    	this.isTV_Mode3 = isTV_Mode3;
        this.parent = parent;
        this.haveAShare = haveAShare;
        jbInit();
        toolKitMouseEvent = new ToolKitMouseEvent(this);
    }
    
    public CodeSearchJPanel(Screen parent, boolean haveAShare) {
    	this(parent, haveAShare, false);
    }

    public CodeSearchJPanel(int screenType, Screen parent, boolean haveAShare, boolean isTV_Mode3) {
    	
    	
    	this.isTV_Mode3 = isTV_Mode3;
        this.screenType = screenType;
        this.parent = parent;
        this.haveAShare = haveAShare;
        jbInit();
        toolKitMouseEvent = new ToolKitMouseEvent(this);    	
    }
    
    public CodeSearchJPanel(int screenType, Screen parent, boolean haveAShare) {
    	this(screenType, parent, haveAShare, false);
    }
    

    public void active() {
        this.setVisible(true);
    }

    public void destory() {
        this.parent = null;
        codeSearchListTablePanel.destory();
        codeAShareSearchListTablePanel.destory();
        toolKitMouseEvent.destory();
    }

    private void createTitileBar() {
        // headerPanel = new HeaderPanel();
        codeSearchListTablePanel = new CodeSearchListTablePanel(screenType, parent, this);
        codeAShareSearchListTablePanel = new CodeAShareSearchListTablePanel(screenType, parent, this);
        // codeAShareSearchListTablePanel.setBorder(BorderFactory.createLineBorder(Color.red));
        stockTabbedPane = new CodeSearchTabbedPane();
        stockTabbedPane.setScreen(parent);
        for (int i = 0; i < 3; i++) {
            AShareTabTxt[i] = ResManager.getText("ShHkSectorScreen.HKSecurities", i);
            HKTabTxt[i] = ResManager.getText("ShHkSectorScreen.ShangHaiSecurities", i);
        }
        stockTabbedPane.addTab(codeSearchListTablePanel, AShareTabTxt);
        enableStockTabList.add(codeSearchListTablePanel);
        stockTabbedPane.setDivideRatio(0.096);
        stockTabbedPane.setEnableTabList(enableStockTabList);
        if (parent instanceof ShHkSectorScreen) {
            this.add(codeAShareSearchListTablePanel, BorderLayout.CENTER);
        } else if (!haveAShare) {
            this.add(codeSearchListTablePanel, BorderLayout.CENTER);
        } else {
            if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                stockTabbedPane.addTab(codeAShareSearchListTablePanel, HKTabTxt);
                enableStockTabList.add(codeAShareSearchListTablePanel);
                this.add(stockTabbedPane, BorderLayout.CENTER);
            } else {
                this.add(codeSearchListTablePanel, BorderLayout.CENTER);
            }
        }
        // this.setBounds(0, 0, 800, 800);
    }

    public void setPageSize(int pageSize) {
        codeSearchListTablePanel.setPageSize(pageSize);
        codeAShareSearchListTablePanel.setPageSize(pageSize);
    }

    private void jbInit() {
        this.setVisible(false);
        jpCdSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        jpCdSearch.setBackground(Color.white);
        this.setLayout(new BorderLayout());
        this.add(jpCdSearch);
        this.createTitileBar();
        this.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
            }

            public void focusLost(FocusEvent e) {
                // setCodeSearchVisible(false);
            }
        });

        setColor();
    }

    public void setColor() {
        titleBGColor = ResManager.getColor("PopupTitleBGColor");
        bgColor = ResManager.getColor("CodeSearch.ButtonBarBGColor");
        stockTabbedPane.setColor();
        this.setBorder(new LineBorder(titleBGColor, 2));
        this.setBackground(bgColor);
        if (codeAShareSearchListTablePanel != null)
            codeAShareSearchListTablePanel.setColor();  //new add to solve Ahare industry pinyin search background no change

        repaint();
    }

    public void setText() {
        stockTabbedPane.setLanguage(ResManager.getLanguage());
        stockTabbedPane.setText();
        // modify bug(13584) add by silva 2015-07-06
        setFont();
    }

    public void setFont() {
//        stockTabbedPane.setBaseFont(ResManager.getFont("TabFont"));
    	stockTabbedPane.setFont(ResManager.getFont("TabFont"));
        stockTabbedPane.setFont();
    }

    public CodeSearchListTablePanel getCurrSelectedTab() {
        if (parent instanceof ShHkSectorScreen) {
            codeAShareSearchListTablePanel.isASHarePanel = true;
            return codeAShareSearchListTablePanel;
        } else if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
            if (stockTabbedPane.getCurrSelectedTab() instanceof CodeSearchListTablePanel) {
                return ((CodeSearchListTablePanel) stockTabbedPane.getCurrSelectedTab());
            } else if (stockTabbedPane.getCurrSelectedTab() instanceof CodeAShareSearchListTablePanel) {
                return ((CodeAShareSearchListTablePanel) stockTabbedPane.getCurrSelectedTab());
            }
        }
        return codeSearchListTablePanel;
    }

    public void query(String filterStr, String code) {
        filterStr = filterStr.trim();
        tempFilterStr = filterStr;
        setCurrSelectedTabByCode(code);
        getCurrSelectedTab().setHighlightString(filterStr);
        getCurrSelectedTab().query(filterStr, null, "");
    }

    public String getTempFilterStr() {
        return tempFilterStr;
    }

    public void setTempFilterStr(String tempFilterStr) {
        this.tempFilterStr = tempFilterStr;
    }

    public class HeaderPanel extends JPanel {
        JLabel titleLabel;

        JLabel closeLabel;
        IQTextField textField;
        // Icon closeIcon = new
        // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/close.gif"));
        Icon closeIcon = ResManager.getIcon(StaticConst.ICON_CLOSE_02);

        public HeaderPanel() {
            titleLabel = new JLabel();
            closeLabel = new JLabel(closeIcon);
            textField = new IQTextField("");
            textField.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));

            final double BW = 890D;
            double[][] size = { { 5, 60 / BW, 10, 350 / BW, 5, TableLayoutConstants.FILL, 180 / BW, 5, 144 / BW },
                    { 5 / 40D, TableLayoutConstants.FILL, 8 / 40D } };
            TableLayout tableLayout = new TableLayout(size);
            this.setLayout(tableLayout);

            this.add(textField, "1, 1");
            textField.addKeyListener(new java.awt.event.KeyAdapter() {
                public void keyReleased(KeyEvent e) {
                    query(textField.getText().toUpperCase(), parent.getCode());
                }
            });

            this.setText();
            this.setFont();
            this.setColor();
            textField.setBackground(Color.RED);
        }

        void setColor() {
            stockTabbedPane.setColor();
            this.setBackground(titleBGColor);
            titleLabel.setForeground(titleColor);
        }

        void setFont() {
            titleLabel.setFont(titleFont);
        }

        int encod = 1;

        void setText() {
            titleLabel.setText(ResManager.getText("NewsScreen.PopupTitle"));
        }

        void destroyTB() {
            titleLabel = null;
            closeIcon = null;
            textField = null;
        }

        public IQTextField getTextField() {
            return textField;
        }
    }

    public void setCurrSelectedTabByCode(String code) {
        if (!isVisible()) {
            if (code != null && StaticDataController.isAShareCode(code)) {
                stockTabbedPane.setCurrSelectedTab(codeAShareSearchListTablePanel);
                getCurrSelectedTab().setASHarePanel(true);
            } else {
                stockTabbedPane.setCurrSelectedTab(codeSearchListTablePanel);
                getCurrSelectedTab().setASHarePanel(false);
            }
        }
    }

    public void setScreen(Screen screen) {
        codeSearchListTablePanel.setScreen(screen);
        codeAShareSearchListTablePanel.setScreen(screen);
    }

    public void setVisible(boolean aFlag) {
        if (aFlag != isVisible()) {
            Container parent = getParent();
            if (parent != null) {
                Rectangle r = getBounds();
                parent.repaint(r.x, r.y, r.width, r.height);
            }
            // Some (all should) LayoutManagers do not consider components
            // that are not visible. As such we need to revalidate when the
            // visible bit changes.
            revalidate();
            super.setVisible(aFlag);
        }
    }
}
