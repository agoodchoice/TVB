package com.etnet.ui.ashare.companyInfo;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Insets;
import java.awt.event.AdjustmentListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.lang.Thread.UncaughtExceptionHandler;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;

import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.etnet.client.Parameters;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.componets.IQScrollPane;

public class ShHkDisplayPanel extends InnerPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    ShHkCompanyInfoScreen screen;
    JPanel displayPanel = new JPanel();
    JEditorPane webTablePanel = new JEditorPane();
    String reminder_loading_message = "";
    String reminder_fail_message = "";

    IQScrollPane scrollPanel = new IQScrollPane(webTablePanel);
    private static String currentURL = "";

    private URL locBlankUrl;
    private static String urlStr;
    private volatile Thread t;
    private boolean hasSetPgDone = false;
    private boolean isFirstCreate = false;
    public int currTotalPage = 0;

    public ShHkDisplayPanel(ShHkCompanyInfoScreen screen) {
        super();
        this.screen = screen;
        this.createGUI();
    }

    @Override
    public void createGUI() {
        double[][] size = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        webTablePanel.setEditable(false);
        webTablePanel.setContentType("text/html");
        Insets zeroMargin = new Insets(0, 0, 0, 0);
        webTablePanel.setMargin(zeroMargin);
        scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        this.add(scrollPanel, "0,0");
        locBlankUrl = this.getClass().getClassLoader().getResource("resource/advertisement/Adv_Blank.html");

        webTablePanel.addPropertyChangeListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                String property = evt.getPropertyName();

                AdjustmentListener[] adjustListener = scrollPanel.getVerticalScrollBar().getAdjustmentListeners();
                if (adjustListener.length == 0) {
                    scrollPanel.getVerticalScrollBar().addAdjustmentListener(screen.getAdjustmentListener());
                }
                if (property.equals("page")) {
                    String getPage = null;
                    try {
                        getPage = webTablePanel.getText();
                        if (getPage != null) {
                            int num1 = getPage.indexOf("<meta total-page=\"");
                            if (num1 != -1) {
                                String tempString = getPage.substring(num1);
                                int num2 = tempString.indexOf("\">");
                                if (num2 != -1) {
                                    num1 = 0;
                                    num1 += "<meta total-page=\"".length();
                                    String resultString = tempString.substring(num1, num2);
                                    if (resultString.equals(""))
                                        return;
                                    screen.setTotalPage(Integer.parseInt(resultString));
                                    currTotalPage = Integer.parseInt(resultString);
                                }
                            }
                        }
                    } catch (Exception e) {
                        // e.printStackTrace();
                        System.err.println("WebTable Panel PropertyChangeListener Exception Err:" + e.getMessage());
                    }
                }
            }

        });

        // Add new
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionHandler() {

            public void uncaughtException(Thread thread, Throwable ex) {
                hasSetPgDone = true;
                if (thread.getName() != null && ex.toString() != null && (thread.getName().contains("AWT-EventQueue"))
                        && (ex.toString().contains("NullPointerException"))) {
                } else if (ex.toString().contains("DisplayPanel")) {
                    if ((t != null) && (t.isAlive()))
                        t.interrupt();
                    screen.reloadExceptionPage();
                } else {
                    ex.printStackTrace();
                }

            }
        });
    }

    @Override
    public boolean isActive() {
        return false;
    }

    @Override
    public void setActive(boolean isActive) {
        if (!isActive) {
            currentURL = "";
            try {
                webTablePanel.setPage(locBlankUrl);
                hasSetPgDone = true;
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            setWebPage();
        }

    }

    @Override
    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {

    }

    public void setFont() {

    }

    public void setText() {
        reminder_loading_message = ResManager.getText("CompanyInfo.data_wait_msg");
        reminder_fail_message = ResManager.getText("CompanyInfo.data_fail_msg");
        if (!isFirstCreate) {
            setWebPage();
        }
        isFirstCreate = false;
    }

    public void setFocus() {
        screen.getTextField().requestFocusInWindow();

    }

    public void setColor() {
        webTablePanel.setBackground(ResManager.getColor("BackgroundColour", ResManager.STANDARD_COLOR_STYLE));
    }

    public synchronized void setWebPage() {

        if (screen.getTpanel().getSelectedIndex() == 0) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                urlStr = Parameters.shHkCompInfoOverviewUrlEng;
            }
            if (ResManager.getLanguage() == ResManager.TC) {
                urlStr = Parameters.shHkCompInfoOverviewUrlTc;
            }
            if (ResManager.getLanguage() == ResManager.SC) {
                urlStr = Parameters.shHkCompInfoOverviewUrlSc;
            }

        } else if (screen.getTpanel().getSelectedIndex() == 1) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                urlStr = Parameters.shHkCompInfoDividendUrlEng;
            }
            if (ResManager.getLanguage() == ResManager.TC) {
                urlStr = Parameters.shHkCompInfoDividendUrlTc;
            }
            if (ResManager.getLanguage() == ResManager.SC) {
                urlStr = Parameters.shHkCompInfoDividendUrlSc;
            }
        } else if (screen.getTpanel().getSelectedIndex() == 2) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                urlStr = Parameters.shHkCompInfoIncomeStatementUrlEng;
            }
            if (ResManager.getLanguage() == ResManager.TC) {
                urlStr = Parameters.shHkCompInfoIncomeStatementUrlTc;
            }
            if (ResManager.getLanguage() == ResManager.SC) {
                urlStr = Parameters.shHkCompInfoIncomeStatementUrlSc;
            }
        } else if (screen.getTpanel().getSelectedIndex() == 3) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                urlStr = Parameters.shHkCompInfoFinancialPositionUrlEng;
            }
            if (ResManager.getLanguage() == ResManager.TC) {
                urlStr = Parameters.shHkCompInfoFinancialPositionUrlTc;
            }
            if (ResManager.getLanguage() == ResManager.SC) {
                urlStr = Parameters.shHkCompInfoFinancialPositionUrlSc;
            }
        } else if (screen.getTpanel().getSelectedIndex() == 4) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                urlStr = Parameters.shHkCompInfoCashFlowUrlEng;
            }
            if (ResManager.getLanguage() == ResManager.TC) {
                urlStr = Parameters.shHkCompInfoCashFlowUrlTc;
            }
            if (ResManager.getLanguage() == ResManager.SC) {
                urlStr = Parameters.shHkCompInfoCashFlowUrlSc;
            }
        } else if (screen.getTpanel().getSelectedIndex() == 5) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                urlStr = Parameters.shHkCompInfoFinancialRatioUrlEng;
            }
            if (ResManager.getLanguage() == ResManager.TC) {
                urlStr = Parameters.shHkCompInfoFinancialRatioUrlTc;
            }
            if (ResManager.getLanguage() == ResManager.SC) {
                urlStr = Parameters.shHkCompInfoFinancialRatioUrlSc;
            }
        }

        urlStr += "?code=" + screen.getSecurityCode();
        urlStr += "&page=" + screen.getPageIndex();

        String stockCode = screen.getSecurityCode();
        if ((stockCode == null) || (stockCode.equals(""))) {
            return;
        }

        if (!currentURL.equals(urlStr)) {
            currTotalPage = 0;
            try {
                webTablePanel.setText(reminder_loading_message);
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        } else {
            if ((currTotalPage != 0) && (currTotalPage != 1)) {
                screen.setTotalPage(currTotalPage);

            } else {
                screen.setScrollPage(null);
            }
            return;
        }

        currentURL = urlStr;

        t = new Thread(new Runnable() {
            public void run() {
                try {
                    hasSetPgDone = false;
                    webTablePanel.setPage(currentURL);
                } catch (Exception e) {
                    webTablePanel.setText(reminder_fail_message);
                    e.printStackTrace();
                } finally {
                    hasSetPgDone = true;
                }
            }
        });

        t.setUncaughtExceptionHandler(new UncaughtExceptionHandler() {

            public void uncaughtException(Thread thread, Throwable ex) {
                System.err.println("thread t throw Exception");
                ex.printStackTrace();
                screen.reloadExceptionPage();
                hasSetPgDone = true;
            }
        });

        t.start();
        hasSetPgDone = false;
        screen.setThreadAliveTimeStamp(System.currentTimeMillis());

    }

    public IQScrollPane getScrollPanel() {
        return this.scrollPanel;
    }

    public Thread getT() {
        return t;
    }

    public boolean isSetPgDone() {
        return hasSetPgDone;
    }

    /**
     * @return the isFirstCreate
     */
    public boolean isFirstCreate() {
        return isFirstCreate;
    }

    /**
     * @param isFirstCreate
     *            the isFirstCreate to set
     */
    public void setFirstCreate(boolean isFirstCreate) {
        this.isFirstCreate = isFirstCreate;
    }

}
