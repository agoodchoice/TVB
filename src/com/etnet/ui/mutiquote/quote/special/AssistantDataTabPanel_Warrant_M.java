package com.etnet.ui.mutiquote.quote.special;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

public class AssistantDataTabPanel_Warrant_M extends TabPanel {
    private AssistantDataPanel_Warrant_M warAssistantDataPanel;
    private RelatedSecPanel_M relatedSecPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        warAssistantDataPanel.regFieldsToScreen(bSubmit);
        relatedSecPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        warAssistantDataPanel.unRegFieldsToScreen(bSubmit);
        relatedSecPanel.unRegFieldsToScreen(bSubmit);
    }

    public AssistantDataTabPanel_Warrant_M(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        warAssistantDataPanel = new AssistantDataPanel_Warrant_M(screen);
        relatedSecPanel = new RelatedSecPanel_M();
        relatedSecPanel.setScreen(screen);

        final double BH = 260D;
        double[][] layoutSize = new double[][] { { TableLayoutConstants.FILL },
                { (190 + 4) / BH, 1, TableLayoutConstants.FILL } };
        this.setLayout(new TableLayout(layoutSize));

        this.add(warAssistantDataPanel, "0, 0");
        this.add(relatedSecPanel, "0, 2");
    }

    public void changeSecCode() {
        relatedSecPanel.changeSecCode(screen.getCode());
        if(warAssistantDataPanel != null) {
        	warAssistantDataPanel.changeSecCode(screen.getCode());
        }
    }

    @Override
    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);
            relatedSecPanel.active();
            warAssistantDataPanel.active();
            this.setActive(true);
        }
    }

    @Override
    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);
            this.clearData();
            relatedSecPanel.inactive();
            warAssistantDataPanel.inactive();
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
        warAssistantDataPanel.setColor();
        relatedSecPanel.setColor();
    }

    public void setFont() {
        warAssistantDataPanel.setFont();
        relatedSecPanel.setFont();
    }

    public void setText() {
        warAssistantDataPanel.setText();
        relatedSecPanel.setText();
    }
}
