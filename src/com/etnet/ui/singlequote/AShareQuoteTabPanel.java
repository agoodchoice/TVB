package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

/**
 * Display A-Share quotation info.
 * 
 * @author IQ team
 */
public class AShareQuoteTabPanel extends TabPanel {
    private AShareQuotePanel aShareQuotePanel;
    private String currentCode = "";

    public void regFieldsToScreen(boolean bSubmit) {
        aShareQuotePanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        aShareQuotePanel.unRegFieldsToScreen(bSubmit);
    }

    public AShareQuoteTabPanel(Screen screen) {
        super(screen);
    }

    public void update(ChartData chartData) {
        aShareQuotePanel.update(chartData);
    }

    protected void createGUI() {
        aShareQuotePanel = new AShareQuotePanel(screen);
        this
                .setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                        { TableLayoutConstants.FILL } }));
        this.add(aShareQuotePanel, "0, 0");
    }

    public AShareQuotePanel getAShareQuotePanel() {
        return aShareQuotePanel;
    }

    public void changeSecCode() {
        if (isActive()) {
            aShareQuotePanel.changeSecCode(screen.getCode(), screen.getRelatedACode());
        }
    }

    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);
            aShareQuotePanel.changeSecCode(screen.getCode(), screen.getRelatedACode());
            setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);
            this.clearData();
            setActive(false);
        }
    }

    public void setColor() {
        aShareQuotePanel.setColor();
    }

    public void setFont() {
        aShareQuotePanel.setFont();
    }

    public void setText() {
        aShareQuotePanel.setText();
    }
}
