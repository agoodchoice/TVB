package com.etnet.ui.compinfo;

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

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.IEInfoStruct;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.componets.IQScrollPane;

public class DisplayPanel extends InnerPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    CompinfoScreen screen;
    JPanel displayPanel = new JPanel();
    JEditorPane webTablePanel = new JEditorPane();
    String reminder_loading_message = "";
    String reminder_fail_message = "";

    IQScrollPane scrollPanel = new IQScrollPane(webTablePanel);
    private IEInfoStruct struct;
    private static String currentURL = "";

    private URL locBlankUrl;
    private static String urlStr;
    private volatile Thread t;
    private boolean hasSetPgDone = false;
    private boolean isFirstCreate = false;
    public int currTotalPage = 0;

    public DisplayPanel(CompinfoScreen screen) {
        super();
        this.screen = screen;
        this.createGUI();
    }

    @Override
    public void createGUI() {
        // XXX Auto-generated method stub
        double height = 590d;
        double topHeight = 33d;
        double[][] size = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        webTablePanel.setEditable(false);
        // webTablePanel.setEditorKit(new HTMLEditorKit());
        webTablePanel.setContentType("text/html");
        Insets zeroMargin = new Insets(0, 0, 0, 0);
        webTablePanel.setMargin(zeroMargin);
        scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        this.add(scrollPanel, "0,0");
        locBlankUrl = this.getClass().getClassLoader().getResource("resource/advertisement/Adv_Blank.html");

        webTablePanel.addPropertyChangeListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                // XXX Auto-generated method stub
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
                                    DisplayPanel.this.screen.setTotalPage(Integer.parseInt(resultString));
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
                // System.out.println("Thread error: thread == t?" + (thread == t) + ", thread Name:" +
                // thread.getName());
                hasSetPgDone = true;
                if (thread.getName() != null && ex.toString() != null && (thread.getName().contains("AWT-EventQueue"))
                        && (ex.toString().contains("NullPointerException"))) {
                    // System.err.println("*** NullPointerException in AWT-EventQueue has filltered out!");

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
        // XXX Auto-generated method stub
        return false;
    }

    @Override
    public void setActive(boolean isActive) {
        // XXX Auto-generated method stub
        if (!isActive) {
            currentURL = "";
            try {
                webTablePanel.setPage(locBlankUrl);
                hasSetPgDone = true;
            } catch (IOException e) {
                // XXX Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            setWebPage();
        }

    }

    @Override
    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        // XXX Auto-generated method stub

    }

    public void setFont() {
        // must not call setWebPage() here, as deadlock main thread
        // setWebPage();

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
        // Set<Thread> threadSet = Thread.getAllStackTraces().keySet();
        // System.err.println("threadSet:"+threadSet.size());

        if (screen.getTpanel().getSelectedIndex() == 0) {
            struct = StaticDataController.getIEInfoStruct(StaticConst.URL_CompanyInfo_Overview);
        } else if (screen.getTpanel().getSelectedIndex() == 1) {
            if (screen.getSubSelectedIndex() == 0) {
                struct = StaticDataController.getIEInfoStruct(StaticConst.URL_CompanyInfo_Dividend0);
            }
            if (screen.getSubSelectedIndex() == 1) {
                struct = StaticDataController.getIEInfoStruct(StaticConst.URL_CompanyInfo_Dividend1);
            }
        } else if (screen.getTpanel().getSelectedIndex() == 2) {
            if (screen.getSubSelectedIndex() == 0) {
                struct = StaticDataController.getIEInfoStruct(StaticConst.URL_CompanyInfo_Result0);
            } else if (screen.getSubSelectedIndex() == 1) {
                struct = StaticDataController.getIEInfoStruct(StaticConst.URL_CompanyInfo_Result1);
            }
        } else if (screen.getTpanel().getSelectedIndex() == 3) {
            if (screen.getSubSelectedIndex() == 0) {
                struct = StaticDataController.getIEInfoStruct(StaticConst.URL_CompanyInfo_Shortsell0);
            } else if (screen.getSubSelectedIndex() == 1) {
                struct = StaticDataController.getIEInfoStruct(StaticConst.URL_CompanyInfo_Shortsell1);
            }
        } else if (screen.getTpanel().getSelectedIndex() == 4) {
            struct = StaticDataController.getIEInfoStruct(StaticConst.URL_CompanyInfo_IPO);
        } else if (screen.getTpanel().getSelectedIndex() == 5) {
            if (screen.getSubSelectedIndex() == 0) {
                struct = StaticDataController.getIEInfoStruct(StaticConst.URL_CompanyInfo_Econdata0);
            } else if (screen.getSubSelectedIndex() == 1) {
                struct = StaticDataController.getIEInfoStruct(StaticConst.URL_CompanyInfo_Econdata1);
            }
        }

        if (struct != null) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                urlStr = struct.getEn_Url();
            } else if (ResManager.getLanguage() == ResManager.TC) {
                urlStr = struct.getTc_Url();
            } else if (ResManager.getLanguage() == ResManager.SC) {
                urlStr = struct.getSc_Url();
            }

        } else {

            if (screen.getTpanel().getSelectedIndex() == 0) {
                if (ResManager.getLanguage() == ResManager.ENG) {
                    urlStr = Parameters.compInfoOverviewUrlEng;
                }
                if (ResManager.getLanguage() == ResManager.TC) {
                    urlStr = Parameters.compInfoOverviewUrlTc;
                }
                if (ResManager.getLanguage() == ResManager.SC) {
                    urlStr = Parameters.compInfoOverviewUrlSc;
                }

            } else if (screen.getTpanel().getSelectedIndex() == 1) {
                if (screen.getSubSelectedIndex() == 0) {
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        urlStr = Parameters.compInfodividendUrl0Eng;
                    }
                    if (ResManager.getLanguage() == ResManager.TC) {
                        urlStr = Parameters.compInfodividendUrl0Tc;
                    }
                    if (ResManager.getLanguage() == ResManager.SC) {
                        urlStr = Parameters.compInfodividendUrl0Sc;
                    }
                } else if (screen.getSubSelectedIndex() == 1) {
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        urlStr = Parameters.compInfodividendUrl1Eng;
                    }
                    if (ResManager.getLanguage() == ResManager.TC) {
                        urlStr = Parameters.compInfodividendUrl1Tc;
                    }
                    if (ResManager.getLanguage() == ResManager.SC) {
                        urlStr = Parameters.compInfodividendUrl1Sc;
                    }
                }
            } else if (screen.getTpanel().getSelectedIndex() == 2) {
                if (screen.getSubSelectedIndex() == 0) {
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        urlStr = Parameters.compInfoReviewUrl0Eng;
                    }
                    if (ResManager.getLanguage() == ResManager.TC) {
                        urlStr = Parameters.compInfoReviewUrl0Tc;
                    }
                    if (ResManager.getLanguage() == ResManager.SC) {
                        urlStr = Parameters.compInfoReviewUrl0Sc;
                    }
                } else if (screen.getSubSelectedIndex() == 1) {
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        urlStr = Parameters.compInfoReviewUrl1Eng;
                    }
                    if (ResManager.getLanguage() == ResManager.TC) {
                        urlStr = Parameters.compInfoReviewUrl1Tc;
                    }
                    if (ResManager.getLanguage() == ResManager.SC) {
                        urlStr = Parameters.compInfoReviewUrl1Sc;
                    }
                }
            } else if (screen.getTpanel().getSelectedIndex() == 3) {
                if (screen.getSubSelectedIndex() == 0) {
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        urlStr = Parameters.compInfoShortSellUrl0Eng;
                    }
                    if (ResManager.getLanguage() == ResManager.TC) {
                        urlStr = Parameters.compInfoShortSellUrl0Tc;
                    }
                    if (ResManager.getLanguage() == ResManager.SC) {
                        urlStr = Parameters.compInfoShortSellUrl0Sc;
                    }
                } else if (screen.getSubSelectedIndex() == 1) {
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        urlStr = Parameters.compInfoShortSellUrl1Eng;
                    }
                    if (ResManager.getLanguage() == ResManager.TC) {
                        urlStr = Parameters.compInfoShortSellUrl1Tc;
                    }
                    if (ResManager.getLanguage() == ResManager.SC) {
                        urlStr = Parameters.compInfoShortSellUrl1Sc;
                    }
                }
            } else if (screen.getTpanel().getSelectedIndex() == 4) {
                if (ResManager.getLanguage() == ResManager.ENG) {
                    urlStr = Parameters.compInfoIPOUrlEng;
                }
                if (ResManager.getLanguage() == ResManager.TC) {
                    urlStr = Parameters.compInfoIPOUrlTc;
                }
                if (ResManager.getLanguage() == ResManager.SC) {
                    urlStr = Parameters.compInfoIPOUrlSc;
                }
            } else if (screen.getTpanel().getSelectedIndex() == 5) {
                if (screen.getSubSelectedIndex() == 0) {
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        urlStr = Parameters.compInfoEconDataUrl0Eng;
                    }
                    if (ResManager.getLanguage() == ResManager.TC) {
                        urlStr = Parameters.compInfoEconDataUrl0Tc;
                    }
                    if (ResManager.getLanguage() == ResManager.SC) {
                        urlStr = Parameters.compInfoEconDataUrl0Sc;
                    }
                } else if (screen.getSubSelectedIndex() == 1) {
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        urlStr = Parameters.compInfoEconDataUrl1Eng;
                    }
                    if (ResManager.getLanguage() == ResManager.TC) {
                        urlStr = Parameters.compInfoEconDataUrl1Tc;
                    }
                    if (ResManager.getLanguage() == ResManager.SC) {
                        urlStr = Parameters.compInfoEconDataUrl1Sc;
                    }
                }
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
                DisplayPanel.this.screen.setTotalPage(currTotalPage);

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
                    IQClient.printHttpReq("Compnay info HTTP Request Url=" + currentURL);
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

        // SwingUtilities.invokeLater(t);

        // Initialize timer starting timestamp for isWebPanBusy() method to stop thread when access max waiting time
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
