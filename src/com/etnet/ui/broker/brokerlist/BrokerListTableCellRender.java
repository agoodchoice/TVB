package com.etnet.ui.broker.brokerlist;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.ui.ResManager;
import com.etnet.ui.broker.brokerlist.bean.BrokerDataAccess;
import com.etnet.ui.broker.brokerlist.bean.BrokerInfo;
import com.etnet.ui.componets.IQTable;

public class BrokerListTableCellRender extends DefaultTableCellRenderer {
    Color whiteColor;
    Color grayColor;
    Color blackColor;
    // Edited By Kenneth For BrokerList Highlight
    Color BGColor;
    // End Edited
    // Font comboBoxFont = ResManager.getFont("BrokerListScreen.TableHeaderNameFont");
    Font wordFont = ResManager.getFont("BrokerListScreen.TableContentNameFont");
    Font wordEngFont = ResManager.getFont("BrokerListScreen.TableContentEngNameFont");
    Font numberFont = ResManager.getFont("BrokerListScreen.TableContentValueFont");
    Font font = null;

    BrokerDataAccess dataAccess;

    public BrokerDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(BrokerDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public BrokerListTableCellRender() {
        super();
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (column == 0) {
            font = numberFont;
            this.setHorizontalAlignment(SwingConstants.CENTER);
        } else if (column == 1) {
            font = wordEngFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else {
            font = wordFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);

        if (row % 2 == 0) {
            this.setBackground(grayColor);
        } else
            this.setBackground(whiteColor);

        // Edited By Kenneth For BrokerList Highlight v6.9
        String highlightCode = dataAccess.getHighlightCode();
        BrokerInfo info = dataAccess.getData(row);
        if (info != null && highlightCode != null && BGColor != null) {
            if (highlightCode.equalsIgnoreCase(info.getCode())) {
                this.setBackground(BGColor);
                table.setRowSelectionInterval(row, row);
            }
        }
        // End Edited

        this.setForeground(blackColor);
        this.setValue(value);

        return this;
    }

    public void setColor() {
        whiteColor = ResManager.getColor("BrokerListTablewhiteColor");
        grayColor = ResManager.getColor("BrokerListTablegrayColor");
        blackColor = ResManager.getColor("BrokerListTableblackColor");
        // Edited By Kenneth For BrokerList Highlight
        BGColor = ResManager.getColor("BrokerList.HighLight");
        // End Edited
    }

    public void setFont() {
        wordFont = ResManager.getFont("BrokerListScreen.TableContentNameFont");
        wordEngFont = ResManager.getFont("BrokerListScreen.TableContentEngNameFont");
        numberFont = ResManager.getFont("BrokerListScreen.TableContentValueFont");
    }

    public void setText() {

    }
}
