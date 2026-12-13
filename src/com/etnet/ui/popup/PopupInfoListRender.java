package com.etnet.ui.popup;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;

/**
 * @classname : PopupInfoListRender.java
 * @author : chris
 * @version :
 * @data : 2010-12-27
 */
public class PopupInfoListRender extends JPanel implements ListCellRenderer {

    DotLabel dotLabel;
    InfoLabel infoLabel;
    PopupInfoStruct infoStruct;
    int height = 18;
    Font font = ResManager.getFont("StarMenu.infoListTextFont");
    double autoResizeRatio = IQController.monitorRatio;

    public PopupInfoListRender() {
        this.setLayout(new BorderLayout());
        dotLabel = new DotLabel();
        infoLabel = new InfoLabel();
        dotLabel.setFont(font);
        infoLabel.setFont(font);
//        infoLabel.setBorder(BorderFactory.createLineBorder(Color.red));
        this.add(dotLabel, BorderLayout.WEST);
        this.add(infoLabel, BorderLayout.CENTER);
    }

    public void setFont() {
        font = ResManager.getFont("StarMenu.infoListTextFont",autoResizeRatio);
        dotLabel.setFont(font);
        infoLabel.setFont(font);
    }

    public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
            boolean cellHasFocus) {
        if (value != null) {
            infoStruct = (PopupInfoStruct) value;
            dotLabel.setStruct(infoStruct);
            infoLabel.setStruct(infoStruct);
        }
        return this;
    }

    class DotLabel extends JLabel {
        double x = 0;
        double y = 8;
        int len = 5;

        public void setStruct(PopupInfoStruct infoStruct) {
            this.setPreferredSize(new Dimension((int)(8*autoResizeRatio), (int)((height * infoStruct.getSize(ResManager.getLanguage()) + 5)*autoResizeRatio)));
            repaint();
        }

        @Override
        public void paint(Graphics g) {
            super.paint(g);

            // System.err.println("in DotLabel ,  IsInfoListEmpty()=" + IsInfoListEmpty() + "\t infoStruct=" +
            // infoStruct);

            if (!infoStruct.isEmpty()) {
                ((Graphics2D) g).fill(new Ellipse2D.Double(x*autoResizeRatio, y*autoResizeRatio, len*autoResizeRatio, len*autoResizeRatio));
            }
        }
    }

    class InfoLabel extends JLabel {
        int x = 4;
        int y = 15;

        public void setStruct(PopupInfoStruct infoStruct) {

            if (infoStruct.isEmpty()) {
                this.setPreferredSize(new Dimension((int)((PopupDialog.WIDTH / 2 - 30)*autoResizeRatio), (int)((height * 15 + 5)*autoResizeRatio)));
            } else {
                this.setPreferredSize(new Dimension((int)((PopupDialog.WIDTH / 2 - 30)*autoResizeRatio), (int)((height
                        * infoStruct.getSize(ResManager.getLanguage()) + 5)*autoResizeRatio)));
            }
            repaint();
        }

        @Override
        public void paint(Graphics g) {
            super.paint(g);
            List<String> popList = infoStruct.getList(ResManager.getLanguage());

            boolean isEmpty = infoStruct.isEmpty();

            if (popList != null) {
                for (int i = 0; i < popList.size(); i++) {
                    String tc = popList.get(i);
                    g.drawString(tc, (int)(x*autoResizeRatio), (int)((y + (height * i))*autoResizeRatio));
                }
            }

            // To draw User ID, when there is no text to show in the screen
            if (isEmpty == true) {

                String showText = ResManager.getText("Popup.UserID");

                String showUseName = IQClient.USER;
                String[] subNameArray = IQClient.USER.split("_");

                if (subNameArray != null && subNameArray.length > 1) {
                    showUseName = subNameArray[1];
                }

                showText += showUseName;
                g.drawString(showText, (int)(50*autoResizeRatio), (int)(190*autoResizeRatio));
            }

        }
    }
}
