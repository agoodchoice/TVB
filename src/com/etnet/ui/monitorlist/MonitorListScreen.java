/**
 *
 */
package com.etnet.ui.monitorlist;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.RootPaneContainer;
import javax.swing.SwingConstants;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.cookie.MonitorListScreenCookieObj;
import com.etnet.ui.translog.Util;

/**
 * @author IQ team
 */
public class MonitorListScreen extends Screen {
    private JPanel headerPanel;
    private IQTrapezoidTagPanel tabPanel;

    private ContentPanel warPanel;
    private ContentPanel cbbcPanel;
    private ContentPanel currPanel;
    private boolean isWarrant = true;

    public static final int WARRANT_TAB = 0;
    public static final int CBBC_TAB = 1;
    private int currTag = WARRANT_TAB;

    private IQComboBox comboBox;
    private JPanel sortFieldPanel;
    private JPanel mainContentPanel;

    private static MonitorListScreenCookieObj cookieObj;

    CodeSearchJPanel cdSearchJPanel;
    private static RootPaneContainer topContainer;
    static JLayeredPane layeredPane;

    public static MonitorListScreenCookieObj getCookieObj() {
        if (cookieObj == null) {
            cookieObj = new MonitorListScreenCookieObj();
        }
        return cookieObj;
    }

    public MonitorListScreen(Integer ID) {
        super(ID);
        // keyinit();
        this.createGUI();
        setCdSearchJPanel(getCurrPanel().getHeaderPanel().cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    private void createGUI() {
        MonitorListScreen.getCookieObj().readCookie();
        warPanel = new ContentPanel(this, true);
        cbbcPanel = new ContentPanel(this, false);
        currPanel = (isWarrant) ? warPanel : cbbcPanel;
        headerPanel = this.createHeaderPanel();
        this.ajustHeaderPanel();

        final double BH = 590D;
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 40 / BH, TableLayout.FILL } }));
        this.add(headerPanel, "0, 0");
        this.add(currPanel.getMainContentPanel(), "0, 1");

        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(this, false);
    }

    private JPanel createHeaderPanel() {
        tabPanel = new IQTrapezoidTagPanel() {
            public void createGUI() {
                this.setTagHeight(28);
                this.setForespace(5);
                this.setTagStart(4);

                ArrayList<String> titleList = new ArrayList<String>();
                this.setTitles(titleList);
                this.addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        int changed = actionMouse(e);
                        if (changed == IQTrapezoidTagPanel.TAG_CHANGED) {
                            changeTag(tabPanel.getSelectedIndex());
                        }
                    }
                });
            }
        };

        tabPanel.setRoundRectStyle(true);

        JPanel panel = new JPanel();
        panel.setBorder(Util.createTitleBarBorder());
        final double BW = 590D;
        final double BH = 40D;
        panel.setLayout(new TableLayout(new double[][] { { 5, 70 / BW, 5, 230 / BW, TableLayout.FILL, 5 },
                { 5 / BH, TableLayout.FILL, 5 / BH } }));
        return panel;
    }

    private void changeTag(int index) {
        if (index == WARRANT_TAB) {
            switchContentPanel(true, null);
        } else if (index == CBBC_TAB) {
            switchContentPanel(false, null);
        }
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE: {
            int index = (currTag + 1) % 2;
            tabPanel.setSelectedIndex(index);
            this.changeTag(index);
            break;
        }
        case ScreenAction.KEY_ADD: {
            currPanel.getTablePanel().getScrollPanel().scroll(SwingConstants.VERTICAL, 1);
            break;
        }
        case ScreenAction.KEY_SUBTRANT: {
            currPanel.getTablePanel().getScrollPanel().scroll(SwingConstants.VERTICAL, -1);
            break;
        }
        case ScreenAction.KEY_LEFT: {
            currPanel.getTablePanel().getScrollPanel().scroll(SwingConstants.HORIZONTAL, -1);
            break;
        }
        case ScreenAction.KEY_RIGHT: {
            currPanel.getTablePanel().getScrollPanel().scroll(SwingConstants.HORIZONTAL, 1);
            break;
        }
        case ScreenAction.KEY_DECIMAL: {
            deciPressed();
            break;
        }
        default:
            break;
        }
    }

    int linkLblSel = 0;

    public void deciPressed() {
        linkLblSel = (linkLblSel + 1) % 2;
        currPanel.getFilterPanel().changeViewType(linkLblSel);
    }

    public void ajustHeaderPanel() {
        comboBox = currPanel.getIQComboBox();
        sortFieldPanel = currPanel.getSortFieldPanel();
        mainContentPanel = currPanel.getMainContentPanel();

        headerPanel.removeAll();
        headerPanel.add(comboBox, "1, 1");
        headerPanel.add(tabPanel, "3, 0, 3, 2");
        headerPanel.add(sortFieldPanel, "4, 1");
    }

    public void switchContentPanel(boolean isWarrant, String underlyingCode) {
        String code = underlyingCode;
        if (currPanel != null) {
            if (underlyingCode == null) {
                code = currPanel.getUnderlyingCode();
            }
            currPanel.inactive();
        }
        this.removeAll();

        this.isWarrant = isWarrant;
        if (isWarrant) {
            tabPanel.setSelectedIndex(WARRANT_TAB);
            currPanel = warPanel;
            currTag = WARRANT_TAB;
        } else {
            tabPanel.setSelectedIndex(CBBC_TAB);
            currPanel = cbbcPanel;
            currTag = CBBC_TAB;
        }

        if (currPanel != null) {
            if (code != null) {
                currPanel.setUnderlyingCode(code);
                currPanel.setCode(code);
            }
            currPanel.setDisplayAll();
            currPanel.active();
            this.ajustHeaderPanel();
            ((ContentPanel) currPanel.getMainContentPanel()).setWarrant(isWarrant);
            ((ContentPanel) currPanel.getMainContentPanel()).getTablePanel().setWarrant(isWarrant);
            ((ContentPanel) currPanel.getMainContentPanel()).getTablePanel().initCol();
        }

        this.add(headerPanel, "0, 0");
        this.add(currPanel.getMainContentPanel(), "0, 1");
        this.revalidate();
        this.repaint();
        this.setFocus();
    }

    @Override
    public void active(Map<Object, Object> linkInfoMap) {
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        String underlyCode = null;
        if ((code != null) && (!code.trim().equals(""))) {
            int secType = Util.getSecType(code);
            String cbbcWarCode = null;
            switch (secType) {
            case DataLoadScreen.SEC_TYPE_WARR: {
                cbbcWarCode = code;
                warPanel.getTablePanel().getDataAccess().setWarrant(true);
                warPanel.getTablePanel().getDataAccess().setCbbcWarCode(cbbcWarCode);
                underlyCode = Util.getUnderlyingCode(code);
                break;
            }
            case DataLoadScreen.SEC_TYPE_CBBC: {
                cbbcWarCode = code;
                cbbcPanel.getTablePanel().getDataAccess().setWarrant(false);
                cbbcPanel.getTablePanel().getDataAccess().setCbbcWarCode(cbbcWarCode);
                underlyCode = Util.getUnderlyingCode(code);
                break;
            }
            default: {
                underlyCode = code;
                break;
            }
            }
        }

        if (option == StaticConst.SCREENOPTION_WARCBBC_CBBCMONITORING) {
            this.switchContentPanel(false, underlyCode);
        } else if (option == StaticConst.SCREENOPTION_WARCBBC_WARMONITORING) {
            this.switchContentPanel(true, underlyCode);
        } else {
            if (currPanel != null) {
                currPanel.active();
                this.setFocus();
            }
        }
        this.setActive(true);
    }

    @Override
    public void inactive() {
        if (isActive()) {
            if (currPanel != null) {
                currPanel.inactive();
            }
            this.setActive(false);
        }
    }

    /**
     * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has been
     * done in Data process layer.
     */
    public void reconnect() {
        this.currPanel.reconnect();
    }

    @Override
    public void clearData() {
        if (currPanel != null) {
            currPanel.clearData();
        }
    }

    @Override
    public void update(DataStruct dataStruct) {
        if (isWarrant) {
            warPanel.update(dataStruct);
        } else {
            cbbcPanel.update(dataStruct);
        }
    }

    public void windowDeIconified() {
        this.setFocus();
    }

    @Override
    public void setFocus() {
        super.setFocus();
        if (comboBox != null) {
            comboBox.requestFocusInWindow();
        }
    }

    public String getScreenType() {
        screenType = isWarrant ? StaticConst.SCREEN_TYPE_WARR_MONITORING : StaticConst.SCREEN_TYPE_CBBC_MONITORING;
        return screenType;
    }

    @Override
    public void setColor() {
        headerPanel.setBackground(ResManager.getColor("MonitorListScreen.TitleBarBGColor"));
        tabPanel.setBackground(ResManager.getColor("MonitorListScreen.TitleBarBGColor"));
        tabPanel.setUnSelectedTabBgColor(ResManager.getColor("MonitorListScreen.UnselectedTabsBGColor"));
        tabPanel.setUnSelectedTagTitleColor(ResManager.getColor("MonitorListScreen.UnelectedTabFgColor"));
        tabPanel.setSelectedTabBgColor(ResManager.getColor("MonitorListScreen.SelectedTabsBGColor"));
        tabPanel.setSelectedTagTitleColor(ResManager.getColor("MonitorListScreen.SelectedTabFgColor"));

        warPanel.setColor();
        cbbcPanel.setColor();
    }

    @Override
    public void setFont() {
        Font tabTitleFont = ResManager.getFont("TabTitleFont");
        tabPanel.setTitleFont(tabTitleFont);
        warPanel.setFont();
        cbbcPanel.setFont();
    }

    @Override
    public void setText() {
        List<String> titleList = tabPanel.getTitles();
        titleList.clear();
        titleList.add(ResManager.getText("MonitorListScreen.WarTabTitle"));
        titleList.add(ResManager.getText("MonitorListScreen.CBBCTabTitle"));

        warPanel.setText();
        cbbcPanel.setText();
    }

    public ContentPanel getCurrPanel() {
        return currPanel;
    }

    public IQTrapezoidTagPanel getTabPanel() {
        return tabPanel;
    }

    public CodeSearchJPanel getCdSrchJPanel() {
        return cdSearchJPanel;
    }

    private static RootPaneContainer getTopContainer(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
            parent = parent.getParent();
        }
        return (RootPaneContainer) parent;
    }

    // private void keyinit() {
    // AWTEventListener l = new AWTEventListener() {
    // public void eventDispatched(AWTEvent event) {
    // if (event instanceof MouseEvent) {
    // if (event.getID() != MouseEvent.MOUSE_PRESSED) {
    // return;
    // }
    // // handle mouse click code search table
    // if (getCurrPanel().getHeaderPanel().cdSearchJPanel.isShowing()) {
    // Component source = ((Component) ((MouseEvent) event).getSource());
    // boolean isSearchPanel = false;
    // while (source != null) {
    // source = source.getParent();
    // if (source instanceof CodeSearchJPanel) {
    // isSearchPanel = true;
    // break;
    // }
    // }
    // double x = ((MouseEvent) event).getX();
    // double y = ((MouseEvent) event).getY();
    // if (isSearchPanel && getCurrPanel().getHeaderPanel().cdSearchJPanel.contains((int) x, (int) y)) {
    // return;
    // }
    // getCurrPanel().getHeaderPanel().setCodeSearchVisible(false);
    // }
    //
    // // if (getCurrPanel().getHeaderPanel().cdSearchJPanel.contains(((MouseEvent) event).getX(),
    // // ((MouseEvent) event).getY())) {
    // // return;
    // // }
    // //
    // // getCurrPanel().getHeaderPanel().setCodeSearchVisible(false);
    // }
    // }
    // };
    // Toolkit tk = Toolkit.getDefaultToolkit();
    // tk.addAWTEventListener(l, AWTEvent.MOUSE_EVENT_MASK);
    // }

    public JTextField getTextField() {
        return getCurrPanel().getHeaderPanel().getTextField();
    };
}
