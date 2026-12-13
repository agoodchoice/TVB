package com.etnet.ui.mainwindowbar.envinfo;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;

import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.limitalarm.report.LimitAlarmReportScreen;
import com.etnet.ui.limitalarm.report.ReadedChangeListener;

public class EnvInfoPanel extends Screen {

    private static int defaultWidth = 120;
    private static int defaultHeight = 55;

    private static UpdatableClock clock;
    private boolean isClockUpdated = false;
    private static boolean hasUnreadStatus = false;
    private static int lightStatus = 0;

    public EnvInfoPanel() {
        this.setOpaque(false);

        // backgroundIcon = ResManager.getIcon(StaticConst.ICON_EVENT_INFO);
        // alarmOn = ResManager.getIcon(StaticConst.ICON_ALARM_ON);
        // alarmOff = ResManager.getIcon(StaticConst.ICON_ALARM_OFF);
        // lightGreen = ResManager.getIcon(StaticConst.ICON_LIGHT_GREEN);
        // lightYellow = ResManager.getIcon(StaticConst.ICON_LIGHT_YELLOW);
        // lightRed = ResManager.getIcon(StaticConst.ICON_LIGHT_RED);

        lightNow = lightGreen;
        alarmLightLabel.setIcon(alarmOff);
        this.setLayout(new TableLayout(new double[][] { { 10d / defaultWidth, 30d / defaultWidth, 80d / defaultWidth },
                { 3d / defaultHeight, 30d / defaultHeight, 22d / defaultHeight } }));
        this.add(alarmLightLabel, "1, 1");
        reportPanel = LimitAlarmReportScreen.getInstance();
        ReadedChangeListener readedChangeListener = new ReadedChangeListener() {
            public void readed_changed(boolean hasUnread) {
                hasUnreadStatus = hasUnread;
                if (hasUnread && alarmLightLabel.getIcon() != alarmOn) {
                    alarmLightLabel.setIcon(alarmOn);
                    alarmLightLabel.repaint();
                    return;
                }
                if (!hasUnread && alarmLightLabel.getIcon() != alarmOff) {
                    alarmLightLabel.setIcon(alarmOff);
                    alarmLightLabel.repaint();
                    return;
                }
            }

        };
        reportPanel.getDataAccess().addReadedChangeListener(readedChangeListener);
        reportPanel.setReadedChangeListener(readedChangeListener);// Added by Stephen
        reportPanel.getAlarmChecker().setEnvInfoScreen(this);

        clock = new UpdatableClock();
        UpdatableClock.ClockTimeListener listner = new UpdatableClock.ClockTimeListener() {

            public void clockTimeChanged() {
                if (dateStr == null) {
                    SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
                    format.setTimeZone(IQClient.timeZone_GMT8);
                    dateStr = format.format(clock.getClockTime());
                }
                timeFormat.setTimeZone(IQClient.timeZone_GMT8);
                timeStr = timeFormat.format(clock.getClockTime());
                EnvInfoPanel.this.repaint();
            }
        };
        clock.addClockTimeListener(listner);
        alarmLightLabel.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                // reportPanel.setActive(true);
                IQClient.getInstance().getIqController().userPressedMenuitem(IQClient.LIMIT_ALARM_REPORT_ID);
            }
        });
    }

    private ImageIcon backgroundIcon;
    private ImageIcon alarmOn;
    private ImageIcon alarmOff;
    private static ImageIcon lightGreen;
    private static ImageIcon lightYellow;
    private static ImageIcon lightRed;
    private static ImageIcon lightNow;
    private JLabel alarmLightLabel = new JLabel() {
        public void paintComponent(Graphics g) {
            if (getIcon() == null || !(getIcon() instanceof ImageIcon)) {
                super.paintComponent(g);
                return;
            }
            ImageIcon icon = (ImageIcon) getIcon();
            double xRatio = (double) getWidth() / icon.getIconWidth();
            double yRatio = (double) getHeight() / icon.getIconHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.scale(xRatio, yRatio);
            icon.paintIcon(this, g2, 0, 0);
            g2.scale(1 / xRatio, 1 / yRatio);
        }
    };
    private String dateStr;
    private String timeStr;
    private Font dateFont = new Font("Arial", Font.BOLD, 13);
    private Font timeFont = new Font("Arial", Font.BOLD, 18);
    private Color dateColor = Color.YELLOW;
    private Color timeColor = Color.WHITE;
    private Color bgColor = Color.BLACK;
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");

    public void updateTime(Date date) {
        if (clock != null) {
            clock.updateTime(date);
            if (!isClockUpdated) {
                dateStr = new SimpleDateFormat("dd/MM/yyyy").format(clock.getClockTime());
                isClockUpdated = true;
            }
        }
    }

    public void paintComponent(Graphics g) {
        double xRatio = this.getWidth() / (double) defaultWidth;
        double yRatio = this.getHeight() / (double) defaultHeight;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.scale(xRatio, yRatio);

        paintBackground(g2);
        drawLight(g2);
        drawDateTime(g2);

        g2.scale(1.0 / xRatio, 1.0 / yRatio);
        g2.setPaintMode();
    }

    private void paintBackground(Graphics2D g2) {
        if (backgroundIcon != null) {
            double xRatio = (double) defaultWidth / backgroundIcon.getIconWidth();
            double yRatio = (double) defaultHeight / backgroundIcon.getIconHeight();
            g2.scale(xRatio, yRatio);
            backgroundIcon.paintIcon(this, g2, 0, 0);
            g2.scale(1.0 / xRatio, 1.0 / yRatio);
            g2.setPaint(bgColor);
            g2.fillRect(4, 0, this.getWidth(), this.getHeight());
        } else {
            g2.setPaint(this.getBackground());
            g2.fillRect(0, 0, this.getWidth(), this.getHeight());
        }
    }

    private void drawLight(Graphics2D g2) {
        if (lightNow != null) {
            double xRatio = (double) 13 / lightNow.getIconWidth();
            double yRatio = (double) 13 / lightNow.getIconHeight();
            g2.scale(xRatio, yRatio);
            lightNow.paintIcon(this, g2, 23, 45);
            g2.scale(1.0 / xRatio, 1.0 / yRatio);
        }
    }

    private void drawDateTime(Graphics2D g2) {
        if (dateStr != null) {
            g2.setPaint(dateColor);
            g2.setFont(dateFont);
            g2.drawString(dateStr, 45, 20);
        }
        if (timeStr != null) {
            g2.setPaint(timeColor);
            g2.setFont(timeFont);
            g2.drawString(timeStr, 40, 40);
        }
    }

    public static void setLight(int id) {
        lightStatus = id;
        switch (id) {
        case 0:
            lightNow = lightGreen;
            break;
        case 1:
            lightNow = lightYellow;
            break;
        case 2:
            lightNow = lightRed;
            break;
        }
    }

    public static void main(String[] args) {
        EnvInfoPanel infoPanel = new EnvInfoPanel();
        infoPanel.setPreferredSize(new Dimension(defaultWidth, defaultHeight));
        JFrame demo = new JFrame("Env Info Demo");
        demo.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        demo.setContentPane(infoPanel);
        demo.pack();
        demo.setVisible(true);
    }

    LimitAlarmReportScreen reportPanel;

    public void active(String code) {
    }

    public void inactive() {
    }

    public void setColor() {
        dateColor = ResManager.getColor("NewsBarScreen.ClockDateFgColor");
        timeColor = ResManager.getColor("NewsBarScreen.ClockTimeFgColor");
        bgColor = ResManager.getColor("NewsBarScreen.bgColor");

        backgroundIcon = ResManager.getIcon(StaticConst.ICON_EVENT_INFO);
        alarmOn = ResManager.getIcon(StaticConst.ICON_ALARM_ON);
        alarmOff = ResManager.getIcon(StaticConst.ICON_ALARM_OFF);
        lightGreen = ResManager.getIcon(StaticConst.ICON_LIGHT_GREEN);
        lightYellow = ResManager.getIcon(StaticConst.ICON_LIGHT_YELLOW);
        lightRed = ResManager.getIcon(StaticConst.ICON_LIGHT_RED);

        switch (lightStatus) {
        case 0:
            lightNow = lightGreen;
            break;
        case 1:
            lightNow = lightYellow;
            break;
        case 2:
            lightNow = lightRed;
            break;
        }

        if (hasUnreadStatus && alarmLightLabel.getIcon() != alarmOn) {
            alarmLightLabel.setIcon(alarmOn);
            alarmLightLabel.repaint();
            return;
        }
        if (!hasUnreadStatus && alarmLightLabel.getIcon() != alarmOff) {
            alarmLightLabel.setIcon(alarmOff);
            alarmLightLabel.repaint();
            return;
        }

        this.repaint();
    }

    public void setFont() {
    }

    public void setText() {
    }

    public void update(DataStruct dataStruct) {
    }

    public Date getTime() {
        return clock.getClockTime();
    }

    public static UpdatableClock getClock() {
        return clock;
    }

}
