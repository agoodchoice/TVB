package com.etnet.ui.broker.brokermonitor;

/*
 * 2010-11-30 fix the bug that FID is not removed when screen has been changed to Setup
 */
import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.brokermonitorstruct.BrokerMonitorQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.brokermonitor.bean.BrokerMonitorDataAccess;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQList;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.translog.Util;

public class BrokerMonitorDataPanel extends JPanel {
    BrokerMonitorScreen screen;
    BrokerMonitorDataAccess dataAccess = new BrokerMonitorDataAccess();

    public BrokerMonitorDataPanel(BrokerMonitorScreen screen) {
        this.screen = screen;
        createGUI();
        dataInit();
    }

    IQLabel bidLabel = new IQLabel();
    IQLabel askLabel = new IQLabel();
    IQButton allButton = new IQButton();
    JPanel bidPanel = new JPanel();
    JPanel askPanel = new JPanel();
    IQList codeListList = new IQList();
    IQScrollPane scrollPane = new IQScrollPane();
    String sessionListItem;
    private final DefaultListModel listModel = new DefaultListModel();

    BidAskQueuePanel bidQueuePanel = new BidAskQueuePanel();
    BidAskQueuePanel askQueuePanel = new BidAskQueuePanel();

    public void createGUI() {
        double width = 890;
        double height = 555;
        int hSplitLineWidth = 1;
        double[][] size = { { 50 / width, 420 / width, 420 / width }, { 21 / height, 534 / height } };
        this.setLayout(new TableLayout(size));

        setColor();
        setFont();
        setText();

        this.add(allButton, "0,0");
        this.add(bidLabel, "1,0");
        this.add(askLabel, "2,0");
        this.add(scrollPane, "0,1");
        // this.add(codeList, "0,1");
        this.add(bidPanel, "1,1");
        this.add(askPanel, "2,1");

        bidPanel.setLayout(new TableLayout(Util.FILLSIZE));
        askPanel.setLayout(new TableLayout(Util.FILLSIZE));

        bidPanel.add(bidQueuePanel, "0,0");
        askPanel.add(askQueuePanel, "0,0");

        scrollPane.getViewport().add(codeListList);
        codeListList.setModel(listModel);

        allButton.setHorizontalAlignment(SwingConstants.CENTER);
        bidLabel.setHorizontalAlignment(SwingConstants.CENTER);
        askLabel.setHorizontalAlignment(SwingConstants.CENTER);

        codeListList.setBorder(new EmptyBorder(0, 1, 0, 0));

        allButton.setMargin(new Insets(0, 0, 0, 0));

        allButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sessionListItem = "";
                requestBrokerFirmMonitor(screen.getTopPanel().getBrokerCode(), screen.getTopPanel().getIndustryCode());
                codeListList.setSelectedIndices(new int[] {});
            }
        });

        codeListList.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    Object[] objArray = codeListList.getSelectedValues();
                    String listItem = (String) codeListList.getSelectedValue();
                    if (listItem != null && !listItem.equals("")) {
                        sessionListItem = listItem;
                    }
                    if (objArray.length > 0) {
                        ArrayList<String> list = new ArrayList<String>();
                        for (Object obj : objArray) {
                            String str = obj.toString();
                            list.add(str);
                        }
                        requestBrokerMonitor(list, screen.getTopPanel().getIndustryCode());
                    }
                }
            }
        });
    }

    public void dataInit() {
        bidQueuePanel.setDataAccess(dataAccess);
        askQueuePanel.setDataAccess(dataAccess);
        bidQueuePanel.setBidAskMode(BrokerMonitorDataAccess.BIDCHAR);
        askQueuePanel.setBidAskMode(BrokerMonitorDataAccess.ASKCHAR);
        bidQueuePanel.setShowMode(BidAskQueuePanel.SHOWSTOCKNAME);
        askQueuePanel.setShowMode(BidAskQueuePanel.SHOWSTOCKNAME);
        // listModel.addElement("8314");
        // listModel.addElement("8317");
    }

    public static void main(String[] args) {
        Util.testPanel(new BrokerMonitorDataPanel(null), 890, 555);
    }

    public void changeBrokerFirm(String brokerFirmCode) {
        listModel.removeAllElements();
        requestBrokerFirmMonitor(brokerFirmCode, screen.getTopPanel().getIndustryCode());
        if (brokerFirmCode != null) {
            List<String> codeList = Util.getBrokerUnderFirm(brokerFirmCode);
            if (codeList != null) {
                for (int i = 0; i < codeList.size(); i++) {
                    String code = codeList.get(i);
                    listModel.addElement(code);
                }
            }
            if (codeListList.getSelectedIndex() == -1) {
                sessionListItem = "";
            }
        }
    }

    public void changeBroker(final String brokerCode, final String brokerFirmCode) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                listModel.removeAllElements();
                if (brokerFirmCode != null) {
                    List<String> codeList = Util.getBrokerUnderFirm(brokerFirmCode);
                    for (int i = 0; i < codeList.size(); i++) {
                        String code = codeList.get(i);
                        listModel.addElement(code);
                    }
                }
                codeListList.setSelectedValue(brokerCode, true);
                if (codeListList.getSelectedIndex() == -1) {
                    sessionListItem = "";
                }
            }

        });
    }

    public String getSesionSelectedListItem() {
        return sessionListItem;
    }

    public void changeShowMode(int mode) {
        bidQueuePanel.setShowMode(mode);
        askQueuePanel.setShowMode(mode);
    }

    public static final int BROKERCODETYPE = 0;
    public static final int BROKERSPECCODETYPE = 1;
    int seqNo = -1;

    public void setSeqNo(int seqNo) {
        this.seqNo = seqNo;
        if (dataAccess != null)
            dataAccess.setSeqNo(seqNo);
    }

    public void requestBrokerMonitor() {
        if (oldType.equals("0")) {
            requestBrokerMonitor(oldCodeList, screen.getTopPanel().getIndustryCode());
        } else if (oldType.equals("1")) {
            requestBrokerFirmMonitor(screen.getTopPanel().getBrokerCode(), screen.getTopPanel().getIndustryCode());
        }
    }

    boolean showBrokerFirmMonitor = false;

    public void requestBrokerMonitor(List<String> codeList, String industryCode) {
        closeCurrentRequest();
        if (codeList != null && codeList.size() != 0) {
            // System.out.println("subscribe seqNo=" + seqNo + " type=0 codeList:" + codeList + " industryCode:"
            // + industryCode);
            seqNo = screen.getCommandController().subscribeBrokerMonitor("0", codeList, industryCode,
                                                                         BrokerMonitorDataAccess.totalNum.toString(),
                                                                         screen);
            oldType = "0";
            dataAccess.setSeqNo(seqNo);
            oldCodeList = new ArrayList(codeList);
        }
    }

    public void requestBrokerFirmMonitor(String brokerCode, String industryCode) {
        if (brokerCode != null && !brokerCode.equals("")) {
            closeCurrentRequest();
            oldCodeList = new ArrayList(1);
            oldCodeList.add(brokerCode);
            // System.out.println("subscribe seqNo=" + seqNo + " type=1 codeList:" + oldCodeList + " industryCode:"
            // + industryCode);
            seqNo = screen.getCommandController().subscribeBrokerMonitor("1", oldCodeList, industryCode,
                                                                         BrokerMonitorDataAccess.totalNum.toString(),
                                                                         screen);
            oldType = "1";
            dataAccess.setSeqNo(seqNo);
            setShowBrokerFirmMonitor(true);
        } else {
            closeCurrentRequest();
        }
    }

    List<String> oldCodeList;
    String oldType = "";

    public void closeCurrentRequest() {
        // dataAccess.clearData(); //production code
        if (seqNo != -1 && oldCodeList != null && oldCodeList.size() != 0) {
            // System.out.println("unsubscribe seqNo=" + seqNo + " type=" + oldType + " codeList:" + oldCodeList);
            screen.getCommandController().unSubscribeBrokerMonitor(seqNo, oldType, oldCodeList, screen);
            setShowBrokerFirmMonitor(false);
            seqNo = -1;
        }
        dataAccess.clearData(); // relocated by stephen

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                bidQueuePanel.fireDataChanged();
                askQueuePanel.fireDataChanged();
            }
        });
    }

    boolean isActive = false;

    public boolean isActive() {
        return false;
    }

    public void setActive(boolean isActive) {
        // System.err.println("isActive=" + isActive + "\t:this.isActive=" + this.isActive);
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                requestBrokerMonitor();
            } else {

                closeCurrentRequest();
                oldCodeList = null;
            }
        }
    }

    public synchronized void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        // System.out.println("data update!");
        if (obj instanceof BrokerMonitorQueue) {
            dataAccess.updateData((BrokerMonitorQueue) obj);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    bidQueuePanel.fireDataChanged();
                    askQueuePanel.fireDataChanged();
                }
            });
        }
    }

    Color allButtonSelectedColor;
    Color buttonColor;

    public void setColor() {
        Color bidBGColor = ResManager.getColor("BidSideBGColor");
        Color askBGColor = ResManager.getColor("AskSideBGColor");
        Color divColor = ResManager.getColor("TranTableBorderColor");
        Color bidColor = ResManager.getColor("BidSideTextColor");
        Color askColor = ResManager.getColor("AskSideTextColor");
        Color bidLabelForeground = ResManager.getColor("BrokerMonitorDataPanel.bidLabelForeground");
        buttonColor = ResManager.getColor("ButtonColor");
        allButtonSelectedColor = ResManager.getColor("BrokerMonitorScreen.allButtonSelectedColor");

        this.setBackground(buttonColor);
        allButton.setBackground(buttonColor);
        bidPanel.setBackground(bidBGColor);
        askPanel.setBackground(askBGColor);

        bidLabel.setOpaque(true);

        bidLabel.setBackground(bidBGColor);
        bidLabel.setForeground(bidLabelForeground);

        askLabel.setOpaque(true);
        askLabel.setBackground(askBGColor);

        askLabel.setForeground(bidLabelForeground);

        bidLabel.setBorder(new RectBorder(divColor, 1, false, true, false, true));
        askLabel.setBorder(new RectBorder(divColor, 1, false, true, false, true));
        bidPanel.setBorder(new RectBorder(divColor, 1, false, true, false, false));
        bidQueuePanel.setForeColor(bidColor);
        askQueuePanel.setForeColor(askColor);
    }

    public void setFont() {
        Font wordFont = ResManager.getFont("BrokerMonitorScreen.titleBar");
        Font smallWordFont = ResManager.getFont("BrokerMonitorScreen.commonText");
        Font listFont = ResManager.getFont("BrokerMonitorScreen.listFont");

        allButton.setBaseFont(smallWordFont);
        // allButton.setFont(smallWordFont);
        bidLabel.setBaseFont(wordFont);
        // bidLabel.setFont(wordFont);
        askLabel.setBaseFont(wordFont);
        // askLabel.setFont(wordFont);
        codeListList.setBaseFont(listFont);
        // codeListList.setFont(listFont);
        // brokerCodeTextField.setFont(wordFont);
        bidQueuePanel.setFont();
        askQueuePanel.setFont();
    }

    public void setText() {
        allButton.setText(ResManager.getText("BrokerMonitorScreen.all")); // "所�?
        bidLabel.setText(ResManager.getText("BrokerMonitorScreen.bid")); // "買入"
        askLabel.setText(ResManager.getText("BrokerMonitorScreen.ask")); // "賣出"
    }

    public boolean isShowBrokerFirmMonitor() {
        return showBrokerFirmMonitor;
    }

    public void setShowBrokerFirmMonitor(boolean showBrokerFirmMonitor) {
        if (showBrokerFirmMonitor != this.showBrokerFirmMonitor) {
            // System.out.println("showBrokerFirmMonitor:" + showBrokerFirmMonitor);
            if (showBrokerFirmMonitor) {
                allButton.setBackground(allButtonSelectedColor);
            } else {
                allButton.setBackground(buttonColor);
            }
        }
        this.showBrokerFirmMonitor = showBrokerFirmMonitor;
    }
}
