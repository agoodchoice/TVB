package com.etnet.ui.securitylist;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.securitylist.bean.SecurityDataAccess;
import com.etnet.ui.securitylist.bean.SecurityInfo;

public class SecurityListTableCellRender extends DefaultTableCellRenderer {
    Color oddRowBgColor = Color.WHITE;
    Color evenRowbBgColor = new Color(238, 238, 238);
    Color textColor = Color.BLACK;
    Color BGColor = null;
    Font font;
    Font wordsFont = ResManager.getFont("BrokerListScreen.TableContentNameFont");
    Font wordEngFont = ResManager.getFont("BrokerListScreen.TableContentEngNameFont");
    Font numberFont = ResManager.getFont("BrokerListScreen.TableContentValueFont");

    SecurityDataAccess dataAccess;

    public SecurityDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SecurityDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public SecurityListTableCellRender() {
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
        } else if (column == 2) {
            font = wordsFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else if (column == 3) {
            font = wordsFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else {
            font = wordsFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);

        if (row % 2 == 0) {
            this.setBackground(evenRowbBgColor);
        } else
            this.setBackground(oddRowBgColor);
        // Edited By Kenneth For BrokerList Highlight v6.9
        String highlightCode = dataAccess.getHighlightCode();
        SecurityInfo info = dataAccess.getData(row);
        if (info != null && highlightCode != null && BGColor != null) {
            if (highlightCode.equalsIgnoreCase(info.getCode())) {
                this.setBackground(BGColor);
                table.setRowSelectionInterval(row, row);
            }
        }
        // End Edited

        this.setForeground(textColor);
        this.setValue(value);

        return this;
    }

    public void setColor() {
        textColor = ResManager.getColor("SecurityListTextColor");
        oddRowBgColor = ResManager.getColor("RowBGColor_1");
        evenRowbBgColor = ResManager.getColor("RowBGColor_2");
        // Edited By Kenneth For BrokerList Highlight
        BGColor = ResManager.getColor("BrokerList.HighLight");
        // End Edited
    }

    public void setFont() {
        wordsFont = ResManager.getFont("BrokerListScreen.TableContentNameFont");
        wordEngFont = ResManager.getFont("BrokerListScreen.TableContentEngNameFont");
        numberFont = ResManager.getFont("BrokerListScreen.TableContentValueFont");
    }
}
