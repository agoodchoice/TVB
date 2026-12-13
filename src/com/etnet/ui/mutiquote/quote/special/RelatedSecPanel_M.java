/**
 *
 */
package com.etnet.ui.mutiquote.quote.special;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Vector;

import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import com.etnet.network.Sender;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.SortStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.translog.Util;

/**
 * This class display related securities of security.
 * 
 * @author IQ team
 */
public class RelatedSecPanel_M extends IQPanel {
    private JPanel headerPanel;
    private JPanel relatedStockPanel;
    private JPanel relatedWarPanel;
    private JPanel relatedCBBCPanel;

    private IQLabel titleLabel;
    private IQLabel relatedStkName;
    private IQLabel relatedWarName;
    private IQLabel relatedCBBCName;

    private IQLabel[] relatedStkCodeLbs = new IQLabel[8];
    private IQLabel[] relatedWarCodeLbs = new IQLabel[8];
    private IQLabel[] relatedCBBCCodeLbs = new IQLabel[8];

    private Vector<String> stkCodeLst = new Vector<String>();
    private List<String> warCodeLst = new ArrayList<String>();
    private List<String> cbbcCodeLst = new ArrayList<String>();

    private HandCursorLabelMouseListener stkCodeMouseLister;
    private HandCursorLabelMouseListener warCodeMouseLister;
    private HandCursorLabelMouseListener cbbcCodeMouseLister;

    private Color callBullColor = null;
    private Color putBearColor = null;
    private Color inlineCodeFgColor = null;

    private String currCode = null;

    private static final String REQ_ID_WAR = "4";
    private static final String REQ_ID_CBBC = "5";
    private static final String SORT_FIELD_ID = ResManager.getFieldID("turnover");
    private static final String ORDER = "D";
    private static final int START = 0;
    private static final int RECORD_NUM = 10;

    public RelatedSecPanel_M() {
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void active() {
        if (!isActive()) {
            currCode = screen.getCode();
            if ((currCode != null) && (!currCode.trim().equals(""))) {
                this.updateRelatedStk();
                this.setWarCBBCTimerStatus(true);
            }
            this.setActive(true);
            // System.out.println("[" + this.getClass().getSimpleName() + "] active = " + this.isActive());
        }
    }

    @Override
    public void inactive() {
        if (isActive()) {
            this.removeWarCBBCRequest();
            this.clearData();
            this.setWarCBBCTimerStatus(false);
            this.currCode = null;
            this.setActive(false);
            // System.out.println("[" + this.getClass().getSimpleName() + "] active = " + this.isActive());
        }
    }

    public void changeSecCode(String newCode) {
        this.currCode = newCode;
        if (isActive()) {
            this.removeWarCBBCRequest();
            this.updateRelatedStk();
            this.sendWarCBBCRequest();
            this.setWarCBBCTimerStatus(true);
        }
    }

    private void updateRelatedStk() {
        if ((currCode != null) && (!currCode.trim().equals(""))) {
            final String[] codeArray = StaticDataController.getRelatedCode(currCode);

            if (codeArray != null) {
                List<String> newStkCodeList = new ArrayList<String>();
                for (int i = 0; i < codeArray.length; i++) {
                    if (Util.validateCode(codeArray[i])) {
                        newStkCodeList.add(Util.formatCode(codeArray[i]));
                    }
                }
                Collections.sort(newStkCodeList);
                stkCodeLst.clear();
                stkCodeLst.addAll(newStkCodeList);
            } else {
                stkCodeLst.clear();
            }

            for (int i = 0; ((i < relatedStkCodeLbs.length) && (i < stkCodeLst.size())); i++) {
                relatedStkCodeLbs[i].setText(stkCodeLst.get(i));
                // if (i == 0)
                // {
                // relatedStkCodeLbs[i].setIcon(ResManager.getIcon(StaticConst.ICON_LINK_ARROW_02));
                // }
            }
        }
    }

    public void update(DataStruct dataStruct) {
        if ((dataStruct != null) && (dataStruct instanceof SortStruct)) {
            SortStruct struct = (SortStruct) dataStruct;
            final int seqNo = struct.getSeqNo();
            final List<String> codeList = struct.getList();
            if (codeList != null) {
                final List<String> newCodeList = new ArrayList<String>();
                for (String code : codeList) {
                    newCodeList.add(Util.formatCode(code));
                }
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {

                        if (seqNo == warSeqNo) {
                            warCodeLst = newCodeList;
                            for (int i = 0; ((i < relatedWarCodeLbs.length) && (i < warCodeLst.size())); i++) {
                                relatedWarCodeLbs[i].setText(warCodeLst.get(i));
                                String text = null;
                                Color fgColor = null;
                                for (IQLabel lb : relatedWarCodeLbs) {
                                    text = lb.getText();
                                    int type = DataLoadScreen.SEC_TYPE_NONE;
                                    type = Util.getWarrantType(Util.codeTrim(text));
                                    if (type == DataLoadScreen.SEC_TYPE_CALL) {
                                        fgColor = callBullColor;
                                    } else if (type == DataLoadScreen.SEC_TYPE_PUT) {
                                        fgColor = putBearColor;
                                    } else if (type == DataLoadScreen.SEC_TYPE_WAR_INL) {
                                        fgColor = inlineCodeFgColor;
                                    }
                                    lb.setForeground(fgColor);
                                }
                            }
                        } else if (seqNo == cbbcSeqNo) {
                            cbbcCodeLst = newCodeList;
                            for (int i = 0; ((i < relatedCBBCCodeLbs.length) && (i < cbbcCodeLst.size())); i++) {
                                relatedCBBCCodeLbs[i].setText(cbbcCodeLst.get(i));
                                String text = null;
                                Color fgColor = null;
                                for (IQLabel lb : relatedCBBCCodeLbs) {
                                    text = lb.getText();
                                    int type = DataLoadScreen.SEC_TYPE_NONE;
                                    type = Util.getWarrantType(Util.codeTrim(text));
                                    if (type == DataLoadScreen.SEC_TYPE_BULL) {
                                        fgColor = callBullColor;
                                    } else if (type == DataLoadScreen.SEC_TYPE_BEAR) {
                                        fgColor = putBearColor;
                                    }
                                    lb.setForeground(fgColor);
                                }
                            }
                        } else {
                            // System.err.println(" err seqNo = " + seqNo);
                        }
                    }
                });
            }
        }
    }

    ActionListener action = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            sendWarCBBCRequest();
        }
    };

    private int warSeqNo = -1;
    private int cbbcSeqNo = -1;

    public void setWarSeqNo(int warSeqNo) {
        this.warSeqNo = warSeqNo;
    }

    public void setCbbcSeqNo(int cbbcSeqNo) {
        this.cbbcSeqNo = cbbcSeqNo;
    }

    private void sendWarCBBCRequest() {
        if ((currCode != null) && (!currCode.trim().equals(""))) {
            String reqCode = currCode;
            int newSecType = StaticDataController.getSecType(reqCode);
            if ((newSecType == DataLoadScreen.SEC_TYPE_WARR) || (newSecType == DataLoadScreen.SEC_TYPE_CBBC)) {
                reqCode = screen.getUnderlyingCode();
            }

            warSeqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID_WAR, warSeqNo,
                                                                          Sender.COMMAND_ADD_SNAPSHOT, reqCode,
                                                                          SORT_FIELD_ID, ORDER, START, RECORD_NUM,
                                                                          screen);
            cbbcSeqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID_CBBC, cbbcSeqNo,
                                                                           Sender.COMMAND_ADD_SNAPSHOT, reqCode,
                                                                           SORT_FIELD_ID, ORDER, START, RECORD_NUM,
                                                                           screen);
            this.setWarSeqNo(warSeqNo);
            this.setCbbcSeqNo(cbbcSeqNo);
        }
    }

    private void removeWarCBBCRequest() {
        if (warSeqNo != -1) {
            screen.getCommandController().unSubscribeCodeSorting(REQ_ID_WAR, warSeqNo, SORT_FIELD_ID, screen);
            warSeqNo = -1;
        }
        if (cbbcSeqNo != -1) {
            screen.getCommandController().unSubscribeCodeSorting(REQ_ID_CBBC, cbbcSeqNo, SORT_FIELD_ID, screen);
            cbbcSeqNo = -1;
        }
    }

    // Timer warCBBCTimer = new Timer(60 * 1000, action);
    Timer warCBBCTimer = new Timer(10 * 1000, action);

    public void setWarCBBCTimerStatus(boolean start) {
        boolean hasStart = warCBBCTimer.isRunning();
        if (start) {
            this.sendWarCBBCRequest();
            if (!hasStart) {
                warCBBCTimer.restart();
            }
            // System.out.println("timer start = " + warCBBCTimer.isRunning());
        } else if ((!start) && (hasStart)) {
            warCBBCTimer.stop();
            // System.out.println("timer start = " + warCBBCTimer.isRunning());
        }
    }

    @Override
    public void clearData() {
        for (int i = 0; i < relatedStkCodeLbs.length; i++) {
            relatedStkCodeLbs[i].setText("");
            if (i == 0) {
                relatedStkCodeLbs[i].setIcon(null);
            }
        }

        // for(IQLabel lb:relatedStkCodeLbs)
        // {
        // lb.setText("");
        // }

        for (IQLabel lb : relatedWarCodeLbs) {
            lb.setText("");
        }
        for (IQLabel lb : relatedCBBCCodeLbs) {
            lb.setText("");
        }
    }

    private void createGUI() {

        stkCodeMouseLister = new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() >= 2) {
                    if (!isEmpty(e)) {
                        // TODO
                        // System.out.println("Click stkCode = " + getText(e));
                        String code = Util.codeTrim(getText(e));
                        // IQController.getInstance().userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
                        // IQController.putCode(IQClient.SINGLE_QUOTE_ID, code));
                        screen.changeSecCode(code);
                    }
                }
            }
        };
        warCodeMouseLister = new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() >= 2) {
                    if (!isEmpty(e)) {
                        // TODO
                        // System.out.println("Click warCode = " + getText(e));
                        String code = Util.codeTrim(getText(e));
                        // IQController.getInstance().userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
                        // IQController.putCode(IQClient.SINGLE_QUOTE_ID, code));
                        screen.changeSecCode(code);
                    }
                }
            }
        };
        cbbcCodeMouseLister = new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() >= 2) {
                    if (!isEmpty(e)) {
                        // TODO
                        // System.out.println("Click cbbcCode = " + getText(e));
                        String code = Util.codeTrim(getText(e));
                        // IQController.getInstance().userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
                        // IQController.putCode(IQClient.SINGLE_QUOTE_ID, code));
                        screen.changeSecCode(code);
                    }
                }
            }
        };

        headerPanel = new JPanel();
        relatedStockPanel = new JPanel();
        relatedWarPanel = new JPanel();
        relatedCBBCPanel = new JPanel();

        titleLabel = new IQLabel();
        relatedStkName = new IQLabel();
        relatedWarName = new IQLabel();
        relatedCBBCName = new IQLabel();

        headerPanel.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL }, { TableLayout.FILL } }));
        headerPanel.add(titleLabel, "1, 0");

        final double BW = 420D;
        double[] colSize = new double[11];
        for (int i = 0; i < colSize.length; i++) {
            if ((i == 0) || (i == colSize.length - 1)) {
                colSize[i] = 5;
            } else if (i == 1) {
                colSize[i] = TableLayout.FILL;
            } else {
                colSize[i] = 43 / BW;
            }
        }
        TableLayout layout = new TableLayout(new double[][] { colSize, { TableLayout.FILL } });
        relatedStockPanel.setLayout(layout);
        relatedWarPanel.setLayout(layout);
        relatedCBBCPanel.setLayout(layout);

        for (int i = 0; i < relatedStkCodeLbs.length; i++) {
            relatedStkCodeLbs[i] = new IQLabel("66666");
            relatedStkCodeLbs[i].setHorizontalAlignment(SwingConstants.CENTER);
            relatedStkCodeLbs[i].addMouseListener(stkCodeMouseLister);
            relatedStockPanel.add(relatedStkCodeLbs[i], (i + 2) + ", 0");

            // if (i == 0)
            // {
            // relatedStkCodeLbs[i].setIcon(ResManager.getIcon(StaticConst.ICON_LINK_ARROW_02));
            // }
        }
        for (int i = 0; i < relatedWarCodeLbs.length; i++) {
            relatedWarCodeLbs[i] = new IQLabel("77777");
            relatedWarCodeLbs[i].setHorizontalAlignment(SwingConstants.CENTER);
            relatedWarCodeLbs[i].addMouseListener(warCodeMouseLister);
            relatedWarPanel.add(relatedWarCodeLbs[i], (i + 2) + ", 0");
        }
        for (int i = 0; i < relatedCBBCCodeLbs.length; i++) {
            relatedCBBCCodeLbs[i] = new IQLabel("88888");
            relatedCBBCCodeLbs[i].setHorizontalAlignment(SwingConstants.CENTER);
            relatedCBBCCodeLbs[i].addMouseListener(cbbcCodeMouseLister);
            relatedCBBCPanel.add(relatedCBBCCodeLbs[i], (i + 2) + ", 0");
        }
        relatedStockPanel.add(relatedStkName, "1, 0");
        relatedWarPanel.add(relatedWarName, "1, 0");
        relatedCBBCPanel.add(relatedCBBCName, "1, 0");

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
                { TableLayout.FILL, 1.0 / 4, 1.0 / 4, 1.0 / 4 } }));
        this.add(headerPanel, "0, 0");
        this.add(relatedStockPanel, "0, 1");
        this.add(relatedWarPanel, "0, 2");
        this.add(relatedCBBCPanel, "0, 3");
    }

    public void setColor() {
        // Color bgColor = ResManager.getColor("ValueBgColor");
        Color bgColor = ResManager.getColor("ValueBGColor");
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color headerBgColor = ResManager.getColor("TitleBarBGColor");
        Color textColor = ResManager.getColor("TextColor");
        Color codeHyperlinkColor = ResManager.getColor("SingleQuoteScreen.CodeHyperlinkColor");

        callBullColor = ResManager.getColor("CallBullCodeFgColor");
        putBearColor = ResManager.getColor("PutBearCodeFgColor");

        this.setBackground(bgColor);
        headerPanel.setBackground(headerBgColor);
        relatedStockPanel.setBackground(bgColor);
        relatedWarPanel.setBackground(bgColor);
        relatedCBBCPanel.setBackground(bgColor);

        // titleLabel.setForeground(bgColor);
        titleLabel.setForeground(titleTextColor);
        relatedStkName.setForeground(textColor);
        relatedWarName.setForeground(textColor);
        relatedCBBCName.setForeground(textColor);

        for (int i = 0; i < relatedStkCodeLbs.length; i++) {
            relatedStkCodeLbs[i].setForeground(codeHyperlinkColor);
        }
        for (int i = 0; i < relatedWarCodeLbs.length; i++) {
            relatedWarCodeLbs[i].setForeground(codeHyperlinkColor);
        }
        for (int i = 0; i < relatedCBBCCodeLbs.length; i++) {
            relatedCBBCCodeLbs[i].setForeground(codeHyperlinkColor);
        }
        
        this.inlineCodeFgColor = ResManager.getColor("MonitorListScreen.InlineFgColor");
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("RelatedSecNameFont");
        Font codeFont = ResManager.getFont("RelatedSecCodeMQFont");

        titleLabel.setFont(nameFont);
        relatedStkName.setFont(nameFont);
        relatedWarName.setFont(nameFont);
        relatedCBBCName.setFont(nameFont);

        for (int i = 0; i < relatedStkCodeLbs.length; i++) {
            relatedStkCodeLbs[i].setFont(codeFont);
        }
        for (int i = 0; i < relatedWarCodeLbs.length; i++) {
            relatedWarCodeLbs[i].setFont(codeFont);
        }
        for (int i = 0; i < relatedCBBCCodeLbs.length; i++) {
            relatedCBBCCodeLbs[i].setFont(codeFont);
        }
    }

    public void setText() {
        titleLabel.setText(ResManager.getText("MutiQuoteScreen.RelatedSecName"));
        relatedStkName.setText(ResManager.getText("MutiQuoteScreen.RelatedStkName"));
        relatedWarName.setText(ResManager.getText("MutiQuoteScreen.RelatedWarName"));
        relatedCBBCName.setText(ResManager.getText("MutiQuoteScreen.RelatedCBBCName"));
    }
}
