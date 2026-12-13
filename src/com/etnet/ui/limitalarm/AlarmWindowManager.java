package com.etnet.ui.limitalarm;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Timer;
import java.util.TimerTask;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.RootPaneContainer;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.limitalarm.report.LimitAlarmReportTabelModel;
import com.etnet.ui.limitalarm.report.bean.LimitAlarmReport;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IWTUtilities;
import com.etnet.ui.util.IndexFutureUtil;

public class AlarmWindowManager {

    private static Component baseComp;
    private static RootPaneContainer topContainer;
    private static Timer timer = new Timer();
    private static JPanel popupView1;
    private static JPanel popupView2;
    private static JPanel popupViewB1;
    private static JPanel popupViewB2;
    private static JDialog popupContainer1 = new JDialog();
    private static JDialog popupContainer2 = new JDialog();
    private static long view1VisibleStart;
    private static long view1VisibleLeftTime;
    private static long view2VisibleStart;
    private static long view2VisibleLeftTime;
    private static long DefaultVisibleTimeLength = 5000;
    private static TimerTask closeTask1;
    private static TimerTask closeTask2;

    private static Timer timerB = new Timer();
    private static long view1VisibleStartB;
    private static long view1VisibleLeftTimeB;
    private static long view2VisibleStartB;
    private static long view2VisibleLeftTimeB;
    private static TimerTask closeTaskB1;
    private static TimerTask closeTaskB2;
    private static final DecimalFormat doubleFormat = new DecimalFormat("0.000");
    private static final DecimalFormat CPFormat = new DecimalFormat("##.000%");

    // static double autoResizeRatio =IQController.ratio;
    private static double autoResizeRatio = TableLayout.ratio;
    private static double previousAutoResizeRatio = 0.0;
  
    private static void setAutoResizeRatio(double autoResizeRatio) {
		AlarmWindowManager.autoResizeRatio = autoResizeRatio;
	}
    
    private static double getAutoResizeRatio() {
        return AlarmWindowManager.autoResizeRatio;
    }

	static {
        popupContainer1.setUndecorated(true);
        popupContainer2.setUndecorated(true);
        popupContainer1.setFocusableWindowState(false);
        // popupContainer1.setFocusable(false);
        popupContainer2.setFocusableWindowState(false);
        // popupContainer2.setFocusable(false);
        popupContainer1.setAlwaysOnTop(true);
        popupContainer2.setAlwaysOnTop(true);
    }

    public static synchronized void popup(Component owner, Object obj) {
        boolean isFullScreen = false;
        // if (IQClient.getInstance() instanceof Applet) {
        // try {
        // if (!IQClient.startFromMIQ) {
        // Object jsObject = JSHandler.callJSWithRtnVal(IQClient.getInstance(), "isFullScreen",
        // new Object[] {});
        // if (jsObject != null) {
        // String jsString = (String) jsObject;
        // // System.out.println("jsString : " + jsString);
        // if (jsString.equals("true")) {
        // isFullScreen = true;
        // } else {
        // isFullScreen = false;
        // }
        // }
        // } else {
        // if (owner != null)
        // isFullScreen = checkIfFull(owner);
        // }
        //
        // } catch (Exception e) {
        // // TODO: handle exception
        // isFullScreen = true;
        // }
        //
        // } else {
        // if (owner != null)
        // isFullScreen = checkIfFull(owner);
        // }
        if (owner != null)
            isFullScreen = checkIfFull(owner);
        if (!owner.isShowing()) {
            return;
        }
        JFrame jFrame = getParentFrame(owner);
        // isFullScreen = true;
        // if (jFrame instanceof JFrame) {
        // if (((JFrame) jFrame).getExtendedState() == JFrame.MAXIMIZED_BOTH) {
        if (ResManager.isLimitAlarmInside()) {
            popupNormal(owner, obj);
            return;
        } else if (isFullScreen && !ResManager.isLimitAlarmInside()) {
            inBottom = false;
            popupSep(owner, obj);
            return;
        }
        // }
        inBottom = true;
        popupSep(owner, obj);
    }

    private static int xOff = 2;
    private static int yOff = 2;
    Insets scrInsets;
    private static int insetTop;
    private static int insetBottom;
    private static int insetLeft;
    private static int insetRight;

    public static boolean checkIfFull(Component owner) {
        Insets scrInsets = Toolkit.getDefaultToolkit().getScreenInsets(
                                                                       GraphicsEnvironment
                                                                               .getLocalGraphicsEnvironment()
                                                                               .getDefaultScreenDevice()
                                                                               .getDefaultConfiguration());
        Dimension scrSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenW = scrSize.width;
        int screenH = scrSize.height;
        insetTop = scrInsets.top;
        insetBottom = scrInsets.bottom;
        insetLeft = scrInsets.left;
        insetRight = scrInsets.right;
        topContainer = getTopContainer(owner);
        if (topContainer != null && topContainer.getContentPane() != null) {
            int IQWidth = topContainer.getContentPane().getWidth();
            int IQHeight = topContainer.getContentPane().getHeight();
            try {
                int IQX = (int) topContainer.getContentPane().getLocationOnScreen().getX();
                int IQY = (int) topContainer.getContentPane().getLocationOnScreen().getY();
                // System.out.println("IQX : " + IQX + ", IQY :" + IQY + ", IQWidth : " + IQWidth + ", IQHeight : " +
                // IQHeight
                // + ", screenx : " + (screenW - insetLeft - insetRight) + ", screeny : "
                // + (screenH - insetTop - insetBottom));
                if ((IQX + IQWidth) >= (screenW - insetLeft - insetRight - xOff)
                        && (IQY + IQHeight) >= (screenH - insetTop - insetBottom - yOff)) {
                    return true;
                }
            } catch (Exception e) {
                // TODO: handle exception
            }
        }
        return false;
    }

    static boolean isSep = false;
    static boolean inBottom = false;
    static int width = (int)(250*autoResizeRatio);
    static int height = (int)(110*autoResizeRatio);
    

    public static void popupSep(Component owner, Object obj) {
        isSep = true;
        int popupCount = 0;
        if (popupContainer1 != null) {
            if (popupContainer1.isVisible()
                    && (System.currentTimeMillis() - view1VisibleStartB) >= view1VisibleLeftTimeB) {
                popupContainer1.setVisible(false);
            }
            if (popupContainer1.isVisible()) {
                popupCount++;
            } else if (closeTaskB1 != null) {
                closeTaskB1.cancel();
            }
        }
        if (popupContainer2 != null) {
            if (popupContainer2.isVisible()
                    && (System.currentTimeMillis() - view2VisibleStartB) >= view2VisibleLeftTimeB) {
                popupContainer2.setVisible(false);
            }
            if (popupContainer2.isVisible()) {
                popupCount++;
            } else if (closeTaskB2 != null) {
                closeTaskB2.cancel();
            }
        }
        if (popupCount >= 2) {
            return;
        }
        
        if (IQController.monitorRatio > 1.0) {
            setAutoResizeRatio(IQController.monitorRatio);
        } else {
            setAutoResizeRatio(1.0);
        }
        
        width = (int)(250*getAutoResizeRatio());
        height = (int)(110*getAutoResizeRatio());
        
        JPanel popupView = null;
        if (obj instanceof LimitAlarmReport) {
            LimitAlarmReport report = (LimitAlarmReport) obj;
            popupView = getPopupView(report);
        } else if (obj instanceof NewsInfo) {
            popupView = getNewsView((NewsInfo) obj);
        }
        if (popupView == null) {
            return;
        }
        // 0, IWTUtilities.getScreenHeight() - this.getHeight() - 12

        int x = 0;
        int y = 0;

        if (inBottom) {
            IWTUtilities.getScreenSize(popupContainer1);
            x = IWTUtilities.getScreenWidth() - width + insetLeft;
            y = IWTUtilities.getScreenHeight() - height + insetTop;
        } else {
            if (baseComp != owner) {
                setBaseComp(owner);
                topContainer = getTopContainer(owner);
                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();
            } else {
                topContainer = getTopContainer(owner);
                if (topContainer == null) {
                    return;
                }
            }
            // Point p = getRBPoint(topContainer, baseComp);
            // x = (int) (p.getX() - width);
            // y = (int) (p.getY() - height);
            x = (int) (topContainer.getContentPane().getLocationOnScreen().getX()
                    + topContainer.getContentPane().getWidth() - width);
            y = (int) (topContainer.getContentPane().getLocationOnScreen().getY()
                    + topContainer.getContentPane().getHeight() - baseComp.getHeight() - height);
            // System.out.println(topContainer.getContentPane().getLocationOnScreen().getY() + ", " +
            // topContainer.getContentPane().getHeight() + ", " + baseComp.getHeight() - height);
        }

        if (popupCount == 0) {
            popupViewB1 = popupView;
            // popupView1.setBounds((int) p.getX() - width, (int) p.getY() - height, width, height);
//            popupViewB1.setPreferredSize(new Dimension(width, height));
//            popupContainer1.setSize(new Dimension(width, height));
            
            popupViewB1.setPreferredSize(new Dimension(width, height));
            popupContainer1.setSize(new Dimension(width, height));
            
            popupContainer1.setLocation(x, y);
            popupContainer1.add(popupViewB1, 0);
            
            popupContainer1.setVisible(true);   
            
            view1VisibleStartB = System.currentTimeMillis();
            view1VisibleLeftTimeB = DefaultVisibleTimeLength;
            closeTaskB1 = new TimerTask() {
                public void run() {
                    // popupContainer1.remove(popupViewB1);
                    popupContainer1.setVisible(false);
                }
            };
            timerB.schedule(closeTaskB1, view1VisibleLeftTimeB);
        } else if (popupCount == 1 && popupViewB1.isVisible()) {
            popupViewB2 = popupView;
            // popupView2.setBounds((int) p.getX() - width, (int) p.getY() - 2 * height, width, height);
            // layeredPane.add(popupView2, JLayeredPane.POPUP_LAYER, 0);
            // popupView2.setVisible(true);
            popupViewB2.setPreferredSize(new Dimension(width, height));
            popupContainer2.setSize(new Dimension(width, height));
            popupContainer2.setLocation(x, y - height);
            popupContainer2.add(popupViewB2, 0);
            
            popupContainer2.setVisible(true);  //Rocky ... 
            
            view2VisibleStartB = System.currentTimeMillis();
            view2VisibleLeftTimeB = DefaultVisibleTimeLength;
            closeTaskB2 = new TimerTask() {
                public void run() {
                    // popupContainer2.remove(popupViewB2);
                    popupContainer2.setVisible(false);
                }
            };
            timerB.schedule(closeTaskB2, view2VisibleLeftTimeB);
        } else if (popupCount == 1 && popupViewB2.isVisible()) {
            closeTaskB2.cancel();
            view1VisibleLeftTimeB = view2VisibleLeftTimeB - (System.currentTimeMillis() - view2VisibleStartB);
            popupViewB1 = popupViewB2;

            popupViewB2 = popupView;
            // popupView2.setBounds((int) p.getX() - width, (int) p.getY() - 2 * height, width, height);
            // popupView2.setVisible(true);
            // layeredPane.add(popupView2, JLayeredPane.POPUP_LAYER, 0);
            popupViewB2.setPreferredSize(new Dimension(width, height));
            popupContainer2.setSize(new Dimension(width, height));
            popupContainer2.setLocation(x, y - height);
            popupContainer2.add(popupViewB2, 0);
            
            popupContainer2.setVisible(true);  //Rocky ....
            
            view2VisibleStartB = System.currentTimeMillis();
            view2VisibleLeftTimeB = DefaultVisibleTimeLength;
            closeTask2 = new TimerTask() {
                public void run() {
                    // popupContainer2.remove(popupViewB2);
                    popupContainer2.setVisible(false);
                }
            };
            timerB.schedule(closeTaskB2, view2VisibleLeftTimeB);

            // popupView1.setBounds((int) p.getX() - width, (int) p.getY() - height, width, height);
            // layeredPane.add(popupView1, JLayeredPane.POPUP_LAYER, 0);
            // popupView1.setVisible(true);
            popupViewB1.setPreferredSize(new Dimension(width, height));
            popupContainer1.setSize(new Dimension(width, height));
            popupContainer1.setLocation(x, y);
            popupContainer1.add(popupViewB1, 0);
            
            popupContainer1.setVisible(true); //Rocky...
            
            view1VisibleStartB = System.currentTimeMillis();
            closeTaskB1 = new TimerTask() {
                public void run() {
                    // popupContainer1.remove(popupViewB1);
                    popupContainer1.setVisible(false);
                }
            };
            timerB.schedule(closeTaskB1, view1VisibleLeftTimeB);

        }
    }

    public static void popupNormal(Component owner, Object obj) {
        isSep = false;
        if (baseComp != owner) {
            setBaseComp(owner);
            topContainer = getTopContainer(owner);
            if (topContainer == null) {
                return;
            }
            layeredPane = topContainer.getLayeredPane();
        } else {
            topContainer = getTopContainer(owner);
            if (topContainer == null) {
                return;
            }
        }
        // JFrame jFrame = getParentFrame(owner);
        // if(jFrame instanceof JFrame){
        // System.out.println("ExtendedState" + ((JFrame) jFrame).getExtendedState());
        // }
        layeredPane = topContainer.getLayeredPane();
        int popupCount = 0;
        if (popupView1 != null) {
            if (popupView1.isVisible() && (System.currentTimeMillis() - view1VisibleStart) >= view1VisibleLeftTime) {
                popupView1.setVisible(false);
            }
            if (popupView1.isVisible()) {
                popupCount++;
            } else if (closeTask1 != null) {
                closeTask1.cancel();
            }
        }
        if (popupView2 != null) {
            if (popupView2.isVisible() && (System.currentTimeMillis() - view2VisibleStart) >= view2VisibleLeftTime) {
                popupView2.setVisible(false);
            }
            if (popupView2.isVisible()) {
                popupCount++;
            } else if (closeTask2 != null) {
                closeTask2.cancel();
            }
        }
        if (popupCount >= 2) {
            return;
        }
        
        if (IQController.monitorRatio > 1.0) {
            setAutoResizeRatio(TableLayout.ratio);
        } else {
            setAutoResizeRatio(1.0);
        }
        
        int width = (int)(250*getAutoResizeRatio());
        int height = (int)(110*getAutoResizeRatio());
        
        JPanel popupView = null;
        if (obj instanceof LimitAlarmReport) {
            LimitAlarmReport report = (LimitAlarmReport) obj;
            popupView = getPopupView(report);
        } else if (obj instanceof NewsInfo) {
            popupView = getNewsView((NewsInfo) obj);
        }
        if (popupView == null) {
            return;
        }
        Point p = getRBPoint(topContainer, baseComp);
//        int width = (int)(250*autoResizeRatio);
//        int height = (int)(110*autoResizeRatio);
        

        if (popupCount == 0) {
            popupView1 = popupView;
            popupView1.setBounds((int) p.getX() - width, (int) p.getY() - height, width, height);
            
//            System.err.println("In AlarmWindowManager, PopupView width="+width+" height="+height + " autoResizeRatio=" + autoResizeRatio);
            
            layeredPane.add(popupView1, JLayeredPane.POPUP_LAYER, 0);
            popupView1.setVisible(true);
            view1VisibleStart = System.currentTimeMillis();
            view1VisibleLeftTime = DefaultVisibleTimeLength;
            closeTask1 = new TimerTask() {
                public void run() {
                    popupView1.setVisible(false);
                }
            };
            timer.schedule(closeTask1, view1VisibleLeftTime);
        } else if (popupCount == 1 && popupView1.isShowing()) {
            popupView2 = popupView;
            popupView2.setBounds((int) p.getX() - width, (int) p.getY() - 2 * height, width, height);
            layeredPane.add(popupView2, JLayeredPane.POPUP_LAYER, 0);
            popupView2.setVisible(true);
            view2VisibleStart = System.currentTimeMillis();
            view2VisibleLeftTime = DefaultVisibleTimeLength;
            closeTask2 = new TimerTask() {
                public void run() {
                    popupView2.setVisible(false);
                }
            };
            timer.schedule(closeTask2, view2VisibleLeftTime);
        } else if (popupCount == 1 && popupView2.isShowing()) {
            closeTask2.cancel();
            view1VisibleLeftTime = view2VisibleLeftTime - (System.currentTimeMillis() - view2VisibleStart);
            popupView1 = popupView2;

            popupView2 = popupView;
            popupView2.setBounds((int) p.getX() - width, (int) p.getY() - 2 * height, width, height);
            popupView2.setVisible(true);
            layeredPane.add(popupView2, JLayeredPane.POPUP_LAYER, 0);
            view2VisibleStart = System.currentTimeMillis();
            view2VisibleLeftTime = DefaultVisibleTimeLength;
            closeTask2 = new TimerTask() {
                public void run() {
                    popupView2.setVisible(false);
                }
            };
            timer.schedule(closeTask2, view2VisibleLeftTime);

            popupView1.setBounds((int) p.getX() - width, (int) p.getY() - height, width, height);
            layeredPane.add(popupView1, JLayeredPane.POPUP_LAYER, 0);
            popupView1.setVisible(true);
            view1VisibleStart = System.currentTimeMillis();
            closeTask1 = new TimerTask() {
                public void run() {
                    popupView1.setVisible(false);
                }
            };
            timer.schedule(closeTask1, view1VisibleLeftTime);

        }
    }

    static JLayeredPane layeredPane;

    private static LimitAlertWindow window1;
    private static LimitAlertWindow window2;
    
    private static JLabel titleLabel = new JLabel();
    
    public static JPanel getPopupViewB(LimitAlarmReport report) {
        LimitAlertWindow window = new LimitAlertWindow();
        window.detailLabel.setText(detail_Tip);
        window.setInfo(report);
        window.setFont();
        return getPopupView(window, limit_alarm_title);
    }

    public static synchronized JPanel getPopupView(LimitAlarmReport report) {
        LimitAlertWindow window = null;
        if (window1 == null) {
            window1 = new LimitAlertWindow();
        }
        if (!window1.isShowing()) {
            window = window1;
        }
        if (window == null) {
            if (window2 == null) {
                window2 = new LimitAlertWindow();
            }
            if (!window2.isShowing()) {
                window = window2;
            }
        }
        if (window == null) {
            return null;
        }

        window.detailLabel.setText(detail_Tip);
        window.setInfo(report);
        window.setFont();
        return getPopupView(window, limit_alarm_title);
    }

    private static NewsWindow newsWindow1;
    private static NewsWindow newsWindow2;

    public static JPanel getNewsViewB(NewsInfo info) {
        NewsWindow window = new NewsWindow();
        window.setNews(info);
        return getPopupView(window, news_alert_title);
    }

    public static JPanel getNewsView(NewsInfo info) {
        NewsWindow window = null;
        if (newsWindow1 == null) {
            newsWindow1 = new NewsWindow();
        }
        if (!newsWindow1.isShowing()) {
            window = newsWindow1;
        }
        if (window == null) {
            if (newsWindow2 == null) {
                newsWindow2 = new NewsWindow();
            }
            if (!newsWindow2.isShowing()) {
                window = newsWindow2;
            }
        }
        if (window == null) {
            return null;
        }
        window.setNews(info);
        return getPopupView(window, news_alert_title);
    }

    private static synchronized JPanel getPopupView(Component content, String title) {
        JPanel contentPane = new JPanel();
        
        contentPane.setLayout(new TableLayout(new double[][] { { 5 / 250d, 240 / 250d, 5 / 250d },
                { 25 / 110d, 80 / 110d, 5 / 110d } }));
      
//        AlarmWindowManager.setAutoResizeRatio(info.clearthought.layout.TableLayout.ratio);        
//         autoResizeRatio =info.clearthought.layout.TableLayout.ratio;       
//        contentPane.setLayout(new TableLayout(new double[][] { { 5 *autoResizeRatio, 240 *autoResizeRatio, 5 *autoResizeRatio },
//                { 25 *autoResizeRatio, 80 *autoResizeRatio, 5 *autoResizeRatio } }));
        
//        contentPane.setLayout(new TableLayout(new double[][] { { 5 * TableLayout.ratio, 240 * TableLayout.ratio, 5 * TableLayout.ratio },
//                { 25 * TableLayout.ratio, 80 * TableLayout.ratio, 5 * TableLayout.ratio } }));
        
        contentPane.removeAll();
        contentPane.add(createTitleBar(title), "0, 0, 2, 0");
        contentPane.add(content, "1, 1");
        contentPane.setBorder(BorderFactory.createLineBorder(borderColor));
        contentPane.setBackground(bgColor);
//        setText();
        setFont();
//        setColor();
        //and then set font, set color.          
        return contentPane;
    }

    private static Color bgColor = new Color(180, 205, 228);
    private static Color detailLabelColor = new Color(61, 102, 158);
    private static Color borderColor = Color.BLACK;
    private static Color contentBgColor = Color.WHITE;
    private static ImageIcon closeIcon = ResManager.getIcon(StaticConst.ICON_CLOSE_02);
    private static ImageIcon image = new ImageIcon();
    
    private static Font titleFont = new Font("PMingLiu", Font.PLAIN, 12);
    private static Font contentFont = new Font("PMingLiu", Font.PLAIN, 12);

    private static String detail_Tip = "Detail Report";
    private static String news_alert_title = "News Alert";
    private static String limit_alarm_title = "Limit Alarm";

    public static void setColor() {
    	
        bgColor = ResManager.getColor("AlarmReportPopup_BgColor");
        detailLabelColor = ResManager.getColor("AlarmReportPopup_DetailColor");
        borderColor = ResManager.getColor("AlarmReportPopup_BorderColor");
        contentBgColor = ResManager.getColor("AlarmReportPopup_ContentBgColor");
    }

    public static void setFont() {
        titleFont = ResManager.getFont("AlarmReportPopupTextFont",autoResizeRatio);
        contentFont = ResManager.getFont("AlarmReportPopupTextFont",autoResizeRatio);
        titleLabel.setFont(titleFont);
    }

    public static void setText() {
        detail_Tip = ResManager.getText("LimitAlarm.report_tipDetail");
        news_alert_title = ResManager.getText("LimitAlarm.report_newsPopupTitle");
        limit_alarm_title = ResManager.getText("LimitAlarm.report_limitPopupTitle");
    }

    private static JPanel createTitleBar(String title) {
        final JPanel panel = new JPanel();
        titleLabel = new JLabel(title);
        //titleLabel.setFont(titleFont);
        setFont();
        
        titleLabel.setHorizontalAlignment(JLabel.LEFT);
        
        if (IQController.monitorRatio > 1.0 && autoResizeRatio != previousAutoResizeRatio) {
            image.setImage(closeIcon.getImage()
                    .getScaledInstance(Math.max((int) (closeIcon.getIconWidth() * autoResizeRatio), 1),
                                       Math.max((int) (closeIcon.getIconHeight() * autoResizeRatio), 1),
                                       Image.SCALE_DEFAULT));
            previousAutoResizeRatio = autoResizeRatio;
        } else if (autoResizeRatio != previousAutoResizeRatio) {
            image.setImage(closeIcon.getImage());
            previousAutoResizeRatio = autoResizeRatio;
        }
        
        
        JLabel closeLabel = new JLabel(image);
//        closeLabel.revalidate();
//        closeLabel.repaint();
        
        // panel.setLayout(new TableLayout(new double[][] { { 10 / 250d, 205 / 250d, 30 / 250d, 5 / 250d }, { 20 / 25d,
        // 5 / 25d } }));
        panel.setLayout(new TableLayout(new double[][] { { 5 / 250d, TableLayout.FILL, 15 / 250d, 5 / 250d },
                { TableLayout.FILL } }));
        panel.add(titleLabel, "1, 0");
        // panel.add(closeLabel, "2, 0, 2, 0, CENTER, TOP");
        panel.add(closeLabel, "2, 0, C, C");
        closeLabel.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                JDialog dialog = getParentDialog(panel);
                if (dialog == null) {
                    panel.getParent().setVisible(false);
                } else {
                    dialog.setVisible(false);
                }
            }
        });
        panel.setBackground(bgColor);
        
        return panel;
    }

    private static RootPaneContainer getTopContainer(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
            parent = parent.getParent();
        }
        return (RootPaneContainer) parent;
    }

    private static JFrame getParentFrame(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof JFrame) && (parent != null)) {
            parent = parent.getParent();
        }
        return (JFrame) parent;
    }

    private static JDialog getParentDialog(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof JDialog) && (parent != null)) {
            parent = parent.getParent();
        }
        return (JDialog) parent;
    }

    private static void setBaseComp(Component owner) {
        baseComp = owner;
    }

    static Point getRBPoint(RootPaneContainer topContainer, Component comp) {
        if (comp == null) {
            return new Point(330, 120);
        }
        Container container = null;
        if (topContainer instanceof Window) {
            container = (Window) topContainer;
        } else if (topContainer instanceof Applet) {
            container = (Applet) topContainer;
        }
        if (!container.isShowing()) {
            return new Point(330, 120);
        }
        Point p = container.getLocationOnScreen();
        return new Point((int) (comp.getLocationOnScreen().getX() - p.getX() + comp.getWidth()), (int) (comp
                .getLocationOnScreen().getY() - p.getY()));
    }

    static class NewsWindow extends JPanel {
        JLabel timeLabel = new JLabel();
        JTextArea contentArea = new JTextArea();
        JLabel detailLabel = new JLabel();

        public NewsWindow() {
            contentArea.setEditable(false);
            contentArea.setOpaque(false);
            contentArea.setWrapStyleWord(true);
            JPanel infoPane = new JPanel(new TableLayout(new double[][] { { 40 / 310d, 255 / 310d, 15 / 310d },
                    { 10 / 55d, 12 / 55d, 33 / 55d } }));
            infoPane.add(timeLabel, "0, 1");
            infoPane.add(contentArea, "1, 1, 1, 2");
            infoPane.setBackground(contentBgColor);
            detailLabel.setText(detail_Tip);
            detailLabel.addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    // TODO active the news report
                    if (NewsWindow.this.getParent() != null) {
                        NewsWindow.this.getParent().setVisible(false);
                    }
                }
            });
            JPanel bottomPane = new JPanel(new TableLayout(new double[][] { { 250 / 310d, 50 / 310d, 10 / 310d },
                    { 5 / 25d, 15 / 25d, 5 / 25d } }));
            bottomPane.add(detailLabel, "1, 1");
            this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 45 / 80d, 35 / 80d } }));
            this.add(infoPane, "0, 0");
            this.add(bottomPane, "0, 1");
            this.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        }

        public void setNews(NewsInfo info) {
            if (info.getNewsDateTime() != null)
                timeLabel.setText(info.getNewsDateTime());
            contentArea.setText(info.getNewsHeadLine());
        }
    }

    static class LimitAlertWindow extends JPanel {
        private static final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
        static {
            timeFormat.setTimeZone(IQClient.timeZone_GMT8);
        }

        JLabel timeLabel = new JLabel();
        JLabel nameLabel = new JLabel();
        JLabel typeLabel = new JLabel();
        JLabel valueLabel = new JLabel();
        JLabel detailLabel = new JLabel();

        public LimitAlertWindow() {
            timeLabel.setHorizontalAlignment(JLabel.CENTER);
            nameLabel.setHorizontalAlignment(JLabel.CENTER);
            typeLabel.setHorizontalAlignment(JLabel.LEFT);
            valueLabel.setHorizontalAlignment(JLabel.LEFT);

//            timeLabel.setFont(contentFont);
//            nameLabel.setFont(contentFont);
//            typeLabel.setFont(contentFont);
//            valueLabel.setFont(contentFont);
//            detailLabel.setFont(contentFont);
            setFont();
            
            valueLabel.setHorizontalAlignment(0);
            detailLabel.setForeground(detailLabelColor);

            JPanel infoPane = new JPanel(new TableLayout(new double[][] {
                    { 40 / 240d, 65 / 240d, 5 / 240d, 40 / 240d, 90 / 240d },
                    { 10 / 55d, 15 / 55d, 5 / 55d, TableLayout.FILL } }));// 15 / 55d, 10 / 55d } }));
            JPanel valuePane = new JPanel(new TableLayout(new double[][] {
                    { TableLayout.FILL, 5, TableLayout.PREFERRED, 6 }, { TableLayout.FILL } }));

            infoPane.add(timeLabel, "0, 1");
            // infoPane.add(codeLabel, "1, 1");
            infoPane.add(nameLabel, "1, 1, 4, 1");

            // infoPane.add(typeLabel, "0, 3, 3, 3, RIGHT, CENTER");
            // infoPane.add(valueLabel, "4, 3, RIGHT, CENTER");
            valuePane.add(typeLabel, "0, 0, RIGHT, CENTER");
            valuePane.add(valueLabel, "2, 0, RIGHT, CENTER");
            valuePane.setBackground(contentBgColor);
            infoPane.setBackground(contentBgColor);
            infoPane.add(valuePane, "0, 3, 4, 3");

            detailLabel.setText(detail_Tip);
            detailLabel.setHorizontalAlignment(JLabel.LEFT);
            detailLabel.addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    // LimitAlarmReportScreen.getInstance().setActive(true);
                    synchronized (AlarmWindowManager.class) {
                        IQClient.getInstance().getIqController().userPressedMenuitem(IQClient.LIMIT_ALARM_REPORT_ID);
                        if (!isSep) {
                            if (LimitAlertWindow.this.getParent() != null) {
                                LimitAlertWindow.this.getParent().setVisible(false);
                            }
                        } else {
                            if (LimitAlertWindow.this != null && getParentDialog(LimitAlertWindow.this) != null) {
                                getParentDialog(LimitAlertWindow.this).setVisible(false);
                            }
                        }
                    }
                }
            });
            JPanel bottomPane = new JPanel(new TableLayout(new double[][] { { 220 / 240d, 20 / 240d },
                    { TableLayout.FILL } }));
            bottomPane.add(detailLabel, "0, 0, RIGHT, CENTER");
            this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 55 / 80d, 25 / 80d } }));
            this.add(infoPane, "0, 0");
            this.add(bottomPane, "0, 1");
            this.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        }

        LimitAlarmReport report;

        public void setInfo(LimitAlarmReport report) {
            if (report.getTime() != null)
                timeLabel.setText(timeFormat.format(report.getTime()));
            this.report = report;
            String code = "";
            if (StaticDataController.isAShareCode(report.getCode())) {
                code = Util.getDisplayTypeWhenAShare(report.getCode()) + report.getCode();
            } else {
                code = report.getCode();
            }
            if (StaticDataController.isAShareCode(report.getCode()) || Util.validateCode(report.getCode())) {
                if (ResManager.getLanguage() == ResManager.TC) {
                    nameLabel.setText(code + " "
                            + Util.getSecName(Util.formatAShareCode(report.getCode()), ResManager.TC));
                } else if (ResManager.getLanguage() == ResManager.SC) {
                    nameLabel.setText(code + " "
                            + Util.getSecName(Util.formatAShareCode(report.getCode()), ResManager.SC));
                } else if (ResManager.getLanguage() == ResManager.ENG) {
                    nameLabel.setText(code + " "
                            + Util.getSecName(Util.formatAShareCode(report.getCode()), ResManager.ENG));
                } else {
                    nameLabel.setText(code + " " + "");
                }
            } else if (IndexFutureUtil.containDisplayCodeOrRealCode(report.getCode())) {
                IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(code);
                String name = "";
                if (struct != null) {
                    name = struct.getName();
                }
                nameLabel.setText(code + " " + name);
            }
            int deci = LimitAlarmReportTabelModel.getValueDecimal(report.getCode());
            typeLabel.setText(report.getAlarmTypeStringValue());
            if (report.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Quantity_Last) {
                valueLabel.setText(Util.bigNumVolumeFormatEx(report.getQuantityLast()) + '('
                        + String.valueOf(doubleFormat.format(report.getPrice())) + ')');
            } else if (report.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Volume) {
                valueLabel.setText(Util.bigNumVolumeFormatEx((report.getVolume())));
            } else if (report.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Change_Call_Price) {
                valueLabel.setText(CPFormat.format(report.getChange2CallPrice()));
            } else if (report.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Change) {
                valueLabel.setText(Util.highAccuracyFormat(report.getChange(), deci));
            } else if (report.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Change_Percent) {
                valueLabel.setText(Util.highAccuracyFormat(report.getPercentChange(), 3) + "%");
            } else if (report.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_Turnover) {
                valueLabel.setText(Util.bigNumVolumeFormatEx((report.getTurnover())));
            } else if (report.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_MaxLast) {
                valueLabel.setText(Util.highAccuracyFormat(report.getMaxLast(), deci));
            } else if (report.getAlarmTypeID() == LimitAlarmReport.Alarm_Type_MinLast) {
                valueLabel.setText(Util.highAccuracyFormat(report.getMinLast(), deci));
            } else {
                valueLabel.setText(Util.highAccuracyFormat(report.getPrice(), deci));
            }
        }
        
        public void setFont() {
            titleFont = ResManager.getFont("AlarmReportPopupTextFont",AlarmWindowManager.autoResizeRatio);
            contentFont = ResManager.getFont("AlarmReportPopupTextFont",AlarmWindowManager.autoResizeRatio);
            timeLabel.setFont(contentFont);
            nameLabel.setFont(contentFont);
            typeLabel.setFont(contentFont);
            valueLabel.setFont(contentFont);
            detailLabel.setFont(contentFont);
        }

    }
}
