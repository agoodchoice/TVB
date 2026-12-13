package com.etnet.ui.mutiquote.quote.special;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

public class AssistantDataTabPanel_Stock_M extends TabPanel {
    private AssistantDataPanel_Stock_M stockAssistantDataPanel;
    private RelatedSecPanel_M relatedSecPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        stockAssistantDataPanel.regFieldsToScreen(bSubmit);
        relatedSecPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        stockAssistantDataPanel.unRegFieldsToScreen(bSubmit);
        relatedSecPanel.unRegFieldsToScreen(bSubmit);
    }

    public AssistantDataTabPanel_Stock_M(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        stockAssistantDataPanel = new AssistantDataPanel_Stock_M(screen);
        relatedSecPanel = new RelatedSecPanel_M();
        relatedSecPanel.setScreen(screen);

        final double BH = 260D;
        double[][] layoutSize = new double[][] { { TableLayoutConstants.FILL },
                { (190 + 4) / BH, 1, TableLayoutConstants.FILL } };
        this.setLayout(new TableLayout(layoutSize));

        this.add(stockAssistantDataPanel, "0, 0");
        this.add(relatedSecPanel, "0, 2");
    }

    public void changeSecCode() {
        relatedSecPanel.changeSecCode(screen.getCode());
    }

    @Override
    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);
            relatedSecPanel.active();
            this.setActive(true);
        }
    }

    @Override
    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);
            this.clearData();
            relatedSecPanel.inactive();
            this.setActive(false);
        }
    }

    @Override
    public void setActive(boolean isActive) {
        super.setActive(isActive);
        relatedSecPanel.setActive(isActive);
    }

    public void update(DataStruct dataStruct) {
        relatedSecPanel.update(dataStruct);
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("ValueBGColor"));
        stockAssistantDataPanel.setColor();
        relatedSecPanel.setColor();
    }

    public void setFont() {
        stockAssistantDataPanel.setFont();
        relatedSecPanel.setFont();
    }

    public void setText() {
        stockAssistantDataPanel.setText();
        relatedSecPanel.setText();
    }

    public AssistantDataPanel_Stock_M getStockAssistantDataPanel() {
        return stockAssistantDataPanel;
    }
}
