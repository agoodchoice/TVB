package com.etnet.ui.mainwindowbar.newsbar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.ImageLabel;
import com.etnet.ui.mainwindowbar.newsbar.bean.NewsDataAccess;
import com.etnet.ui.translog.Util;

public class RumourPanel extends InnerPanel {

    public RumourPanel() {
        createGUI();
    }

    NewsDataAccess dataAccess;

    IQLabel rumourLabel = new IQLabel();
    IQLabel rumourTimeLabel = new IQLabel();
    IQLabel rumourTextLabel = new IQLabel();
    ImageLabel changePanelLabel = new ImageLabel();

    public ImageLabel getChangePanelLabel() {
        return changePanelLabel;
    }

    public void setChangePanelLabel(ImageLabel changePanelLabel) {
        this.changePanelLabel = changePanelLabel;
    }

    public void createGUI() {

        double width = 770;

        if (IQClient.isHsbcNewsFilter) {
            double[][] size = { { 5 / width, 70 / width, 50 / width, 620 / width, 30 / width }, { TableLayout.FILL } };
            this.setLayout(new TableLayout(size));
            this.add(rumourTextLabel, "1,0");
            this.add(rumourTimeLabel, "2,0");
            this.add(rumourLabel, "3,0,4,0");
        } else {
            double[][] size = { { 70 / width, 50 / width, 620 / width, 30 / width }, { TableLayout.FILL } };
            this.setLayout(new TableLayout(size));
            this.add(rumourTextLabel, "0,0");
            this.add(rumourTimeLabel, "1,0");
            this.add(rumourLabel, "2,0");
            this.add(changePanelLabel, "3,0");
            rumourTextLabel.setPreString("  ");
        }

        rumourTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        // rumourTextLabel.setPreString("  ");
        rumourTimeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        rumourLabel.setHorizontalAlignment(SwingConstants.LEFT);

        rumourLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                NewsInfo info = dataAccess.getRumourInfo();
                if (info != null) {
                    // System.out.println("NewsID: " + info.getNewsID());
                    // System.out.println("NewsType: " + info.getNewsType());
                    Map map = IQController.getInstance().getParamMap(IQClient.NEWS_ID);
                    map.put(StaticConst.SCREENPARAM_NEWSID, info.getNewsID());
                    map.put(StaticConst.SCREENPARAM_NEWSTYPE, info.getNewsType());
                    IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
                }
            }

            public void mouseEntered(MouseEvent e) {
                if (rumourLabel.getText() != null && !rumourLabel.getText().equals("")) {
                    Object source = e.getSource();
                    if (source instanceof JComponent) {
                        ((JComponent) source).setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    }
                }
            }

            public void mouseExited(MouseEvent e) {
                if (rumourLabel.getText() != null && !rumourLabel.getText().equals("")) {
                    Object source = e.getSource();
                    if (source instanceof JComponent) {
                        ((JComponent) source).setCursor(Cursor.getDefaultCursor());
                    }
                }
            }
        });
    }

    public static void main(String[] args) {
        Util.testPanel(new RumourPanel(), 890, 30);
    }

    public void refreshRumour(NewsInfo info) {
        if (info != null) {
            rumourLabel.setText(info.getNewsHeadLine());
            String time = info.getNewsDateTime();
            if (time != null) {
                rumourTimeLabel.setText(Util.timeFormat(time));
            }
        } else {
            clear();
        }
    }

    public void clear() {
        rumourLabel.setText(null);
        rumourTimeLabel.setText(null);
    }

    private boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                dataAccess.requestRumourData();
            } else {
                dataAccess.unRequestRumourData();
            }
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    public NewsDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(NewsDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("NewsBarScreen.PriceTickerBgColor");
        Color fgColor = ResManager.getColor("MumorBarScreen.TextFgColor");
        Color whiteColor = ResManager.getColor("Price_Ticker_Text");

        this.setBackground(bgColor);

        rumourLabel.setForeground(fgColor);
        rumourTimeLabel.setForeground(fgColor);
        rumourTextLabel.setForeground(whiteColor);
        changePanelLabel.setImage(ResManager.getIcon(StaticConst.ICON_ROTATE_NEWS));
    }

    public void setFont() {
        Font wordFont = ResManager.getFont("NewsBarText");
        Font chiFont = ResManager.getFont("NewsBarTextChi");
        Font numberFont = ResManager.getFont("NewsBarTime");
        rumourLabel.setBaseFont(chiFont);
        rumourTimeLabel.setBaseFont(numberFont);
        rumourTextLabel.setBaseFont(wordFont);
    }

    public void setText() {
        // rumourTextLabel.setText(ResManager.getText("NewsBarScreen.RUMOUR"));
        if (IQClient.isHsbcNewsFilter) {
            rumourTextLabel.setText(ResManager.getText("NewsBarScreen.RUMOUR_HSBC"));
        } else {
            rumourTextLabel.setText(ResManager.getText("NewsBarScreen.RUMOUR"));
        }
    }

}
