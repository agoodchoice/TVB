package com.etnet.client;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Dimension;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.JPanel;
import javax.swing.Timer;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextArea;

public class ConnectionTestPanel extends JPanel {

    private static ConnectionTestPanel connTest;
    /**
     * 
     */

    public static boolean IS_CONN_TEST = false;
    IQClient parent;
    private IQLabel infLable;
    private static IQTextArea infoJTA;
    private JPanel buttonPanel;
    private IQButton testButton;
    private static StringBuffer sb = new StringBuffer();
    private ConTestInfo info;
    private static int timeCount = 0;
    private String startTest = "Start Connection Test";
    private String testTitle;

    private Timer timer = new Timer(1000, new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            timeCount++;
            testButton.setText(timeCount + "s");
        }
    });

    private ConnectionTestPanel() {

    }

    public static ConnectionTestPanel getInstance() {
        if (connTest == null) {
            connTest = new ConnectionTestPanel();
        }
        return connTest;
    }

    public void initConnTest(IQClient parent) {
        this.parent = parent;
        info = new ConTestInfo();
        setText();
        initGUI();
        initData();
    }

    public void setText() {
        testTitle = ResManager.getText("ConnTest.TestResultTitle");
        info.setText();
    }

    private void initGUI() {
        if (parent.startFromApplet) {
            this.setPreferredSize(new Dimension(400, 300));
            double[][] layoutSize = { { 40D / 400, 80D / 400, TableLayoutConstants.FILL, 40D / 400 },
                    { 20D / 300, 30D / 300, 10D / 300, TableLayoutConstants.FILL, 20D / 300 } };
            this.setLayout(new TableLayout(layoutSize));
            infLable = new IQLabel(testTitle);
            infoJTA = new IQTextArea();
            this.add(infLable, "1, 1");
            this.add(infoJTA, "1, 3, 2, 3");
        } else {
            this.setPreferredSize(new Dimension(400, 300));
            double[][] layoutSize = { { 40D / 400, 80D / 400, TableLayoutConstants.FILL, 40D / 400 },
                    { 20D / 300, 30D / 300, 10D / 300, TableLayoutConstants.FILL, 10D / 300, 30D / 300, 10D / 300 } };
            this.setLayout(new TableLayout(layoutSize));
            infLable = new IQLabel(testTitle);
            testButton = new IQButton(startTest);
            testButton.setMargin(new Insets(5, 5, 5, 5));
            buttonPanel = new JPanel();
            double[][] buttonLayout = { { TableLayoutConstants.FILL, 100d / 320, TableLayoutConstants.FILL },
                    { TableLayoutConstants.FILL } };
            buttonPanel.setLayout(new TableLayout(buttonLayout));
            buttonPanel.add(testButton, "1,0");
            testButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    // TODO Auto-generated method stub
                    parent.testConnect();
                }
            });
            infoJTA = new IQTextArea();
            this.add(infLable, "1, 1");
            this.add(buttonPanel, "1, 5, 2, 5");
            this.add(infoJTA, "1, 3, 2, 3");
        }
    }

    public void initData() {

    }

    public void startTest() {
        infoJTA.setText(ResManager.getText("ConnTest.Testing"));
        if (!parent.startFromApplet) {
            enableTestButton(false);
            timer.start();
        }
        validate();

    }

    public void enableTestButton(boolean enable) {
        if (!parent.startFromApplet) {
            if (enable) {
                timer.stop();
                timeCount = 0;
                testButton.setText(startTest);
            }
            testButton.setEnabled(enable);
        }
    }

    public void setDate() {
        Date nowTime = new Date(System.currentTimeMillis());
        SimpleDateFormat sdFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String retStrFormatNowDate = sdFormatter.format(nowTime);
        info.setDate(retStrFormatNowDate);
    }

    public void setConnectSuc(boolean connectSuc) {
        info.setConnectSuc(connectSuc);
    }

    public void setProxyServer(boolean proxyServer) {
        info.setProxyServer(proxyServer);
    }

    public void setJreVersion() {
        info.setJreVersion(System.getProperty("java.version"));
    }

    public void setInfoValue() {
        infoJTA.setText(info.toString());
    }

    class ConTestInfo {
        private String dataLabel;
        private String connectLabel;
        private String proxyLabel;
        private String jreLabel;

        private String date; // yyyy-mm-dd hh:mm
        private boolean connectSuc;// Success / No Response
        private boolean proxyServer;// Not specified / Specified
        private String jreVersion;

        private String connectString;
        private String proxyString;

        public void setDate(String date) {
            this.date = date;
        }

        public void setConnectSuc(boolean connectSuc) {
            this.connectSuc = connectSuc;
        }

        public void setProxyServer(boolean proxyServer) {
            this.proxyServer = proxyServer;
        }

        public void setJreVersion(String jreVersion) {
            this.jreVersion = jreVersion;
        }

        public String toString() {
            connectString = connectSuc ? ResManager.getText("ConnTest.Success") : ResManager.getText("ConnTest.Fail");
            proxyString = proxyServer ? ResManager.getText("ConnTest.ProxyYes") : ResManager
                    .getText("ConnTest.ProxyNo");
            StringBuilder sb = new StringBuilder();
            sb.append(dataLabel + date + "\n");
            sb.append(proxyLabel + proxyString + "\n");
            sb.append(jreLabel + jreVersion + "\n");
            sb.append(connectLabel + connectString + "\n");
            return sb.toString();
        }

        public void setText() {
            dataLabel = ResManager.getText("ConnTest.TestDate");
            connectLabel = ResManager.getText("ConnTest.TestResult");
            proxyLabel = ResManager.getText("ConnTest.ProxyServer");
            jreLabel = ResManager.getText("ConnTest.JREEVersion");
            connectString = ResManager.getText("ConnTest.Fail");
            proxyString = ResManager.getText("ConnTest.ProxyNo");
        }
    }

}
