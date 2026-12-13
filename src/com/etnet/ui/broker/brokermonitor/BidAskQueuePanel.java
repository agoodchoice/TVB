package com.etnet.ui.broker.brokermonitor;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.SortedSet;
import java.util.TreeSet;

import javax.swing.JPanel;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.brokermonitor.bean.BrokerMonitorDataAccess;
import com.etnet.ui.broker.brokermonitor.bean.DetailInfo;

public class BidAskQueuePanel extends JPanel {
    BrokerMonitorDataAccess dataAccess;

    public BrokerMonitorDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(BrokerMonitorDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    Font baseFont;
    Font baseNameFont;
    Font baseCodeFont;
    Font boldFont;

    int rownum = 28;
    int columnnumMin = 3;
    int columnnumMax = 5;
    ArrayList<CodeLabel> labelList = new ArrayList<CodeLabel>(columnnumMax * rownum);
    double perRowRatio = 1d / rownum;
    double[][] minSize;
    double[][] maxSize;
    // Color blackColor = Color.BLACK;

    int showMode;

    public int getShowMode() {
        return showMode;
    }

    public void setShowMode(int showMode) {
        this.showMode = showMode;
        changePanelLayout();
    }

    public static final int SHOWSTOCKNAME = 0;
    public static final int SHOWSTOCKCODE = 1;

    String bidAskMode;

    public String getBidAskMode() {
        return bidAskMode;
    }

    public void setBidAskMode(String bidAskMode) {
        this.bidAskMode = bidAskMode;
    }

    Color foreColor;
    Color spreadFgColor = Color.BLACK;

    public Color getForeColor() {
        return foreColor;
    }

    public void setForeColor(Color foreColor) {
        this.foreColor = foreColor;

        if (ResManager.getColor() == ResManager.STANDARD_COLOR_STYLE
                || ResManager.getColor() == ResManager.SOFT_COLOR_STYLE) {
            spreadFgColor = Color.BLACK;
        } else {
            spreadFgColor = Color.WHITE;
        }

        for (int i = 0; i < labelList.size(); i++) {
            CodeLabel label = labelList.get(i);
            label.setForeground(foreColor);

            if (label.getText().startsWith("-") || label.getText().startsWith("+")) {
                label.setForeground(spreadFgColor);
            }
        }
    }

    public void initLayout() {
        minSize = new double[2][];
        minSize[0] = new double[columnnumMin];
        minSize[1] = new double[rownum];
        for (int i = 0; i < columnnumMin; i++) {
            minSize[0][i] = 1d / columnnumMin;
        }
        for (int i = 0; i < rownum; i++) {
            minSize[1][i] = perRowRatio;
        }

        maxSize = new double[2][];
        maxSize[0] = new double[columnnumMax];
        maxSize[1] = new double[rownum];
        for (int i = 0; i < columnnumMax; i++) {
            maxSize[0][i] = 1d / columnnumMax;
        }
        for (int i = 0; i < rownum; i++) {
            maxSize[1][i] = perRowRatio;
        }
        for (int i = 0; i < columnnumMax * rownum; i++) {
            CodeLabel label = new CodeLabel();
            label.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() > 1) {
                        CodeLabel l = (CodeLabel) e.getSource();
                        if (l.getCode() != null && !l.getCode().equals("")) {
                            IQController.getInstance().userPressedMenuitem(
                                                                           IQClient.SINGLE_QUOTE_ID,
                                                                           IQController
                                                                                   .putCode(IQClient.SINGLE_QUOTE_ID, l
                                                                                           .getCode()));
                        }
                    }
                }
            });
            labelList.add(label);
        }
    }

    public void createGUI() {
        initLayout();
        this.setOpaque(false);
        // this.setShowMode(SHOWSTOCKCODE);
    }

    public void changePanelLayout() {
        this.removeAll();
        if (showMode == SHOWSTOCKNAME)
            this.setLayout(new TableLayout(minSize));
        else
            this.setLayout(new TableLayout(maxSize));
        for (int i = 0; i < labelList.size(); i++) {
            int column = i / rownum;
            int row = i % rownum;
            if (showMode == SHOWSTOCKNAME) {
                if (column < columnnumMin) {
                    String posStr = column + "," + row;
                    this.add(labelList.get(i), posStr);
                } else
                    break;
            } else {
                if (column < columnnumMax) {
                    String posStr = column + "," + row;
                    this.add(labelList.get(i), posStr);
                } else
                    break;
            }
        }
        fireDataChanged();
    }

    public BidAskQueuePanel() {
        createGUI();
        dataInit();
    }

    public void dataInit() {
    }

    public static void main(String[] args) {
    }

    public synchronized void fireDataChanged() {
        for (int i = 0; i < columnnumMax * rownum; i++) {
            labelList.get(i).setText("");
            labelList.get(i).setCode(null);
        }
        if (dataAccess != null) {
            int currentSpread = 1;
            int totalCount = 0;
            int labelnum;
            if (showMode == SHOWSTOCKNAME) {
                baseFont = baseNameFont;
                labelnum = columnnumMin * rownum;
            } else {
                baseFont = baseCodeFont;
                labelnum = columnnumMax * rownum;
            }
            if (BrokerMonitorDataAccess.ASKCHAR.equals(bidAskMode)) {
                OutLoop: while (currentSpread < 21) {
                    // SortedSet<DetailInfo> spreadList = dataAccess.getData(currentSpread);
                    SortedSet<DetailInfo> spreadList = null;
                    if (dataAccess.getData(currentSpread) != null) {
                        spreadList = new TreeSet<DetailInfo>(dataAccess.getData(currentSpread));
                    }
                    if (spreadList != null) {
                        // for (int i = 0; i < spreadList.size(); i++) {
                        int i = 0;
                        for (Iterator<DetailInfo> spreadIt = spreadList.iterator(); spreadIt.hasNext();) {
                            DetailInfo info = spreadIt.next();// .get(i);
                            if (totalCount < labelnum - 1) {
                                CodeLabel label = labelList.get(totalCount);
                                label.setBaseFont(baseFont);
                                label.setForeground(getForeColor());
                                label.setText(getShowStr(info));
                                label.setCode(info.getCode());
                                totalCount++;
                            } else if (totalCount == (labelnum - 1)) {
                                if (currentSpread < dataAccess.getMaxSpread()) {
                                    CodeLabel label = labelList.get(totalCount);
                                    label.setBaseFont(baseFont);
                                    label.setForeground(foreColor);
                                    label.setText(" ******");
                                    label.setCode(null);
                                } else if (currentSpread == dataAccess.getMaxSpread()) {
                                    if (i < spreadList.size() - 1) {
                                        CodeLabel label = labelList.get(totalCount);
                                        label.setBaseFont(baseFont);
                                        label.setForeground(foreColor);
                                        label.setText(" ******");
                                        label.setCode(null);
                                    } else {
                                        CodeLabel label = labelList.get(totalCount);
                                        label.setBaseFont(baseFont);
                                        label.setForeground(getForeColor());
                                        label.setText(getShowStr(info));
                                        label.setCode(info.getCode());
                                    }
                                }
                                break OutLoop;
                            }
                            i++;
                        }
                    }
                    if (totalCount < labelnum - 1) {
                        CodeLabel label = labelList.get(totalCount);
                        label.setBaseFont(boldFont);
                        // label.setForeground(foreColor);
                        label.setText(" +" + currentSpread + "s");
                        label.setForeground(spreadFgColor);

                        label.setCode(null);
                        totalCount++;
                        currentSpread++;
                    } else if (totalCount == (labelnum - 1)) {
                        if (currentSpread <= dataAccess.getMaxSpread()) {
                            CodeLabel label = labelList.get(totalCount);
                            label.setBaseFont(baseFont);
                            label.setForeground(foreColor);
                            label.setText(" ******");
                            label.setCode(null);
                        } else {
                            CodeLabel label = labelList.get(totalCount);
                            label.setBaseFont(boldFont);
                            // label.setForeground(foreColor);
                            label.setText(" +" + currentSpread + "s");
                            label.setForeground(spreadFgColor);

                            label.setCode(null);
                        }
                        break OutLoop;
                    }
                }
            } else {
                currentSpread = -1;
                OutLoop: while (currentSpread > -21) {
                    // SortedSet<DetailInfo> spreadList = dataAccess.getData(currentSpread);
                    SortedSet<DetailInfo> spreadList = null;
                    SortedSet<DetailInfo> treeSet = dataAccess.getData(currentSpread);
                    if (treeSet != null) {
                        spreadList = new TreeSet<DetailInfo>(treeSet);
                    }
                    if (spreadList != null) {
                        // for (int i = 0; i < spreadList.size(); i++) {
                        int i = 0;
                        for (Iterator<DetailInfo> spreadIt = spreadList.iterator(); spreadIt.hasNext();) {
                            DetailInfo info = spreadIt.next(); // spreadList.get(i);
                            if (totalCount < labelnum - 1) {
                                CodeLabel label = labelList.get(totalCount);
                                label.setBaseFont(baseFont);
                                label.setForeground(getForeColor());
                                label.setText(getShowStr(info));
                                label.setCode(info.getCode());
                                totalCount++;
                            } else if (totalCount == (labelnum - 1)) {
                                if (currentSpread > dataAccess.getMinSpread()) {
                                    CodeLabel label = labelList.get(totalCount);
                                    label.setBaseFont(baseFont);
                                    label.setForeground(foreColor);
                                    label.setText(" ******");
                                    label.setCode(null);
                                } else if (currentSpread == dataAccess.getMinSpread()) {
                                    if (i < spreadList.size() - 1) {
                                        CodeLabel label = labelList.get(totalCount);
                                        label.setBaseFont(baseFont);
                                        label.setForeground(foreColor);
                                        label.setText(" ******");
                                        label.setCode(null);
                                    } else {
                                        CodeLabel label = labelList.get(totalCount);
                                        label.setBaseFont(baseFont);
                                        label.setForeground(getForeColor());
                                        label.setText(getShowStr(info));
                                        label.setCode(info.getCode());
                                    }
                                }
                                break OutLoop;
                            }
                        }
                    }
                    if (totalCount < labelnum - 1) {
                        CodeLabel label = labelList.get(totalCount);
                        label.setBaseFont(boldFont);
                        // label.setForeground(foreColor);
                        label.setText(" " + currentSpread + "s");
                        label.setCode(null);
                        label.setForeground(spreadFgColor);

                        totalCount++;
                        currentSpread--;
                    } else if (totalCount == (labelnum - 1)) {
                        if (currentSpread >= dataAccess.getMinSpread()) {
                            CodeLabel label = labelList.get(totalCount);
                            label.setBaseFont(baseFont);
                            label.setForeground(foreColor);
                            label.setText(" ******");
                            label.setCode(null);
                        } else {
                            CodeLabel label = labelList.get(totalCount);
                            label.setBaseFont(boldFont);
                            // label.setForeground(foreColor);
                            label.setText(" " + currentSpread + "s");
                            label.setForeground(spreadFgColor);
                            label.setCode(null);
                        }
                        break OutLoop;
                    }
                }
            }
            this.repaint();
        }
    }

    public void setColor() {

    }

    public void setFont() {
        baseNameFont = ResManager.getFont("BrokerMonitorScreen.listNameFont");
        baseCodeFont = ResManager.getFont("BrokerMonitorScreen.listCodeFont");
        boldFont = ResManager.getFont("BrokerMonitorScreen.listBoldFont");
        // Font baseFont = new Font("新體明細", Font.PLAIN, 12);
        // Font boldFont = new Font("新體明細", Font.BOLD, 12);
    }

    public void setText() {

    }

    private String getShowStr(DetailInfo info) {
        if (info != null) {
            String showStr = "";
            if (showMode == SHOWSTOCKNAME) {
                showStr = " " + info.getName();
            } else {
                showStr = " " + info.getShowCode();
            }
            if (info.getCount() > 1)
                showStr = showStr + " ~ " + info.getCount();
            return showStr;
        }
        return "";
    }
}
