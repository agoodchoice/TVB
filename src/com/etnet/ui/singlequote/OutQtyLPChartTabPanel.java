package com.etnet.ui.singlequote;

import java.awt.BorderLayout;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

/**
 * This panel contain 1 type data: Warrant chart.
 * 
 * @author IQ team
 */
public class OutQtyLPChartTabPanel extends TabPanel {
    private OutQtyLPChartPanel outQtyLPChartPanel;

    public OutQtyLPChartTabPanel(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        outQtyLPChartPanel = new OutQtyLPChartPanel();
        outQtyLPChartPanel.setScreen(screen);

        this.setLayout(new BorderLayout());
        this.add(outQtyLPChartPanel, BorderLayout.CENTER);
    }

    public OutQtyLPChartPanel getOutQtyLPChartPanel() {
        return outQtyLPChartPanel;
    }

    public void update(ChartData chartData) {
        outQtyLPChartPanel.update(chartData);
    }

    public void changeSecCode() {
        if (isActive()) {
            outQtyLPChartPanel.changeSecCode(screen.getCode());
        }
    }

    public void active() {
        if (!isActive()) {
            printMsg(isActive());
            outQtyLPChartPanel.changeSecCode(screen.getCode());
            setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            printMsg(isActive());
            setActive(false);
        }
    }

    public void reconnect() {
        this.inactive();
        this.active();
    }

    public void setColor() {
        outQtyLPChartPanel.setColor();
    }

    public void setFont() {
        outQtyLPChartPanel.setFont();
    }

    public void setText() {
        outQtyLPChartPanel.setText();
    }
}
