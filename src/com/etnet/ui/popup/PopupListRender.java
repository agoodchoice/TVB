package com.etnet.ui.popup;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;

import com.etnet.actions.bean.KeyboardStruct;
import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;

/**
 * @classname : PopupListRender.java
 * @author : chris
 * @version :
 * @data : 2010-11-2
 */
public class PopupListRender extends JPanel implements ListCellRenderer {

	double autoResizeRatio = IQController.monitorRatio;
    JLabel numJl;
    JLabel infoJl;
    PopupDialog parent;
    Font numFont = ResManager.getFont("StarMenu.numFont");
    Font listTextFont = ResManager.getFont("StarMenu.listTextFont");

    Color dialogBgColor = ResManager.getColor("StarMenu.dialogBgColor");
    Color listHighLightColor = ResManager.getColor("StarMenu.listHighLightColor");

    public PopupListRender(PopupDialog parent) {
        this.parent = parent;
        this.setLayout(new BorderLayout());
        numJl = new JLabel();
        infoJl = new JLabel();
        this.add(numJl, BorderLayout.WEST);
        this.add(infoJl, BorderLayout.CENTER);
    }

    public void setFont() {
        numFont = ResManager.getFont("StarMenu.numFont",autoResizeRatio);
        listTextFont = ResManager.getFont("StarMenu.listTextFont",autoResizeRatio);
    }

    public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
            boolean cellHasFocus) {
        if (isSelected) {
            this.setBackground(listHighLightColor);
        } else {
            this.setBackground(dialogBgColor);

        }

        if (value != null) {
            final KeyboardStruct keyboardStruct = (KeyboardStruct) value;
            numJl.setPreferredSize(new Dimension((int)(32*autoResizeRatio), (int)(18*autoResizeRatio)));
            infoJl.setPreferredSize(new Dimension((int)(78*autoResizeRatio), (int)(18*autoResizeRatio)));
            numJl.setText(keyboardStruct.getKey());
            numJl.setFont(numFont);

            String text = "";
            switch (ResManager.getLanguage()) {
            case ResManager.TC:
                text = keyboardStruct.getNameTc();
                break;
            case ResManager.SC:
                text = keyboardStruct.getNameSc();
                break;
            case ResManager.ENG:
                text = keyboardStruct.getNameEn();
                break;

            default:
                break;
            }
            infoJl.setText(text);
            infoJl.setFont(listTextFont);
            if (!this.checkIfHaveAccessRightForStarMenu(keyboardStruct.getKey())) { // not related right , set color to
                // gray
                numJl.setForeground(Color.LIGHT_GRAY);
                infoJl.setForeground(Color.LIGHT_GRAY);
            } else {
                numJl.setForeground(null);
                infoJl.setForeground(null);
            }
        } else {
            numJl.setText(null);
            infoJl.setText(null);
            infoJl.setBackground(dialogBgColor);
        }
        return this;
    }

    public boolean checkIfHaveAccessRightForStarMenu(String key) {
        if (!IQClient.getInstance().getAccessRightController().hasFutureDisRight()
                && (key.equals("31") || key.equals("32"))) {
            return false;
        } else if (!IQClient.getInstance().getAccessRightController().isPermitted(IQClient.FUTURE_PRICE_DEPTH_ID)
                && key.equals("33")) {
            return false;
        } else if (!IQClient.getInstance().getAccessRightController().isPermitted(IQClient.OPTION_INDEX_ID)
                && key.equals("34")) {
            return false;
        } else if (!AccessRightController.getInstance().isHaveAShareAccessRight() && key.startsWith("8")) {
            return false;
        } else if (!AccessRightController.getInstance().isHaveSHShareAccessRight() && key.startsWith("84")) {
            return false;
        } else if (!AccessRightController.getInstance().isHaveSZShareAccessRight() && key.startsWith("85")) {
            return false;
        }
        return true;
    }
}
