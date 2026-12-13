/**
 *
 */
package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Vector;

import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.network.Sender;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.SortStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.DashedLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.componets.WarCBBCTurnoverBar;
import com.etnet.ui.translog.Util;

/**
 * This class display related securities of security.
 * 
 * @author IQ team
 */
public class RelatedSecPanel extends IQPanel {
    private static final int MIN_ROW_STK = 1;
    private static final int MIN_ROW_WAR = 1;
    private static final int MIN_ROW_CBBC = 1;

    private static final int MAX_ROW_WAR = 3;
    private static final int MAX_ROW_CBBC = 3;

    private static final int MAX_COL = 5;
    private static final int TOTAL_ROW = 6;

    private static final String REQ_ID_WAR = "4";
    private static final String REQ_ID_CBBC = "5";
    private static final String SORT_FIELD_ID = ResManager.getFieldID("turnover");
    private static final String ORDER = "D";
    private static final int START = 0;
    private static final int RECORD_NUM = 40;

    private IQLabel relatedStockName;
    private IQLabel callPutRatioName;
    private IQLabel bullBearRatioName;
    private WarCBBCTurnoverBar callPutRaitoBar;
    private WarCBBCTurnoverBar bullBearRatioBar;

    private DashedLabel dashedLine_01;
    private DashedLabel dashedLine_02;

    private JPanel relatedStkPanel;
    private JPanel relatedWarPanel;
    private JPanel relatedCBBCPanel;

    private JPanel stkTitlePanel;
    private JPanel warTitlePanel;
    private JPanel cbbcTitlePanel;

    private JPanel stkCodesPanel;
    private JPanel warCodesPanel;
    private JPanel cbbcCodesPanel;

    private IQLabel[] allCodeLabels_Stk = new IQLabel[20];
    private IQLabel[] allCodeLabels_War = new IQLabel[40];
    private IQLabel[] allCodeLabels_CBBC = new IQLabel[40];

    private HandCursorLabelMouseListener stkCodeMouseLister;
    private HandCursorLabelMouseListener warCodeMouseLister;
    private HandCursorLabelMouseListener cbbcCodeMouseLister;
    private HandCursorMouseListener ratioBarMouseListener;

    private Vector<String> stkCodeLst = new Vector<String>();
    private List<String> warCodeLst = new ArrayList<String>();
    private List<String> cbbcCodeLst = new ArrayList<String>();

    private List<IQLabel> stkLabelLst = new ArrayList<IQLabel>();
    private List<IQLabel> warLabelLst = new ArrayList<IQLabel>();
    private List<IQLabel> cbbcLabelLst = new ArrayList<IQLabel>();

    private int stkRows = 0;
    private int warRows = 0;
    private int cbbcRows = 0;

    private String currCode = null;

    private Color callBullColor = null;
    private Color putBearColor = null;
    private Color inlineCodeFgColor = null;

    public void regFieldsToScreen(boolean bSubmit) {
        screen.regFields(this.getUnderlyingCode(screen.getCode()), this.getFieldIDs(), this, bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        screen.unRegFields(this.getUnderlyingCode(screen.getCode()), this.getFieldIDs(), this, bSubmit);
    }

    private String getUnderlyingCode(String secCode) {
        String code = null;
        int secType = StaticDataController.getSecType(secCode);
        if (secType == DataLoadScreen.SEC_TYPE_STOCK) {
            code = secCode;
        } else if ((secType == DataLoadScreen.SEC_TYPE_WARR) || (secType == DataLoadScreen.SEC_TYPE_CBBC)) {
            code = StaticDataController.getUnderlyingCode(secCode);
        }
        return code;
    }

    public RelatedSecPanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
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
                        IQController.getInstance().userPressedMenuitem(
                                                                       IQClient.SINGLE_QUOTE_ID,
                                                                       IQController.putCode(IQClient.SINGLE_QUOTE_ID,
                                                                                            code));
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
                        IQController.getInstance().userPressedMenuitem(
                                                                       IQClient.SINGLE_QUOTE_ID,
                                                                       IQController.putCode(IQClient.SINGLE_QUOTE_ID,
                                                                                            code));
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
                        IQController.getInstance().userPressedMenuitem(
                                                                       IQClient.SINGLE_QUOTE_ID,
                                                                       IQController.putCode(IQClient.SINGLE_QUOTE_ID,
                                                                                            code));
                    }
                }
            }
        };

        this.createAllCodeLabels();
        this.createAllTitlePanel();
        this.createAllCodesPanel();

        relatedStkPanel = this.createRelatedStkPanel();
        relatedWarPanel = this.createRelatedWarPanel();
        relatedCBBCPanel = this.createRelatedCBBCPanel();
        dashedLine_01 = new DashedLabel();
        dashedLine_02 = new DashedLabel();

        double[][] size = { { 5, TableLayoutConstants.FILL, 5 }, { 1.0 / 12, 0.5 / 12, 1.0 / 12, 0.5 / 12, 1.0 / 12 } };
        this.setLayout(new TableLayout(size));
        this.add(relatedStkPanel, "1, 0");
        this.add(dashedLine_01, "1, 1");
        this.add(relatedWarPanel, "1, 2");
        this.add(dashedLine_02, "1, 3");
        this.add(relatedCBBCPanel, "1, 4");
    }

    private void ajustLayout() {
        this.calculate();

        // set foreground color for call/put/bull/bear
        String text = null;
        Color fgColor = null;
        for (IQLabel lb : warLabelLst) {
            text = lb.getText();
            int type = DataLoadScreen.SEC_TYPE_NONE;
            type = Util.getWarrantType(Util.codeTrim(text));
            if (type == DataLoadScreen.SEC_TYPE_CALL) {
                fgColor = callBullColor;
            } else if (type == DataLoadScreen.SEC_TYPE_PUT) {
                fgColor = putBearColor;
            } else if (type == DataLoadScreen.SEC_TYPE_WAR_INL) {
            	fgColor = this.inlineCodeFgColor;
            }
            lb.setForeground(fgColor);
        }
        for (IQLabel lb : cbbcLabelLst) {
            text = lb.getText();
            int type = DataLoadScreen.SEC_TYPE_NONE;
            type = Util.getCBBCType(Util.codeTrim(text));
            if (type == DataLoadScreen.SEC_TYPE_BULL) {
                fgColor = callBullColor;
            } else if (type == DataLoadScreen.SEC_TYPE_BEAR) {
                fgColor = putBearColor;
            }
            lb.setForeground(fgColor);
        }

        double[] rowSize = null;
        TableLayout layout = null;
        IQLabel lb = null;

        /* Stock */
        stkTitlePanel.removeAll();
        stkCodesPanel.removeAll();
        stkTitlePanel.add(relatedStockName, "0, 0");
        if (stkRows == 0) {
            for (int i = 0; i < stkLabelLst.size(); i++) {
                lb = stkLabelLst.get(i);
                stkTitlePanel.add(lb, (i + 1) + ", 0");
            }
        } else {
            rowSize = new double[stkRows];
            for (int i = 0; i < rowSize.length; i++) {
                if (rowSize.length == 1) {
                    rowSize[0] = TableLayout.FILL;
                } else {
                    rowSize[i] = 1.0 / rowSize.length;
                }
            }
            layout = (TableLayout) stkCodesPanel.getLayout();
            layout.setRow(rowSize);

            for (int i = 0; i < 4; i++) {
                lb = stkLabelLst.get(i);
                stkTitlePanel.add(lb, (i + 1) + ", 0");
            }

            stkCodesPanel.removeAll();
            int n = 4;
            boolean isOver = false;
            for (int i = 0; i < stkRows; i++) {
                for (int j = 0; j < MAX_COL; j++) {
                    if (n >= stkLabelLst.size()) {
                        isOver = true;
                        break;
                    }
                    lb = stkLabelLst.get(n++);
                    stkCodesPanel.add(lb, j + ", " + i);
                }

                if (isOver) {
                    break;
                }
            }
            stkCodesPanel.revalidate();
            stkCodesPanel.repaint();
        }

        /* Warrant */
        rowSize = new double[warRows];
        for (int i = 0; i < rowSize.length; i++) {
            if (rowSize.length == 1) {
                rowSize[0] = TableLayout.FILL;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        layout = (TableLayout) warCodesPanel.getLayout();
        layout.setRow(rowSize);

        warCodesPanel.removeAll();
        int n = 0;
        boolean isOver = false;
        for (int i = 0; i < warRows; i++) {
            for (int j = 0; j < MAX_COL; j++) {
                if (n >= warLabelLst.size()) {
                    isOver = true;
                    break;
                }
                lb = warLabelLst.get(n++);
                warCodesPanel.add(lb, j + ", " + i);
            }

            if (isOver) {
                break;
            }
        }
        warCodesPanel.revalidate();
        warCodesPanel.repaint();

        /* CBBC */
        rowSize = new double[cbbcRows];
        for (int i = 0; i < rowSize.length; i++) {
            if (rowSize.length == 1) {
                rowSize[0] = TableLayout.FILL;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        layout = (TableLayout) cbbcCodesPanel.getLayout();
        layout.setRow(rowSize);

        cbbcCodesPanel.removeAll();
        n = 0;
        isOver = false;
        for (int i = 0; i < cbbcRows; i++) {
            for (int j = 0; j < MAX_COL; j++) {
                if (n >= cbbcLabelLst.size()) {
                    isOver = true;
                    break;
                }
                lb = cbbcLabelLst.get(n++);
                cbbcCodesPanel.add(lb, j + ", " + i);
            }

            if (isOver) {
                break;
            }
        }
        cbbcCodesPanel.revalidate();
        cbbcCodesPanel.repaint();

        /* stock */
        rowSize = new double[2];
        if (stkRows == 0) {
            rowSize[0] = TableLayout.FILL;
            rowSize[1] = 0d;
        } else {
            rowSize[0] = MIN_ROW_STK * 1.0 / (MIN_ROW_STK + stkRows);
            rowSize[1] = stkRows * 1.0 / (MIN_ROW_STK + stkRows);
        }
        layout = (TableLayout) relatedStkPanel.getLayout();
        layout.setRow(rowSize);
        relatedStkPanel.removeAll();
        relatedStkPanel.revalidate();
        relatedStkPanel.add(stkTitlePanel, "0, 0");
        relatedStkPanel.add(stkCodesPanel, "0, 1");
        relatedStkPanel.revalidate();
        relatedStkPanel.repaint();

        /* Warrant */
        rowSize = new double[2];
        if (warRows == 0) {
            rowSize[0] = TableLayout.FILL;
            rowSize[1] = 0d;
        } else {
            rowSize[0] = MIN_ROW_WAR * 1.0 / (MIN_ROW_WAR + warRows);
            rowSize[1] = warRows * 1.0 / (MIN_ROW_WAR + warRows);
        }
        layout = (TableLayout) relatedWarPanel.getLayout();
        layout.setRow(rowSize);
        relatedWarPanel.removeAll();
        relatedWarPanel.revalidate();
        relatedWarPanel.add(warTitlePanel, "0, 0");
        relatedWarPanel.add(warCodesPanel, "0, 1");
        relatedWarPanel.revalidate();
        relatedWarPanel.repaint();

        /* CBBC */
        rowSize = new double[2];
        if (cbbcRows == 0) {
            rowSize[0] = TableLayout.FILL;
            rowSize[1] = 0d;
        } else {
            rowSize[0] = MIN_ROW_CBBC * 1.0 / (MIN_ROW_CBBC + cbbcRows);
            rowSize[1] = cbbcRows * 1.0 / (MIN_ROW_CBBC + cbbcRows);
        }
        layout = (TableLayout) relatedCBBCPanel.getLayout();
        relatedCBBCPanel.removeAll();
        layout.setRow(rowSize);
        relatedCBBCPanel.revalidate();
        relatedCBBCPanel.add(cbbcTitlePanel, "0, 0");
        relatedCBBCPanel.add(cbbcCodesPanel, "0, 1");
        relatedCBBCPanel.revalidate();
        relatedCBBCPanel.repaint();

        final double R = 20.0d;
        rowSize = new double[5];
        rowSize[0] = (MIN_ROW_STK + stkRows) * 2 / R;
        rowSize[1] = 1 / R;
        rowSize[2] = (MIN_ROW_WAR + warRows) * 2 / R;
        rowSize[3] = 1 / R;
        rowSize[4] = (MIN_ROW_CBBC + cbbcRows) * 2 / R;
        layout = (TableLayout) this.getLayout();
        layout.setRow(rowSize);

        this.removeAll();
        this.revalidate();
        this.add(relatedStkPanel, "1, 0");
        this.add(dashedLine_01, "1, 1");
        this.add(relatedWarPanel, "1, 2");
        this.add(dashedLine_02, "1, 3");
        this.add(relatedCBBCPanel, "1, 4");
        this.revalidate();
        this.repaint();

    }

    public void calculate() {
        // generateTestData();

        stkLabelLst.clear();
        warLabelLst.clear();
        cbbcLabelLst.clear();

        int stkTotal = 0;
        int warTotal = 0;
        int cbbcTotal = 0;
        if (stkCodeLst != null) {
            stkTotal = stkCodeLst.size();
        }
        if (warCodeLst != null) {
            warTotal = warCodeLst.size();
        }
        if (cbbcCodeLst != null) {
            cbbcTotal = cbbcCodeLst.size();
        }

        boolean isWarOver = false;
        boolean isWarReduce = false;
        boolean isCBBCOver = false;
        boolean isCBBCReduce = false;

        IQLabel lb = null;

        /* caculate stk rows */

        if (stkTotal <= 4) {
            stkRows = 0;
        } else {
            int temp = (stkTotal - 4) % MAX_COL;
            if (temp == 0) {
                stkRows = (stkTotal - 4) / MAX_COL;
            } else {
                stkRows = (stkTotal - 4) / MAX_COL + 1;
            }
        }
        /* fill label */
        for (int i = 0; i < stkTotal; i++) {
            lb = allCodeLabels_Stk[i];
            lb.setText(stkCodeLst.get(i));
            stkLabelLst.add(lb);
        }

        /* caculate war rows */
        warRows = (warTotal % MAX_COL == 0) ? (warTotal / MAX_COL) : (warTotal / MAX_COL + 1);
        if (warRows >= MAX_ROW_WAR) {
            warRows = MAX_ROW_WAR;
            if (warTotal % MAX_COL == 0) {
                isWarOver = true;
            }
        }

        /* caculate cbbc rows */
        cbbcRows = (cbbcTotal % MAX_COL == 0) ? (cbbcTotal / MAX_COL) : (cbbcTotal / MAX_COL + 1);
        if (cbbcRows >= MAX_ROW_CBBC) {
            cbbcRows = MAX_ROW_CBBC;
            if (cbbcTotal % MAX_COL == 0) {
                isCBBCOver = true;
            }
        }

        if (stkRows >= TOTAL_ROW) {
            stkRows = TOTAL_ROW;

            if (warRows > 0) {
                isWarReduce = true;
            }
            warRows = 0;

            if (cbbcRows > 0) {
                isCBBCReduce = true;
            }
            cbbcRows = 0;
        } else {
            int rest = TOTAL_ROW - (warRows + cbbcRows);
            if (stkRows > rest) {
                int temp = stkRows - rest;
                warRows = warRows - (temp / 2);
                cbbcRows = cbbcRows - (temp / 2 + temp % 2);
                if (temp <= 1) {
                    // isWarReduce = true;
                    isCBBCReduce = true;
                } else if (temp >= 2) {
                    isWarReduce = true;
                    isCBBCReduce = true;
                }
            }
        }

        /* fill label */
        if (isWarOver || isWarReduce) {
            for (int i = 0; i < (warRows * MAX_COL); i++) {
                lb = allCodeLabels_War[i];
                lb.setText(warCodeLst.get(i));
                warLabelLst.add(lb);
            }
        } else {
            for (int i = 0; i < warTotal; i++) {
                lb = allCodeLabels_War[i];
                try {
                    lb.setText(warCodeLst.get(i));
                } catch (Exception e) {
                    // System.err.println("[info-war]  lb = " + lb + ", i = " + i + ", size = " + warCodeLst.size());
                    e.printStackTrace();
                }
                warLabelLst.add(lb);
            }
        }

        /* fill label */
        if (isCBBCOver || isCBBCReduce) {
            for (int i = 0; i < (cbbcRows * MAX_COL); i++) {
                lb = allCodeLabels_CBBC[i];
                lb.setText(cbbcCodeLst.get(i));
                cbbcLabelLst.add(lb);
            }
        } else {
            for (int i = 0; i < cbbcTotal; i++) {
                lb = allCodeLabels_CBBC[i];
                try {
                    lb.setText(cbbcCodeLst.get(i));
                } catch (Exception e) {
                    // System.err.println("[info-cbbc]  lb = " + lb + ", i = " + i + ", size = " + warCodeLst.size());
                    e.printStackTrace();
                }
                cbbcLabelLst.add(lb);
            }
        }

        // System.out.println("stk size = " + stkCodeLst.size() + ", rows = " + stkRows);
        // System.out.println("war size = " + warCodeLst.size() + ", rows = " + warRows);
        // System.out.println("cbbc size = " + cbbcCodeLst.size() + ", rows = " + cbbcRows);

    }

    /**
     * only for test
     */
    private void generateTestData() {
        stkCodeLst = new Vector<String>();
        warCodeLst = new ArrayList<String>();
        cbbcCodeLst = new ArrayList<String>();

        Random r = new Random();
        int n = r.nextInt(20);
        for (int i = 0; i < n; i++) {
            stkCodeLst.add(90000 + i + "");
        }
        n = r.nextInt(50);
        for (int i = 0; i < n; i++) {
            warCodeLst.add(90000 + i + "");
        }
        n = r.nextInt(50);
        for (int i = 0; i < n; i++) {
            cbbcCodeLst.add(90000 + i + "");
        }
    }

    private void createAllTitlePanel() {
        /* create Stock title panel */
        relatedStockName = new IQLabel();
        final double BW = 230d;
        // stkTitlePanel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL, 42 / BW, 42 / BW, 42 / BW, 42
        // / BW }, { TableLayout.FILL } }));
        stkTitlePanel = new JPanel(new TableLayout(new double[][] {
                { TableLayout.FILL, 44 / BW, 44 / BW, 44 / BW, 44 / BW }, { TableLayout.FILL } }));
        stkTitlePanel.add(relatedStockName, "0, 0");
        stkTitlePanel.setOpaque(false);

        /* create Warrant title panel */
        // callPutRatioName = new IQLabel(arrowIcon);
        callPutRatioName = new IQLabel();
        callPutRatioName.setIconTextGap(0);
        callPutRatioName.setHorizontalAlignment(SwingConstants.LEFT);
        callPutRatioName.setHorizontalTextPosition(SwingConstants.LEFT);

        callPutRaitoBar = new WarCBBCTurnoverBar();
        callPutRaitoBar.setBarHeightRatio(0.9);

        warTitlePanel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL, TableLayout.FILL },
                { TableLayout.FILL } }));
        warTitlePanel.add(callPutRatioName, "0, 0");
        warTitlePanel.add(callPutRaitoBar, "1, 0");
        warTitlePanel.setOpaque(false);

        /* create CBBC title panel */
        // bullBearRatioName = new IQLabel(arrowIcon);
        bullBearRatioName = new IQLabel();
        bullBearRatioName.setIconTextGap(0);
        bullBearRatioName.setHorizontalAlignment(SwingConstants.LEFT);
        bullBearRatioName.setHorizontalTextPosition(SwingConstants.LEFT);

        bullBearRatioBar = new WarCBBCTurnoverBar();
        bullBearRatioBar.setBarHeightRatio(0.9);

        ratioBarMouseListener = new HandCursorMouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // if (e.getClickCount() >= 2) {
                if ((e.getSource() == callPutRaitoBar) && (!callPutRaitoBar.isEmpty())) {
                    // System.out.println("Click callPutRaitoBar, secCode = " + screen.getCode());
                    Map map = IQController.putCode(IQClient.WAR_CBBC_MONITORING_ID, screen.getCode());
                    map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_WARCBBC_WARMONITORING);
                    IQController.getInstance().userPressedMenuitem(IQClient.WAR_CBBC_MONITORING_ID, map);
                } else if ((e.getSource() == bullBearRatioBar) && (!bullBearRatioBar.isEmpty())) {
                    // System.out.println("Click bullBearRatioBar, secCode = " + screen.getCode());
                    Map map = IQController.putCode(IQClient.WAR_CBBC_MONITORING_ID, screen.getCode());
                    map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_WARCBBC_CBBCMONITORING);
                    IQController.getInstance().userPressedMenuitem(IQClient.WAR_CBBC_MONITORING_ID, map);
                } else if ((e.getSource() == callPutRatioName) && (!warCodeLst.isEmpty())) {
                    // System.out.println("Click callPutRaitoBar, secCode = " + screen.getCode());
                    Map map = IQController.putCode(IQClient.WAR_CBBC_MONITORING_ID, screen.getCode());
                    map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_WARCBBC_WARMONITORING);
                    IQController.getInstance().userPressedMenuitem(IQClient.WAR_CBBC_MONITORING_ID, map);
                } else if ((e.getSource() == bullBearRatioName) && (!cbbcCodeLst.isEmpty())) {
                    // System.out.println("Click bullBearRatioBar, secCode = " + screen.getCode());
                    Map map = IQController.putCode(IQClient.WAR_CBBC_MONITORING_ID, screen.getCode());
                    map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_WARCBBC_CBBCMONITORING);
                    IQController.getInstance().userPressedMenuitem(IQClient.WAR_CBBC_MONITORING_ID, map);
                }
                // }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if ((e.getSource() == callPutRaitoBar) && (!callPutRaitoBar.isEmpty())) {
                    callPutRaitoBar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else if ((e.getSource() == bullBearRatioBar) && (!bullBearRatioBar.isEmpty())) {
                    bullBearRatioBar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else if ((e.getSource() == callPutRatioName) && (!warCodeLst.isEmpty())) {
                    callPutRatioName.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else if ((e.getSource() == bullBearRatioName) && (!cbbcCodeLst.isEmpty())) {
                    bullBearRatioName.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }

        };

        callPutRaitoBar.addMouseListener(ratioBarMouseListener);
        bullBearRatioBar.addMouseListener(ratioBarMouseListener);
        callPutRatioName.addMouseListener(ratioBarMouseListener);
        bullBearRatioName.addMouseListener(ratioBarMouseListener);

        cbbcTitlePanel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL, TableLayout.FILL },
                { TableLayout.FILL } }));
        cbbcTitlePanel.add(bullBearRatioName, "0, 0");
        cbbcTitlePanel.add(bullBearRatioBar, "1, 0");
        cbbcTitlePanel.setOpaque(false);
    }

    private void createAllCodesPanel() {
        double[] colSize = new double[MAX_COL];
        for (int i = 0; i < colSize.length; i++) {
            colSize[i] = 1.0 / MAX_COL;
        }

        stkCodesPanel = new JPanel();
        stkCodesPanel.setLayout(new TableLayout(new double[][] { colSize, { TableLayout.FILL } }));
        stkCodesPanel.setOpaque(false);

        warCodesPanel = new JPanel();
        warCodesPanel.setLayout(new TableLayout(new double[][] { colSize, { TableLayout.FILL } }));
        warCodesPanel.setOpaque(false);

        cbbcCodesPanel = new JPanel();
        cbbcCodesPanel.setLayout(new TableLayout(new double[][] { colSize, { TableLayout.FILL } }));
        cbbcCodesPanel.setOpaque(false);
    }

    private void createAllCodeLabels() {
        for (int i = 0; i < allCodeLabels_Stk.length; i++) {
            allCodeLabels_Stk[i] = new IQLabel("99999");
            allCodeLabels_Stk[i].setHorizontalAlignment(SwingConstants.CENTER);
            allCodeLabels_Stk[i].addMouseListener(stkCodeMouseLister);
        }
        for (int i = 0; i < allCodeLabels_War.length; i++) {
            allCodeLabels_War[i] = new IQLabel("99999");
            allCodeLabels_War[i].setHorizontalAlignment(SwingConstants.CENTER);
            allCodeLabels_War[i].addMouseListener(warCodeMouseLister);
        }
        for (int i = 0; i < allCodeLabels_CBBC.length; i++) {
            allCodeLabels_CBBC[i] = new IQLabel("99999");
            allCodeLabels_CBBC[i].setHorizontalAlignment(SwingConstants.CENTER);
            allCodeLabels_CBBC[i].addMouseListener(cbbcCodeMouseLister);
        }
    }

    private JPanel createRelatedStkPanel() {
        JPanel panel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        panel.add(stkTitlePanel, "0, 0");
        panel.setOpaque(false);
        return panel;
    }

    private JPanel createRelatedWarPanel() {
        JPanel panel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        panel.add(warTitlePanel, "0, 0");
        panel.setOpaque(false);
        return panel;
    }

    private JPanel createRelatedCBBCPanel() {
        JPanel panel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        panel.add(cbbcTitlePanel, "0, 0");
        panel.setOpaque(false);
        return panel;
    }

    public void update(DataStruct dataStruct) {
        // System.out.println("update sort");
        if ((dataStruct != null) && (dataStruct instanceof SortStruct)) {
            SortStruct struct = (SortStruct) dataStruct;
            final int seqNo = struct.getSeqNo();
            final List<String> codeList = struct.getList();
            if (codeList != null) {
                final List<String> newCodeList = new ArrayList<String>();
                for (String code : codeList) {
                    newCodeList.add(Util.formatCode(code));
                }
                // System.out.println("code list = " + codeList);

                if (seqNo == warSeqNo) {
                    // System.out.println("seqNo(war) = " + seqNo);
                    // warCodeLst = codeList;
                    warCodeLst = newCodeList;
                } else if (seqNo == cbbcSeqNo) {
                    // System.out.println("seqNo(cbbc) = " + seqNo);
                    // cbbcCodeLst = codeList;
                    cbbcCodeLst = newCodeList;
                } else {
                    // System.err.println(" err seqNo = " + seqNo);
                }
                ajustLayout();
            }
        }
    }

    public void changeSecCode(String newCode) {
        this.currCode = newCode;
        if (isActive()) {
            this.removeWarCBBCRequest();

            this.updateRelatedStk();
            this.sendWarCBBCRequest();
        }
    }

    private void updateRelatedStk() {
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
        ajustLayout();
    }

    @Override
    public void clearData() {
        callPutRaitoBar.clearData();
        bullBearRatioBar.clearData();

        stkCodeLst.clear();
        warCodeLst.clear();
        cbbcCodeLst.clear();
        ajustLayout();
    }

    ActionListener action = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            sendWarCBBCRequest();
        }
    };

    private int warSeqNo = -1;
    private int cbbcSeqNo = -1;

    private void sendWarCBBCRequest() {
        String reqCode = screen.getCode();
        int newSecType = StaticDataController.getSecType(reqCode);
        if ((newSecType == DataLoadScreen.SEC_TYPE_WARR) || (newSecType == DataLoadScreen.SEC_TYPE_CBBC)) {
            reqCode = screen.getUnderlyingCode();
        }

        warSeqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID_WAR, warSeqNo,
                                                                      Sender.COMMAND_ADD_SNAPSHOT, reqCode,
                                                                      SORT_FIELD_ID, ORDER, START, RECORD_NUM, screen);
        cbbcSeqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID_CBBC, cbbcSeqNo,
                                                                       Sender.COMMAND_ADD_SNAPSHOT, reqCode,
                                                                       SORT_FIELD_ID, ORDER, START, RECORD_NUM, screen);
        this.setWarSeqNo(warSeqNo);
        this.setCbbcSeqNo(cbbcSeqNo);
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

    Timer warCBBCTimer = new Timer(60 * 1000, action);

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
    public void active() {
        if (!isActive()) {
            this.updateRelatedStk();
            this.setWarCBBCTimerStatus(true);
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
            this.setActive(false);
            // System.out.println("[" + this.getClass().getSimpleName() + "] active = " + this.isActive());
        }
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("UnderlyingWARTurnover"), callPutRaitoBar);
        fieldToComponentMap.put(ResManager.getFieldID("UnderlyingCBBCTurnover"), bullBearRatioBar);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textLinkColor = ResManager.getColor("TextLinkColor");
        Color codeHyperlinkColor = ResManager.getColor("SingleQuoteScreen.CodeHyperlinkColor");
        Color gridLineColor = ResManager.getColor("GridLineColor");
        Color callTurnoverBGColor = ResManager.getColor("CallTurnoverBGColor");
        Color putTurnoverBGColor = ResManager.getColor("PutTurnoverBGColor");
        Color bullTurnoverBGColor = ResManager.getColor("SingleQuoteScreen.BullTurnoverBGColor");
        Color bearTurnoverBGColor = ResManager.getColor("BearTurnoverBGColor");
        Color ratioBarTextColor = ResManager.getColor("SingleQuoteScreen.RatioBarText");

        callBullColor = ResManager.getColor("CallBullCodeFgColor");
        putBearColor = ResManager.getColor("PutBearCodeFgColor");

        this.setBackground(valueBGColor);
        callPutRaitoBar.setBackground(valueBGColor);
        bullBearRatioBar.setBackground(valueBGColor);

        relatedStockName.setForeground(textLinkColor);
        callPutRatioName.setForeground(textLinkColor);
        bullBearRatioName.setForeground(textLinkColor);

        callPutRaitoBar.setColors(callTurnoverBGColor, putTurnoverBGColor, ratioBarTextColor);
        bullBearRatioBar.setColors(bullTurnoverBGColor, bearTurnoverBGColor, ratioBarTextColor);

        dashedLine_01.setForeground(gridLineColor);
        dashedLine_02.setForeground(gridLineColor);

        for (int i = 0; i < allCodeLabels_Stk.length; i++) {
            allCodeLabels_Stk[i].setForeground(codeHyperlinkColor);
        }
        for (int i = 0; i < allCodeLabels_Stk.length; i++) {
            allCodeLabels_War[i].setForeground(codeHyperlinkColor);
        }
        for (int i = 0; i < allCodeLabels_Stk.length; i++) {
            allCodeLabels_CBBC[i].setForeground(codeHyperlinkColor);
        }
        
        this.inlineCodeFgColor = ResManager.getColor("MonitorListScreen.InlineFgColor");
    }

    public void setFont() {
        Font warCBBCTurnoverBarFont = ResManager.getFont("WarCBBCTurnoverBarFont");
        Font nameFont = ResManager.getFont("RelatedSecNameFont");
        Font codeFont = ResManager.getFont("RelatedSecCodeFont");

        relatedStockName.setBaseFont(nameFont);
        callPutRatioName.setBaseFont(nameFont);
        bullBearRatioName.setBaseFont(nameFont);
        callPutRaitoBar.setBaseFont(warCBBCTurnoverBarFont);
        bullBearRatioBar.setBaseFont(warCBBCTurnoverBarFont);

        for (int i = 0; i < allCodeLabels_Stk.length; i++) {
            allCodeLabels_Stk[i].setBaseFont(codeFont);
        }
        for (int i = 0; i < allCodeLabels_Stk.length; i++) {
            allCodeLabels_War[i].setBaseFont(codeFont);
        }
        for (int i = 0; i < allCodeLabels_Stk.length; i++) {
            allCodeLabels_CBBC[i].setBaseFont(codeFont);
        }
    }

    public void setText() {
        relatedStockName.setText(ResManager.getText("SingleQuoteScreen.relatedStockName"));
        callPutRatioName.setText(ResManager.getText("SingleQuoteScreen.callPutRatioName"));
        bullBearRatioName.setText(ResManager.getText("SingleQuoteScreen.bullBearRatioName"));
    }

    public void setWarSeqNo(int warSeqNo) {
        this.warSeqNo = warSeqNo;
    }

    public void setCbbcSeqNo(int cbbcSeqNo) {
        this.cbbcSeqNo = cbbcSeqNo;
    }
}
