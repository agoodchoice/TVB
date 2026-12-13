package com.etnet.ui.ashare.singlequote.screen;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.util.Map;

import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.singlequote.panel.LeftPanel;
import com.etnet.ui.ashare.singlequote.panel.MiddlePanel;
import com.etnet.ui.ashare.singlequote.panel.RightDiagramPanel;
import com.etnet.ui.ashare.singlequote.panel.SHHKHeaderPanel;
import com.etnet.ui.comm.AbstractUpdateScreen;
import com.etnet.ui.componets.IQShadowLabel;
import com.etnet.ui.singlequote.HeaderPanel;
import com.etnet.ui.translog.Util;

public class ShHkQuoteScreen extends AbstractUpdateScreen {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private LeftPanel leftPanel;
    private MiddlePanel middlePanel;
    private RightDiagramPanel rightDiagramPanel;
    private IQShadowLabel leftShadow = new IQShadowLabel(SwingConstants.VERTICAL);
    private IQShadowLabel rightShadow = new IQShadowLabel(SwingConstants.VERTICAL);
    private SHHKHeaderPanel headerPanel;
    private String currRealACode;
    private String currIndustryCode;
    private String currSimpleACode = "600000";

    public ShHkQuoteScreen() {
    }

    public ShHkQuoteScreen(Integer ID) {
        super(ID);
        screenType = StaticConst.SCREEN_TYPE_ASHARE_QUOTE;
        createGUI();
        this.setText();
        this.setFont();
        this.setColor();
    }

    private void createGUI() {
        headerPanel = new SHHKHeaderPanel(this, false);
        leftPanel = new LeftPanel(this);
        middlePanel = new MiddlePanel(this);
        rightDiagramPanel = new RightDiagramPanel(this);

        final double BW = 890D;
        double w1 = 240D / BW;
        int vSplitLineWidth = 4;
        double w2 = 240D / BW;
        double w3 = TableLayout.FILL;

        double[][] size = { { w1, vSplitLineWidth, w2, vSplitLineWidth, w3 }, { 40.0 / 587, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(headerPanel, "0,0,4,0");
        this.add(leftPanel, "0,1");
        this.add(middlePanel, "2,1");
        this.add(rightDiagramPanel, "4,1");

        this.add(leftShadow, "1,1");
        this.add(rightShadow, "3,1");
    }

    public void active(Map<Object, Object> linkInfoMap) {
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        if (code == null || code.trim().equals("") || !StaticDataController.isAShareCode(code)) {
            if (AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                code = StaticConst.DEFAULTCODE_SH;
            } else if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                code = StaticConst.DEFAULTCODE_SZ;
            }
        }
        // if current screen is active, to avoid star menu change current screen again
        if (this.isActive() && (code.equals(this.currSimpleACode) || code.equals(this.currRealACode))) {
            return;
        }
        this.setActive(true);
        this.changeSecCode(code);
        this.setFocus();
    }

    public void inactive() {
        if (isActive()) {
            /* remove request */
            this.doRequest(false);
            codeToFieldPanelMap.clear();

            headerPanel.inactive();
            this.middlePanel.inactive();
            this.clearData();
            this.setActive(false);
        }
    }

    public String getCodeForController() {
        return currSimpleACode;
    }

    public boolean isFromAHScreen() {
        return true;
    }

    @Override
    public boolean needTransCode() {
        return true;
    }

    protected void updateField(String key, Object value) {
        rightDiagramPanel.updateField(key, value);
    }

    public void changeSecCode(String newCode) {
        if ((newCode == null) || (newCode.trim().equals(""))) {
            System.err.println("[" + this.getClass().getSimpleName() + "] invalid security code !");
            return;
        }
        this.currSimpleACode = newCode;

        /* remove request */
        this.doRequest(false);
        codeToFieldPanelMap.clear();
        this.clearData();
        this.currRealACode = Util.formatAShareCode(newCode);

        String industryCode = StaticDataController.getAShareIndustryCode(this.currRealACode);
        if (industryCode != null) {
            this.currIndustryCode = industryCode;
        }
        headerPanel.regFieldsToScreen(false);
        headerPanel.setCodeSearchVisible(false);

        headerPanel.changeSecCode(this.currRealACode);
        leftPanel.changeSecCode(this.currRealACode);
        middlePanel.changeSecCode(this.currRealACode);
        rightDiagramPanel.changeSecCode(this.currRealACode);

        /* add request */
        this.doRequest(true);
        headerPanel.addHistory(Util.getDisCode(newCode));
    }

    public String getCode() {
        return this.currRealACode;
    }

    public String getIndustryCode() {
        return currIndustryCode;
    }

    public void clearData() {
        headerPanel.clearData();
        leftPanel.clearData();
        middlePanel.clearData();
        rightDiagramPanel.clearData();
    }

    public void setFont() {
        headerPanel.setFont();
        leftPanel.setFont();
        middlePanel.setFont();
        rightDiagramPanel.setFont();
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("SingleQuoteScreen.GridLineColor"));
        Color shadowLeftColor = ResManager.getColor("SingleQuoteScreen.ShadowColor_1");
        Color shadowRightColor = ResManager.getColor("SingleQuoteScreen.ShadowColor_2");
        leftShadow.setFromToColor(shadowRightColor, shadowLeftColor);
        rightShadow.setFromToColor(shadowLeftColor, shadowRightColor);
        headerPanel.setColor();
        headerPanel.setBackground(ResManager.getColor("SHHongKong.HeaderColor"));
        leftPanel.setColor();
        middlePanel.setColor();
        rightDiagramPanel.setColor();
    }

    public void setText() {
        headerPanel.setText();
        leftPanel.setText();
        middlePanel.setText();
        rightDiagramPanel.setText();
    }

    public void setFocus() {
        super.setFocus();
        IQClient.printFocus("requestFocusInWindow in SQ. ");
        headerPanel.setFocus();
    }

    public HeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    @Override
    public JTextField getTextField() {
        // TODO Auto-generated method stub
        return getHeaderPanel().getTextField();
    }
}
