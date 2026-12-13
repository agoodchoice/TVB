package com.etnet.ui.chartquote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTranQueue;
import com.etnet.ui.componets.Refreshable;

public class TranPanel extends IQPanel {
    private IQTranQueue tranQueue;
    private int rows = 6;

    public TranPanel(Screen screen, int rows) {
        this.screen = screen;
        this.rows = rows;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.mappingFieldToComponent();
    }

    @Override
    public void clearData() {
        tranQueue.clearData();
    }

    private void createGUI() {
        tranQueue = new IQTranQueue(screen.getScreenViewType(), rows, rows, screen);
        this.setLayout(new TableLayout(
                new double[][] { { TableLayoutConstants.FILL, 5 }, { TableLayoutConstants.FILL } }));
        this.add(tranQueue, "0, 0");
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("transQueue"), tranQueue);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color textColor = ResManager.getColor("TextColor");
        Color bidTextColor = ResManager.getColor("BidTextColor");
        Color askTextColor = ResManager.getColor("AskTextColor");
        Color blockTradeFgColor = ResManager.getColor("BlockTradeFgColor");
        Color tranQueueHighlightFgColor = ResManager.getColor("TranQueueHighlightFgColor");

        this.setBackground(backgroundColour);
        tranQueue.setColors(askTextColor, bidTextColor, textColor, blockTradeFgColor, tranQueueHighlightFgColor);
    }

    public void setFont() {
        Font tranQueueFont = ResManager.getFont("TranQueueFont");
        Font blockTradeSignFont = ResManager.getFont("BlockTradeSignFont");
        tranQueue.setFonts(tranQueueFont, blockTradeSignFont);
    }

    @Override
    public void setText() {
        tranQueue.setText();
    }
}
