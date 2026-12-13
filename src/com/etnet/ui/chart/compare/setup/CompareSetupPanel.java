package com.etnet.ui.chart.compare.setup;

import java.awt.Color;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.compare.IQCompareChartController;
import com.etnet.ui.chart.compare.bean.CodeInfo;
import com.etnet.ui.chart.compare.bean.CompareSetupInfo;
import com.etnet.ui.chart.compare.bean.DataTypeInfo;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.formatter.Util;

public class CompareSetupPanel extends IQPanel implements ActionListener {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private JLabel titleLabel;
    private SetupRowPanel[] rowPanelArray = new SetupRowPanel[6];
    private JDialog dialogFrame;
    private JLabel showLabel;
    private JRadioButton priceRadioButton;
    private JRadioButton percentRadioButton;
    private JLabel yAxisNameLabel;
    private JRadioButton singleYAxisRadioButton;
    private JRadioButton combineYAxisRadioButton;
    private JPanel bottomPanel;
    private JButton resetButton;
    private JButton resetColorButton;
    private JButton saveButton;

    private JButton submitButton;
    private JButton cancelButton;
    private JLabel displayOrNotLabel;
    private List<CodeInfo> codeInfoList;
    private boolean isShowPrice;
    private JLabel leftAxisLabel;
    private JLabel rightAxisLabel;
    private Map<Integer, CompareSetupInfo> lineNumberToSetupInfoMap;
    private SetupChangeListener setupChangeListener;
    private String leftAxisName;
    private String rightAxisName;
    private WindowListener windowListener;
    private IQCompareChartController compareChartController;
    double autoResizeRatio = IQController.monitorRatio;

    public CompareSetupPanel(JFrame frame) {
        dialogFrame = new JDialog(frame);
        createGUI();
        defaultSelected();
    }

    private void createGUI() {
        titleLabel = new JLabel();

        JPanel allRowspanel = new JPanel();
        double[] rowRatio = new double[rowPanelArray.length];
        for (int i = 0; i < rowRatio.length; i++) {
            rowRatio[i] = TableLayout.FILL;
        }
        allRowspanel.setLayout(new TableLayout(new double[][] { { 0.01, TableLayout.FILL }, rowRatio }));
        for (int i = 0; i < rowPanelArray.length; i++) {
            if (i == 0) {
                rowPanelArray[i] = new SetupRowPanel(this, i + 1, true, false);
                allRowspanel.add(rowPanelArray[i], "1," + i);
            } else if (i == 1) {
                rowPanelArray[i] = new SetupRowPanel(this, i + 1, false, true);
                rowPanelArray[i - 1].setNextRowPanel(rowPanelArray[i]);
                rowPanelArray[i].setPreviousRowPanel(rowPanelArray[i - 1]);
                allRowspanel.add(rowPanelArray[i], "1," + i);
            } else {
                rowPanelArray[i] = new SetupRowPanel(this, i + 1, false, false);
                rowPanelArray[i - 1].setNextRowPanel(rowPanelArray[i]);
                rowPanelArray[i].setPreviousRowPanel(rowPanelArray[i - 1]);
                allRowspanel.add(rowPanelArray[i], "1," + i);
            }
        }
        JPanel topPanel = createCenterTopPane();
        JPanel mainPanel = new JPanel();
        mainPanel.setBorder(BorderFactory.createLineBorder(new Color(184, 207, 229)));
        mainPanel.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.18, TableLayout.FILL, 0.03 } }));
        mainPanel.add(topPanel, "0,0");
        mainPanel.add(allRowspanel, "0,1");

        bottomPanel = bottomButtonPanel();
        this.setTitle(ResManager.getText("CompareChart.Setup_Title"));
        this.setLayout(new TableLayout(new double[][] { { 0.02, TableLayout.FILL, 0.02 },
                { 0.13, TableLayout.FILL, 0.20, 0.13 } }));
        this.add(titleLabel, "1,0");
        this.add(mainPanel, "1,1");
        this.add(bottomPanel, "0,3,2,3");
        dialogFrame.setResizable(false);
        dialogFrame.setSize((int)(640*autoResizeRatio), (int)(450*autoResizeRatio));
        dialogFrame.setModal(true);
        dialogFrame.getContentPane().add(this);
        dialogFrame.setVisible(false);
    }

    public void setTitle(String title) {
        if (dialogFrame != null) {
            dialogFrame.setTitle(title);
        }
    }

    public JDialog getDialogFrame() {
        return dialogFrame;
    }

    public void addWindowAction(WindowListener windowListener) {
        this.windowListener = windowListener;
        dialogFrame.addWindowListener(windowListener);
    }

    public void addSetupChangeListener(SetupChangeListener setupChangeListener) {
        this.setupChangeListener = setupChangeListener;
    }

    private void defaultSelected() {
        this.priceRadioButton.setSelected(true);
        this.singleYAxisRadioButton.setSelected(true);
        this.rowPanelArray[1].getLeftCheckBox().setSelected(true);
    }

    private JPanel bottomButtonPanel() {
        resetButton = new JButton();
        resetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                resetValueConfig();
            }
        });
        resetColorButton = new JButton();
        resetColorButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                resetColor();
            }
        });
        saveButton = new JButton();
        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveActionListener();
            }
        });
        submitButton = new JButton();
        submitButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                submitActionListener(true);
            }
        });
        cancelButton = new JButton();
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dialogFrame.setVisible(false);
                if (windowListener != null) {
                    windowListener.windowClosing(null);
                }
            }
        });
        resetButton.setFocusPainted(false);
        resetColorButton.setFocusPainted(false);
        saveButton.setFocusPainted(false);
        submitButton.setFocusPainted(false);
        cancelButton.setFocusPainted(false);
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel
                .setLayout(new TableLayout(new double[][] {
                        { 0.02, 0.2, 0.01, 0.2, 0.01, 0.17, 0.06, 0.15, 0.01, 0.15, 0.02 },
                        { 0.25, TableLayout.FILL, 0.25 } }));
        panel.add(resetButton, "1,1");
        panel.add(resetColorButton, "3,1");
        panel.add(saveButton, "5,1");
        panel.add(submitButton, "7,1");
        panel.add(cancelButton, "9,1");
        return panel;
    }

    private void submitActionListener(boolean isCloseDailog) {
        boolean isChange = false;
        List<CodeInfo> newCodeInfoList = new ArrayList<CodeInfo>();
        boolean isMainCodeHaveValue = true;
        boolean otherCodeHaveNotNull = false;
        boolean isHaveInvalidateCode = false;
        for (int i = 0; i < rowPanelArray.length; i++) {
            if (!rowPanelArray[i].stopIfInputeState()) {
                isHaveInvalidateCode = true;
                break;
            }
            if (rowPanelArray[i].getConfig(newCodeInfoList, codeInfoList.get(i), lineNumberToSetupInfoMap.get(i))) {
                isChange = true;
            }
            String newCode = newCodeInfoList.get(i).getCode();
            if (i == 0 && (newCode == null || "".equals(newCode))) {
                isMainCodeHaveValue = false;
            } else if (newCode != null && !"".equals(newCode)) {
                otherCodeHaveNotNull = true;
            }
        }
        if (isHaveInvalidateCode) {
            return;
        }
        if (isMainCodeHaveValue || (!isMainCodeHaveValue && !otherCodeHaveNotNull)) {
            if ((isChange || priceRadioButton.isSelected() != isShowPrice) && setupChangeListener != null) {
                DataTypeInfo info = new DataTypeInfo();
                info.setLeftAxis(rowPanelArray[1].getLeftCheckBox().isSelected());
                info.setDataType(priceRadioButton.isSelected());
                setupChangeListener.stateChange(info, newCodeInfoList);
            }
            if (isCloseDailog) {
                dialogFrame.setVisible(false);
                if (windowListener != null) {
                    windowListener.windowClosing(null);
                }
            }
        } else {
            Util.showMessageDialog(CompareSetupPanel.this, ResManager.getText("CompareChart.Setup_Line1"));
        }
    }

    private void saveActionListener() {
        if (lineNumberToSetupInfoMap == null) {
            return;
        }
        List<Color> codeColorList = new ArrayList<Color>();
        for (int i = 0; i < rowPanelArray.length; i++) {
            rowPanelArray[i].getConfig(new ArrayList<CodeInfo>(), codeInfoList.get(i), lineNumberToSetupInfoMap.get(i));
            codeColorList.add(lineNumberToSetupInfoMap.get(i).getColor());
        }
        SetupFileController.saveSingleSetupColor(codeColorList, compareChartController.etChartPanel.parent
                .getChartTabId(), compareChartController.getDataModel());
        compareChartController.refreshNewColor();
    }

    protected void resetValueConfig() {
        this.clearData();
        for (int i = 0; i < this.rowPanelArray.length; i++) {
            this.rowPanelArray[i].setDisplayOrNot(true);
        }
        CodeInfo info = compareChartController.normalChartCodeInfo;
        if (info != null && info.getCode() != null) {
            this.rowPanelArray[0].setCode(info.getCode());
        }
        this.rowPanelArray[1].getLeftCheckBox().setSelected(true);
        this.percentRadioButton.setSelected(true);
        changeLayoutByDataType(false);
    }

    private void resetColor() {
        List<Color> colorList = compareChartController.getDataModel().getCurrentColorConfig().getCompareLineColorList();
        for (int i = 0; i < colorList.size(); i++) {
            rowPanelArray[i].setColorButtonDefaultColor(colorList.get(i));
        }
    }

    private JPanel createCenterTopPane() {
        showLabel = new JLabel();
        showLabel.setHorizontalAlignment(JLabel.CENTER);
        ButtonGroup buttonGroup = new ButtonGroup();
        priceRadioButton = new JRadioButton();
        priceRadioButton.setFocusPainted(false);
        priceRadioButton.addActionListener(this);
        percentRadioButton = new JRadioButton();
        percentRadioButton.addActionListener(this);
        percentRadioButton.setFocusPainted(false);
        buttonGroup.add(priceRadioButton);
        buttonGroup.add(percentRadioButton);

        yAxisNameLabel = new JLabel();
        yAxisNameLabel.setHorizontalAlignment(JLabel.CENTER);
        buttonGroup = new ButtonGroup();
        singleYAxisRadioButton = new JRadioButton();
        singleYAxisRadioButton.setFocusPainted(false);
        singleYAxisRadioButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                for (int i = 1; i < rowPanelArray.length; i++) {
                    rowPanelArray[i].clearSelecte();
                }
                rowPanelArray[0].getRightCheckBox().setSelected(true);
                rowPanelArray[1].getLeftCheckBox().setSelected(true);
            }
        });
        combineYAxisRadioButton = new JRadioButton();
        combineYAxisRadioButton.setFocusPainted(false);
        combineYAxisRadioButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                for (int i = 0; i < rowPanelArray.length; i++) {
                    if (!rowPanelArray[i].getRightCheckBox().isSelected()) {
                        rowPanelArray[i].getRightCheckBox().setSelected(true);
                    }
                }
            }
        });
        buttonGroup.add(singleYAxisRadioButton);
        buttonGroup.add(combineYAxisRadioButton);

        leftAxisLabel = new JLabel();
        leftAxisLabel.setHorizontalAlignment(JLabel.CENTER);

        rightAxisLabel = new JLabel();
        rightAxisLabel.setHorizontalAlignment(JLabel.CENTER);

        displayOrNotLabel = new JLabel();
        displayOrNotLabel.setHorizontalAlignment(JLabel.CENTER);

        JPanel thirdRowPanel = new JPanel();
        thirdRowPanel.setLayout(new TableLayout(new double[][] {
                { 0.08, 0.12, 0.12, 0.02, TableLayout.FILL, 0.1, 0.1, 0.30 }, { TableLayout.FILL } }));
        thirdRowPanel.add(displayOrNotLabel, "0,0");
        thirdRowPanel.add(leftAxisLabel, "5,0");
        thirdRowPanel.add(rightAxisLabel, "6,0");

        JPanel panel = new JPanel();
        panel.setLayout(new TableLayout(new double[][] { { 0.12, 0.18, 0.21, TableLayout.FILL },
                { 0.08, TableLayout.FILL, 0.36 } }));
        panel.add(showLabel, "0,1");
        panel.add(percentRadioButton, "1,1");
        panel.add(priceRadioButton, "2,1");
        panel.add(thirdRowPanel, "0,2,3,2");
        return panel;
    }

    public void showSetup(JButton setupButton, List<CodeInfo> codeInfoList, boolean isShowPrice) {
        this.codeInfoList = codeInfoList;
        this.isShowPrice = isShowPrice;
        this.clearData();
        setLineMapColor2ColorButton(lineNumberToSetupInfoMap);
        enterInitConfig();
        Point point = setupButton.getLocationOnScreen();
        point.setLocation(point.x - dialogFrame.getWidth(), point.y + setupButton.getHeight() + 2);
        dialogFrame.setLocation(point);
        dialogFrame.setVisible(true);
    }

    public void initSetupInfo(Map<Integer, CompareSetupInfo> lineNumberToSetupInfoMap) {
        this.lineNumberToSetupInfoMap = lineNumberToSetupInfoMap;
        setLineMapColor2ColorButton(lineNumberToSetupInfoMap);
    }

    private void setLineMapColor2ColorButton(Map<Integer, CompareSetupInfo> lineNumberToSetupInfoMap) {
        if (lineNumberToSetupInfoMap == null) {
            return;
        }
        for (int i = 0; i < rowPanelArray.length; i++) {
            rowPanelArray[i].setColorButtonDefaultColor(lineNumberToSetupInfoMap.get(i).getColor());
            if (rowPanelArray[i].getLeftCheckBox() != null) {
                if (lineNumberToSetupInfoMap.get(i).isLeftAxis()) {
                    rowPanelArray[i].getLeftCheckBox().setSelected(true);
                } else {
                    rowPanelArray[i].getRightCheckBox().setSelected(true);
                }
            }
        }
    }

    private void enterInitConfig() {
        if (this.codeInfoList == null) {
            return;
        }
        if (isShowPrice) {
            this.priceRadioButton.setSelected(true);
        } else {
            this.percentRadioButton.setSelected(true);
        }
        changeLayoutByDataType(this.isShowPrice);
        for (int i = 0; i < this.codeInfoList.size(); i++) {
            CodeInfo info = this.codeInfoList.get(i);
            if (info.getCode() == null) {
                this.rowPanelArray[i].setCode("");
                this.rowPanelArray[i].setDisplayOrNot(info.isDisplay());
                continue;
            }
            this.rowPanelArray[i].setCode(info.getCode());
            this.rowPanelArray[i].setDisplayOrNot(info.isDisplay());
        }
    }

    public void yAxisRadioButtonChange(SetupRowPanel setupRowPanel, boolean isLeftAction) {
        if (this.singleYAxisRadioButton.isSelected()) {
            for (int i = 0; i < this.rowPanelArray.length; i++) {
                if (this.rowPanelArray[i] == setupRowPanel) {
                    continue;
                }
                if (isLeftAction) {
                    if (this.rowPanelArray[i].getLeftCheckBox().isSelected()) {
                        this.rowPanelArray[i].clearSelecte();
                    }
                } else {
                    if (this.rowPanelArray[i].getRightCheckBox().isSelected()) {
                        this.rowPanelArray[i].clearSelecte();
                    }
                }
            }
            // check left or right if no none selected,
            boolean leftNoneSelected = true;
            boolean rightNoneSelected = true;
            for (int i = 0; i < this.rowPanelArray.length; i++) {
                if (this.rowPanelArray[i].getLeftCheckBox().isSelected()) {
                    leftNoneSelected = false;
                }
                if (this.rowPanelArray[i].getRightCheckBox().isSelected()) {
                    rightNoneSelected = false;
                }
            }
            if (leftNoneSelected) {// if left none to selected
                if (this.rowPanelArray[0].getRightCheckBox().isSelected()) {
                    // if right first have selected, so selected left second
                    this.rowPanelArray[1].getLeftCheckBox().setSelected(true);
                } else {
                    // default selected left first.
                    this.rowPanelArray[0].getLeftCheckBox().setSelected(true);
                }
            } else if (rightNoneSelected) {// if right none to select
                if (this.rowPanelArray[0].getLeftCheckBox().isSelected()) {
                    // if left first have selected, so selected right second
                    this.rowPanelArray[1].getRightCheckBox().setSelected(true);
                } else {
                    // default selected right first.
                    this.rowPanelArray[0].getRightCheckBox().setSelected(true);
                }
            }
        }
    }

    public void setText() {
        for (int i = 0; i < rowPanelArray.length; i++) {
            rowPanelArray[i].setText();
        }
        leftAxisName = ResManager.getText("CompareChart.Setup_LeftAxis");
        rightAxisName = ResManager.getText("CompareChart.Setup_RightAxis");
        showLabel.setText(ResManager.getText("CompareChart.Setup_Display"));
        priceRadioButton.setText(ResManager.getText("CompareChart.Setup_Price"));
        percentRadioButton.setText(ResManager.getText("CompareChart.Setup_Percentage"));
        yAxisNameLabel.setText("Y 軸: ");
        singleYAxisRadioButton.setText("單獨Y軸");
        combineYAxisRadioButton.setText("聯合Y軸");
        leftAxisLabel.setText(leftAxisName);
        this.rightAxisLabel.setText(rightAxisName);
        // resetButton.setText(ResManager.getText("CompareChart.Setup_Reset"));
        resetButton.setText(SystemProperty.getResource("ChartSetJPanel.jButton1.text"));
        resetColorButton.setText(SystemProperty.getResource("ChartPanel.RestoreDefaultColorBtnText"));
        saveButton.setText(SystemProperty.getResource("ChartPanel.Save.Color"));
        submitButton.setText(ResManager.getText("CompareChart.Setup_OK"));
        cancelButton.setText(ResManager.getText("CompareChart.Setup_Cancel"));
        this.titleLabel.setText(ResManager.getText("CompareChart.Setup_Title"));
        this.setTitle(ResManager.getText("CompareChart.Setup_Title"));
    }

    public void setFont() {
        Font baseFont = ResManager.getFont("CompareChart.SetupCommonFont",autoResizeRatio);
        Font baseFont1 = ResManager.getFont("CompareChart.SetupCommonFont1",autoResizeRatio);
        for (int i = 0; i < rowPanelArray.length; i++) {
            rowPanelArray[i].setFont();
        }

        Font font = SystemProperty.getSystemFont();
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));

        showLabel.setFont(baseFont);
        priceRadioButton.setFont(baseFont);
        percentRadioButton.setFont(baseFont);
        yAxisNameLabel.setFont(baseFont);
        singleYAxisRadioButton.setFont(baseFont);
        combineYAxisRadioButton.setFont(baseFont);
        
         resetButton.setFont(baseFont1);
         resetColorButton.setFont(baseFont1);
         saveButton.setFont(baseFont1);
         submitButton.setFont(baseFont1);
         cancelButton.setFont(baseFont1);
         
        this.leftAxisLabel.setFont(ResManager.getFont("CompareChart.SetupButtonFont",autoResizeRatio));
        this.rightAxisLabel.setFont(ResManager.getFont("CompareChart.SetupButtonFont",autoResizeRatio));
        displayOrNotLabel.setFont(baseFont);
    }

    public void setColor() {
        for (int i = 0; i < rowPanelArray.length; i++) {
            rowPanelArray[i].setColor();
        }
        Color fg = new Color(51, 51, 51);
        showLabel.setForeground(fg);
        priceRadioButton.setForeground(fg);
        percentRadioButton.setForeground(fg);
        yAxisNameLabel.setForeground(fg);
        singleYAxisRadioButton.setForeground(fg);
        combineYAxisRadioButton.setForeground(fg);
        resetButton.setForeground(fg);
        resetColorButton.setForeground(fg);
        saveButton.setForeground(fg);
        submitButton.setForeground(fg);
        cancelButton.setForeground(fg);
        displayOrNotLabel.setForeground(fg);
        this.leftAxisLabel.setForeground(fg);
        this.rightAxisLabel.setForeground(fg);
        bottomPanel.setBackground(new Color(240, 251, 251));
    }

    @Override
    public void clearData() {
        for (int i = 0; i < rowPanelArray.length; i++) {
            rowPanelArray[i].clearData();
        }
    }

    private void setEnable(boolean b) {
        for (int i = 1; i < this.rowPanelArray.length; i++) {
            if (i > 1) {
                rowPanelArray[i].getDisplayOrNotCheckBox().setEnabled(b);
            }
            if (i > 1) {
                rowPanelArray[i].getCodeTextField().setEditable(b);
            }
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == this.priceRadioButton) {
            changeLayoutByDataType(true);
        } else if (e.getSource() == this.percentRadioButton) {
            changeLayoutByDataType(false);
        }
    }

    private void changeLayoutByDataType(boolean isPriceCompare) {
        if (isPriceCompare) {
            leftAxisLabel.setText(leftAxisName);
            this.rightAxisLabel.setText(rightAxisName);
            this.rowPanelArray[0].setVisibleRadioButton(true);
            this.rowPanelArray[1].setVisibleRadioButton(true);
            setEnable(false);
        } else {
            leftAxisLabel.setText("");
            this.rightAxisLabel.setText("");
            this.rowPanelArray[0].setVisibleRadioButton(false);
            this.rowPanelArray[1].setVisibleRadioButton(false);
            setEnable(true);
        }
        this.rowPanelArray[0].setFocus();
    }

    public boolean isExistCode(SetupRowPanel setupRowPanel, String formatCode) {
        for (int i = 0; i < rowPanelArray.length; i++) {
            if (rowPanelArray[i] != setupRowPanel) {
                String code = rowPanelArray[i].getCodeTextField().getText();
                if (formatCode.equals(code)) {
                    if (!rowPanelArray[i].getCodeTextField().isEditable()) {
                        String thisCode = setupRowPanel.getCurrCode();
                        if (thisCode.equals(formatCode)) {
                            rowPanelArray[i].setCode("");
                        } else {
                            rowPanelArray[i].setCode(thisCode);
                        }
                        setupRowPanel.setCode(code);
                    } else {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void layoutChange() {
        for (int i = 0; i < rowPanelArray.length; i++) {
            rowPanelArray[i].changeLayout2Normal();
        }
    }

    public void setCompareController(IQCompareChartController compareChartController) {
        this.compareChartController = compareChartController;
    }
}
