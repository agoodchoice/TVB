package com.etnet.ui.chart;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JToggleButton;
import javax.swing.MenuElement;
import javax.swing.MenuSelectionManager;
import javax.swing.SwingUtilities;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.translog.Util;

public class PopupTiSelectionPane extends TiParameterPanel {
    private static final long serialVersionUID = 1L;

    List<AbstractButton> mainTiButtonList = new ArrayList<AbstractButton>();
    List<AbstractButton> addedTiButtonList = new ArrayList<AbstractButton>();
    Map<String, Integer> action2TiMap = new HashMap<String, Integer>();
    double autoResizeRatio = IQController.monitorRatio;

    public PopupTiSelectionPane() {
        createGui();
        moreInit();
    }

    JLabel title1Label = new JLabel();
    JButton clearMainTiBtn = new JButton();
    JLabel title2Label = new JLabel();
    JButton clearAddedTiBtn = new JButton();
    JButton okBtn = new JButton();

    JToggleButton button1_1;
    JToggleButton button1_2;
    JToggleButton button1_3;
    JToggleButton button1_4;
    JToggleButton button1_5;
    JToggleButton button1_6;
    JToggleButton button1_7;
    JToggleButton button2_1;
    JToggleButton button2_2;
    JToggleButton button2_3;
    JToggleButton button2_4;
    JToggleButton button2_5;
    JToggleButton button2_6;
    JToggleButton button2_7;
    JToggleButton button2_8;
    JToggleButton button2_9;
    JToggleButton button2_10;
    JToggleButton button2_11;
    JToggleButton button2_12;
    JToggleButton button2_13;

    private void createGui() {
        button1_1 = createCheckBox("", "main SMA");
        button1_2 = createCheckBox("", "main BB");
        button1_3 = createCheckBox("", "main %BB");
        button1_4 = createCheckBox("", "main SAR");
        button1_5 = createCheckBox("", "main ENV");
        button1_6 = createCheckBox("", "main Vol");
        button1_7 = createCheckBox("", "main TUR");
        mainTiButtonList.add(button1_1);
        mainTiButtonList.add(button1_2);
        // mainTiButtonList.add(button1_3);
        mainTiButtonList.add(button1_4);
        mainTiButtonList.add(button1_5);
        mainTiButtonList.add(button1_6);
        // mainTiButtonList.add(button1_7);

        JPanel separator = new JPanel();
        separator.setBackground(Color.WHITE);

        button2_1 = createCheckBox("", "added DMI");
        button2_2 = createCheckBox("", "added MACD");
        button2_3 = createCheckBox("", "added MOM");
        button2_4 = createCheckBox("", "added OBV");
        button2_5 = createCheckBox("", "added ROC");
        button2_6 = createCheckBox("", "added RSI");
        button2_7 = createCheckBox("", "added STC");
        button2_8 = createCheckBox("", "added Vol");
        button2_9 = createCheckBox("", "added TUR");
        button2_10 = createCheckBox("", "added William");
        button2_11 = createCheckBox("", "added BW");
        button2_12 = createCheckBox("", "added %B");
        button2_13 = createCheckBox("", "added STC2");

        addedTiButtonList.add(button2_1);
        addedTiButtonList.add(button2_2);
        addedTiButtonList.add(button2_3);
        addedTiButtonList.add(button2_4);
        addedTiButtonList.add(button2_5);
        addedTiButtonList.add(button2_6);
        addedTiButtonList.add(button2_7);
        addedTiButtonList.add(button2_13);
        addedTiButtonList.add(button2_8);
        // addedTiButtonList.add(button2_9);
        addedTiButtonList.add(button2_10);
        addedTiButtonList.add(button2_11);
        addedTiButtonList.add(button2_12);

        action2TiMap.put("main SMA", MainTI_SMA);
        action2TiMap.put("main BB", MainTI_BB);
        action2TiMap.put("main %BB", MainTI_PecnteBB);
        action2TiMap.put("main SAR", MainTI_SAR);
        action2TiMap.put("main ENV", MainTI_ENV);
        action2TiMap.put("main Vol", MainTI_VOL);
        action2TiMap.put("main TUR", MainTI_TUR);
        action2TiMap.put("added DMI", AddedTI_DMI);
        action2TiMap.put("added MACD", AddedTI_MACD);
        action2TiMap.put("added MOM", AddedTI_MTM);
        action2TiMap.put("added OBV", AddedTI_OBV);
        action2TiMap.put("added ROC", AddedTI_ROC);
        action2TiMap.put("added RSI", AddedTI_RSI);
        action2TiMap.put("added STC", AddedTI_STC);
        action2TiMap.put("added STC2", AddedTI_STC2);
        action2TiMap.put("added Vol", AddedTI_VOL);
        action2TiMap.put("added TUR", AddedTI_TUR);
        action2TiMap.put("added William", AddedTI_William);
        action2TiMap.put("added BW", AddedTI_BW);
        action2TiMap.put("added %B", AddedTI_PB);

        clearMainTiBtn.setFocusable(false);
        clearAddedTiBtn.setFocusable(false);
        okBtn.setFocusable(false);

        double b = 4*autoResizeRatio;
        double p = TableLayout.PREFERRED;
        double vg = 0;
        double hg = 8*autoResizeRatio;

        double size[][] = { { b, p, hg, 1*autoResizeRatio, hg, p, b },
                { b, p, 4*autoResizeRatio, p, vg, p, vg, p, vg, p, vg, p, vg, p, vg, p, vg, p, vg, p, vg, p, vg, p, vg, p, vg,// To add
                        // some room for STC2
                        20*autoResizeRatio, 4*autoResizeRatio, 1*autoResizeRatio, 4*autoResizeRatio, 20*autoResizeRatio, b } };
        this.setLayout(new TableLayout(size));
        this.add(title1Label, "1, 1");
        this.add(button1_1, "1, 3");
        this.add(button1_2, "1, 5");
        // this.add(button1_3, "1, 7");
        this.add(button1_4, "1, 7");
        this.add(button1_5, "1, 9");
        this.add(button1_6, "1, 11");
        // this.add(button1_7, "1, 15");
        this.add(clearMainTiBtn, "1, 27, CENTER, CENTER");

        this.add(separator, "3, 1, 3, 27");
        this.add(title2Label, "5, 1");
        this.add(button2_1, "5, 3");
        this.add(button2_2, "5, 5");
        this.add(button2_3, "5, 7");
        this.add(button2_4, "5, 9");
        this.add(button2_5, "5, 11");
        this.add(button2_6, "5, 13");
        this.add(button2_7, "5, 15");
        this.add(button2_13, "5, 17");// Added by Rocky

        this.add(button2_8, "5, 19");
        // this.add(button2_9, "5, 19");
        this.add(button2_10, "5, 21");
        this.add(button2_11, "5, 23");
        this.add(button2_12, "5, 25");
        this.add(clearAddedTiBtn, "5, 27, CENTER, CENTER");
        JPanel vSeprator = new JPanel();
        vSeprator.setBackground(Color.white);
        this.add(vSeprator, "1, 29, 5, 29");
        this.add(okBtn, "0, 31, 6, 31, CENTER, CENTER");
        this.setOpaque(false);

        popupMenu.add(this);
        popupMenu.setBackground(new Color(0, 91, 127));
    }

    private void moreInit() {
        ActionListener ml = new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                if (e.getSource() == clearMainTiBtn) {
                    for (int i = 0; i < mainTiButtonList.size(); i++) {
                        mainTiButtonList.get(i).setSelected(false);
                    }
                    return;
                }
                if (e.getSource() == clearAddedTiBtn) {
                    for (int i = 0; i < addedTiButtonList.size(); i++) {
                        addedTiButtonList.get(i).setSelected(false);
                    }
                    return;
                }
                if (e.getSource() == okBtn) {
                    if (okLabelListenr != null) {
                        if (getSelectedMainTIs().size() > 3) {
                            popupMessageDialog(mainTiFullMsg);
                            return;
                        }
                        if (getSelectedAddedTIs().size() > 4) {
                            popupMessageDialog(addedTiFullMsg);
                            return;
                        }
                        if (okLabelListenr != null) {
                            popupMenu.setVisible(false);
                            okLabelListenr.labelClicked();
                        }
                    } else {
                        popupMenu.setVisible(false);
                    }
                    return;
                }
            }
        };
        clearMainTiBtn.addActionListener(ml);
        clearAddedTiBtn.addActionListener(ml);
        okBtn.addActionListener(ml);
    }

    public static final int MainTI_SMA = 1;
    public static final int MainTI_BB = 2;
    public static final int MainTI_PecnteBB = 6;
    public static final int MainTI_SAR = 3;
    public static final int MainTI_ENV = 4;
    public static final int MainTI_VOL = 5;
    public static final int MainTI_TUR = 7;

    public static final int AddedTI_DMI = 1;
    public static final int AddedTI_MACD = 2;
    public static final int AddedTI_MTM = 3;
    public static final int AddedTI_OBV = 4;
    public static final int AddedTI_ROC = 5;
    public static final int AddedTI_RSI = 6;
    public static final int AddedTI_STC = 7;
    public static final int AddedTI_STC2 = 8;
    public static final int AddedTI_VOL = 9;
    public static final int AddedTI_William = 10;
    public static final int AddedTI_BW = 11;
    public static final int AddedTI_PB = 12;
    public static final int AddedTI_TUR = 13;

    private JToggleButton createCheckBox(String text, String actionCommand) {
        JCheckBox checkBox = new JCheckBox(text);
        checkBox.setBorderPaintedFlat(true);
        checkBox.setOpaque(false);
        checkBox.setFocusable(false);
        checkBox.setActionCommand(actionCommand);
        return checkBox;
    }

    public List<Integer> getSelectedMainTIs() {
        List<Integer> list = new ArrayList<Integer>();
        for (int i = 0; i < mainTiButtonList.size(); i++) {
            if (mainTiButtonList.get(i).isSelected()) {
                list.add(action2TiMap.get(mainTiButtonList.get(i).getActionCommand()));
            }
        }
        return list;
    }

    public List<Integer> getSelectedAddedTIs() {
        List<Integer> list = new ArrayList<Integer>();
        for (int i = 0; i < addedTiButtonList.size(); i++) {
            if (addedTiButtonList.get(i).isSelected()) {
                list.add(action2TiMap.get(addedTiButtonList.get(i).getActionCommand()));
            }
        }
        return list;
    }

    private void popupMessageDialog(final String msg) {
        isPopupDialog = true;
        SwingUtilities.invokeLater(new Runnable() {

            public void run() {
                // TODO Auto-generated method stub
                Util.showMessageDialog(popupMenu, msg);

            }

        });
        MenuElement me[] = new MenuElement[1];
        me[0] = (MenuElement) popupMenu;
        MenuSelectionManager.defaultManager().setSelectedPath(me);
        popupMenu.requestFocusInWindow();
        isPopupDialog = false;
    }

    private boolean isPopupDialog = false;
    private JPopupMenu popupMenu = new JPopupMenu() {
        private static final long serialVersionUID = 1L;

        public void menuSelectionChanged(boolean isIncluded) {
            if (isPopupDialog) {
                return;
            }
            super.menuSelectionChanged(isIncluded);
        }
    };
    LabelClickListener okLabelListenr;
    Component baseCmp;

    public void show(List<Integer> mainTIList, List<Integer> addedTIList, Component invoker, int x, int y,
            LabelClickListener listner) {
        okLabelListenr = listner;
        this.setUIStatus(mainTIList, addedTIList);
        baseCmp = invoker;
        popupMenu.show(invoker, x, y);
    }

    private void setUIStatus(List<Integer> mainTIList, List<Integer> addedTIList) {
        for (int i = 0; i < mainTiButtonList.size(); i++) {
            if (mainTIList.contains(i + 1)) {
                mainTiButtonList.get(i).setSelected(true);
            } else {
                mainTiButtonList.get(i).setSelected(false);
            }
        }
        for (int i = 0; i < addedTiButtonList.size(); i++) {
            if (addedTIList.contains(i + 1)) {
                addedTiButtonList.get(i).setSelected(true);
            } else {
                addedTiButtonList.get(i).setSelected(false);
            }
        }
    }

    public void setColor() {
        Color textColor = ResManager.getColor("ChartNormal_TiSelectionPaneTextColor");
        title1Label.setForeground(textColor);
        // clearMainTiBtn.setForeground(textColor);
        title2Label.setForeground(textColor);
        // clearAddedTiBtn.setForeground(textColor);
        // okBtn.setForeground(textColor);

        button1_1.setForeground(textColor);
        button1_2.setForeground(textColor);
        button1_3.setForeground(textColor);
        button1_4.setForeground(textColor);
        button1_5.setForeground(textColor);
        button1_6.setForeground(textColor);
        button1_7.setForeground(textColor);

        button2_1.setForeground(textColor);
        button2_2.setForeground(textColor);
        button2_3.setForeground(textColor);
        button2_4.setForeground(textColor);
        button2_5.setForeground(textColor);
        button2_6.setForeground(textColor);
        button2_7.setForeground(textColor);
        button2_13.setForeground(textColor);
        button2_8.setForeground(textColor);
        button2_9.setForeground(textColor);
        button2_10.setForeground(textColor);
        button2_11.setForeground(textColor);
        button2_12.setForeground(textColor);
    }

    public void setFont() {
        Font btnFont = ResManager.getFont("ChartScreen.popupTiSelectionItem",autoResizeRatio);
        button1_1.setFont(btnFont);
        button1_2.setFont(btnFont);
        button1_3.setFont(btnFont);
        button1_4.setFont(btnFont);
        button1_5.setFont(btnFont);
        button1_6.setFont(btnFont);
        button1_7.setFont(btnFont);

        button2_1.setFont(btnFont);
        button2_2.setFont(btnFont);
        button2_3.setFont(btnFont);
        button2_4.setFont(btnFont);
        button2_5.setFont(btnFont);
        button2_6.setFont(btnFont);
        button2_7.setFont(btnFont);
        button2_13.setFont(btnFont);
        button2_8.setFont(btnFont);
        button2_9.setFont(btnFont);
        button2_10.setFont(btnFont);
        button2_11.setFont(btnFont);
        button2_12.setFont(btnFont);

        title1Label.setFont(btnFont);
        clearMainTiBtn.setFont(btnFont);
        title2Label.setFont(btnFont);
        clearAddedTiBtn.setFont(btnFont);
        okBtn.setFont(btnFont);
    }

    String mainTiFullMsg;
    String addedTiFullMsg;

    private DataModel dataModel;

    public void setText() {
        button1_1.setText(ResManager.getText("Chart.TiSelect_MainSMA"));
        button1_2.setText(ResManager.getText("Chart.TiSelect_MainBB"));
        button1_3.setText(ResManager.getText("Chart.TiSelect_MainPercentBB"));
        button1_4.setText(ResManager.getText("Chart.TiSelect_MainSAR"));
        button1_5.setText(ResManager.getText("Chart.TiSelect_MainENV"));
        button1_6.setText(ResManager.getText("Chart.TiSelect_MainVOL"));
        button1_7.setText(ResManager.getText("Chart.TiSelect_MainTurnover"));

        button2_1.setText(ResManager.getText("Chart.TiSelect_AddedDMI"));
        button2_2.setText(ResManager.getText("Chart.TiSelect_AddedMACD"));
        button2_3.setText(ResManager.getText("Chart.TiSelect_AddedMTM"));
        button2_4.setText(ResManager.getText("Chart.TiSelect_AddedOBV"));
        button2_5.setText(ResManager.getText("Chart.TiSelect_AddedROC"));
        button2_6.setText(ResManager.getText("Chart.TiSelect_AddedRSI"));
        button2_7.setText(ResManager.getText("Chart.TiSelect_AddedSTC"));
        button2_13.setText(ResManager.getText("Chart.TiSelect_AddedSTC2"));// added

        button2_8.setText(ResManager.getText("Chart.TiSelect_AddedVOL"));
        button2_9.setText(ResManager.getText("Chart.TiSelect_AddedTurnover"));
        button2_10.setText(ResManager.getText("Chart.TiSelect_AddedWilliam"));
        button2_11.setText(ResManager.getText("Chart.TiSelect_AddedBW"));
        button2_12.setText(ResManager.getText("Chart.TiSelect_AddedPB"));

        title1Label.setText("<html><u>" + ResManager.getText("Chart.TiSelect_MainTip") + "</u></html>");
        clearMainTiBtn.setText("-" + ResManager.getText("Chart.TiSelect_MainClearAll") + "-");
        title2Label.setText("<html><u>" + ResManager.getText("Chart.TiSelect_AddedTip") + "</u></html>");
        clearAddedTiBtn.setText("-" + ResManager.getText("Chart.TiSelect_AddedClearAll") + "-");
        okBtn.setText(ResManager.getText("Chart.TiSelect_TipOK"));

        mainTiFullMsg = ResManager.getText("Chart.TiSelect_MainTiFullMsg");
        addedTiFullMsg = ResManager.getText("Chart.TiSelect_AddedTiFullMsg");
    }

    public static interface LabelClickListener {
        public void labelClicked();
    }

    public static void main(String[] args) {
        Util.testPanel(new PopupTiSelectionPane(), 350, 300);
    }

    public void setEnabledSecondTi(boolean b) {
        for (int i = 0; i < addedTiButtonList.size(); i++) {
            addedTiButtonList.get(i).setSelected(false);
            addedTiButtonList.get(i).setEnabled(b);
        }
        this.clearMainTiBtn.setEnabled(b);
    }

    public void setEnableMainTi(boolean b) {
        for (int i = 0; i < this.mainTiButtonList.size(); i++) {
            this.mainTiButtonList.get(i).setEnabled(b);
        }
        this.clearMainTiBtn.setEnabled(b);
    }
}
