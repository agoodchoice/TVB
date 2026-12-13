package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

public class MedAShareQuoteTabPanel extends TabPanel {
    private MedAShareQuotePanel aShareQuotePanel;
    private MedRelatedNewsPanel relatedNewsPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        aShareQuotePanel.regFieldsToScreen(bSubmit);
        relatedNewsPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        aShareQuotePanel.unRegFieldsToScreen(bSubmit);
        relatedNewsPanel.unRegFieldsToScreen(bSubmit);
    }

    public MedAShareQuoteTabPanel(Screen screen) {
        super(screen);
    }

    public void update(ChartData chartData) {
        aShareQuotePanel.update(chartData);
    }

    protected void createGUI() {
        aShareQuotePanel = new MedAShareQuotePanel(screen);
        relatedNewsPanel = new MedRelatedNewsPanel(screen);
        this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                { TableLayoutConstants.FILL, 60 / 290d } }));
        this.add(aShareQuotePanel, "0, 0");
        this.add(relatedNewsPanel, "0, 1");
    }

    public MedRelatedNewsPanel getRelatedNewsPanel() {
        return relatedNewsPanel;
    }

    public MedAShareQuotePanel getAShareQuotePanel() {
        return aShareQuotePanel;
    }

    public void update(DataStruct obj) {
        if ((obj != null) && (obj instanceof NewsInfoList)) {
            relatedNewsPanel.update(obj);
        }
    }

    public void changeSecCode() {
        if (isActive()) {
            aShareQuotePanel.changeSecCode(screen.getCode(), screen.getRelatedACode());
            relatedNewsPanel.changeSecCode(screen.getCode());
        }
    }

    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);
            aShareQuotePanel.changeSecCode(screen.getCode(), screen.getRelatedACode());
            relatedNewsPanel.active();
            setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);
            relatedNewsPanel.inactive();
            this.clearData();
            setActive(false);
        }
    }

    public void setColor() {
        aShareQuotePanel.setColor();
        relatedNewsPanel.setColor();
    }

    public void setFont() {
        aShareQuotePanel.setFont();
        relatedNewsPanel.setFont();
    }

    public void setText() {
        aShareQuotePanel.setText();
        relatedNewsPanel.setText();
    }
}
