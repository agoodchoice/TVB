package com.etnet.ui.miq.medsinglequote.MedDTDCShare;

import info.clearthought.layout.TableLayout;

import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.miq.medsinglequote.MedSingleQuoteScreen;

public class MedDTDCTabPanel extends TabPanel {

    private MedDTDCLeftPanel leftPanel;
    private MedDTDCRightPanel rightPanel;
    private double rmbToHKDRate = -1;
    private JSeparator vSplitLine;

    // public void setRMBToHKDRate() {
    // if (this.rmbToHKDRate == -1) {
    // new Thread() {
    // public void run() {
    // while (MedDTDCTabPanel.this.screen.getCommandController() == null) {
    // try {
    // sleep(300);
    // } catch (InterruptedException e) {
    // // XXX Auto-generated catch block
    // e.printStackTrace();
    // }
    // }
    // MedDTDCTabPanel.this.rmbToHKDRate = MedDTDCTabPanel.this.screen.getCommandController().getLastRMBRate();
    // if (MedDTDCTabPanel.this.rightPanel != null) {
    // MedDTDCTabPanel.this.rightPanel.setPriceValue();
    // MedDTDCTabPanel.this.rightPanel.setTotalTurnoverValue();
    // }
    //
    // }
    // }.start();
    // }
    //
    // }

    // public double getRMBToHKDRate() {
    // return this.rmbToHKDRate;
    // }

    public void setMainCurrency() {
        if (rightPanel != null) {
            rightPanel.setPriceValue();
            rightPanel.setPriceNameLabel();
            rightPanel.setTotalTurnoverValue();
        }
    }

    public String getMainCurrency() {
        try {
            MedSingleQuoteScreen tempScreen = (MedSingleQuoteScreen) (this.screen);
            if (tempScreen == null)
                return "";
            else
                return tempScreen.getMainCurrency();
        } catch (Exception e) {
            System.err.println("MIQ DTDCTabPanel getMainCurrency Throws Exception");
            return "";
        }
    }

    public void setMainNominal() {
        if (this.rightPanel != null) {
            this.rightPanel.setPremValue();
        }
    }

    public double getMainNominal() {
        try {
            MedSingleQuoteScreen tempScreen = (MedSingleQuoteScreen) (this.screen);
            if (tempScreen == null)
                return -1;
            else
                return tempScreen.getMainNominal();
        } catch (Exception e) {
            System.err.println("MIQ DTDCTabPanel getMainNominal Throws Exception");
            return -1;
        }
    }

    public void setMainTurnover() {
        if (this.rightPanel != null) {
            this.rightPanel.setTotalTurnoverValue();
        }
    }

    public long getMainTurnover() {
        try {
            MedSingleQuoteScreen tempScreen = (MedSingleQuoteScreen) (this.screen);
            if (tempScreen == null)
                return 0;
            else
                return tempScreen.getMainTurnover();
        } catch (Exception e) {
            System.err.println("MIQ DTDCTabPanel getMainTurnover() Throws Exception");
            return 0;
        }
    }

    public void setMainVolume() {
        if (this.rightPanel != null) {
            this.rightPanel.setTotalVolumeValue();
        }
    }

    public long getMainVolume() {
        try {
            MedSingleQuoteScreen tempScreen = (MedSingleQuoteScreen) (this.screen);
            if (tempScreen == null)
                return 0;
            else
                return tempScreen.getMainVolume();
        } catch (Exception e) {
            System.err.println("MIQ DTDCTabPanel getVolumeFromMain Throws Exception");
            return 0;
        }
    }

    public String getDTDCCode() {
        return StaticDataController.getDTDCCode(this.getMainCode());
    }

    public MedDTDCTabPanel(Screen screen) {
        super(screen);
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void createGUI() {
        double width = 264;
        leftPanel = new MedDTDCLeftPanel(this.screen, this);
        rightPanel = new MedDTDCRightPanel(this.screen, this);
        double leftPanelWidth = 133D / 260;

        vSplitLine = new JSeparator(SwingConstants.VERTICAL);
        double[][] layout = { { leftPanelWidth, 1 / width, TableLayout.FILL }, { TableLayout.FILL } };
        TableLayout tableLayout = new TableLayout(layout);

        this.setLayout(tableLayout);
        this.add(leftPanel, "0,0");
        this.add(vSplitLine, "1,0");
        this.add(rightPanel, "2,0");

        // setRMBToHKDRate();

    }

    public void active() {
        if (!isActive()) {
            changeSecCode();
            regFieldsToScreen(true);
            leftPanel.active();
            rightPanel.active();
            setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            clearData();
            leftPanel.inactive();
            rightPanel.inactive();
            unRegFieldsToScreen(true);
            setActive(false);
        }
    }

    public void clearData() {
        rightPanel.clearData();
        leftPanel.clearData();
    }

    public void regFieldsToScreen(boolean bSubmit) {
        rightPanel.regFieldsToScreen(bSubmit, this.screen);
        leftPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        rightPanel.unRegFieldsToScreen(bSubmit);
        leftPanel.unRegFieldsToScreen(bSubmit);
    }

    public void changeSecCode() {
        leftPanel.changeSecCode();
    }

    public void reconnect() {
        rightPanel.reconnect();
        leftPanel.reconnect();
    }

    public void setColor() {
        Color gridLineColor = ResManager.getColor("GridLineColor");
        Color captionBGColor = ResManager.getColor("CaptionBGColor");
        Color borderColor = ResManager.getColor("DTDC_Color");
        vSplitLine.setForeground(gridLineColor);
        vSplitLine.setBackground(captionBGColor);
        this.setBorder(BorderFactory.createLineBorder(borderColor, 2));
        rightPanel.setColor();
        leftPanel.setColor();
    }

    public void setText() {
        rightPanel.setText();
        leftPanel.setText();
    }

    public void setFont() {
        rightPanel.setFont();
        leftPanel.setFont();
    }

    public String getMainCode() {
        return screen.getCode();
    }

}
