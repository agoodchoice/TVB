package com.etnet.ui.chart;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import com.etnet.client.IQController;
import com.etnet.ui.chart.color.my.ColorButton;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;

public class DrawerSetupPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;

    private JLabel titleLabel;

    private JPanel drawerColorEditPane;
    private JLabel drawerLineTipLabel;
    private JLabel drawerParallelLineTipLabel;
    private JLabel drawerLevelLineTipLabel;
    private JLabel drawerArrowLineTipLabel;
    private JLabel drawerTextTipLabel;
    private JLabel drawerTextBGTipLabel;
    private ColorButton drawerLineColorEditor;
    private ColorButton drawerParallelLineColorEditor;
    private ColorButton drawerLevelLineColorEditor;
    private ColorButton drawerArrowLineColorEditor;
    private ColorButton drawerTextColorEditor;
    private ColorButton drawerTextBGColorEditor;

    private JPanel approxSetupPane;
    private JRadioButton approxSwitchOnBtn;
    private JRadioButton approxSwitchOffBtn;
    private JCheckBox attachOpenChkBox;
    private JCheckBox attachCloseChkBox;
    private JCheckBox attachHeighChkBox;
    private JCheckBox attachLowChkBox;

    private JPanel lineSetupPane;
    private JPanel parallelLinePane;
    private JRadioButton lineStyleLineSegmentBtn;
    private JRadioButton lineStyleLineTrendBtn;
    private JRadioButton lineStyleParallelSegmentBtn;
    private JRadioButton lineStyleParallelTrendBtn;
    double autoResizeRatio = IQController.monitorRatio;

    public DrawerSetupPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private void initComponents() {
        titleLabel = new JLabel("title");

        drawerColorEditPane = createDrawerColorEditPane();
        approxSetupPane = createApproxSetupPane();
        lineSetupPane = createLineSetupPane();
        parallelLinePane = createParallelLinePane();

        TableLayout thisTableLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 10*autoResizeRatio, 25*autoResizeRatio, 10*autoResizeRatio, 164*autoResizeRatio, 10*autoResizeRatio, 95*autoResizeRatio, 
        	10*autoResizeRatio, 49*autoResizeRatio, 10*autoResizeRatio, 49*autoResizeRatio, TableLayout.FILL } });
        this.setLayout(thisTableLayout);
        this.add(titleLabel, "1, 1, LEFT, TOP");
        this.add(drawerColorEditPane, "1, 3");
        this.add(approxSetupPane, "1, 5");
        this.add(lineSetupPane, "1, 7");
        this.add(parallelLinePane, "1, 9");

        addActionListener();
    }

    private void addActionListener() {
        approxSwitchOnBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setBoxSelectStatus(true);
            }
        });

        approxSwitchOffBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setBoxSelectStatus(false);
            }
        });
    }

    private JPanel createDrawerColorEditPane() {
        drawerLineTipLabel = new JLabel("1");
        drawerParallelLineTipLabel = new JLabel("2");
        drawerLevelLineTipLabel = new JLabel("3");
        drawerArrowLineTipLabel = new JLabel("4");
        drawerTextTipLabel = new JLabel("5");
        drawerTextBGTipLabel = new JLabel("6");

        drawerLineColorEditor = new ColorButton();
        drawerParallelLineColorEditor = new ColorButton();
        drawerLevelLineColorEditor = new ColorButton();
        drawerArrowLineColorEditor = new ColorButton();
        drawerTextColorEditor = new ColorButton();
        drawerTextBGColorEditor = new ColorButton();

        double vGap = 5*autoResizeRatio;
        double vRowHeight = 20*autoResizeRatio;
        JPanel result = new JPanel(new TableLayout(new double[][] {
                { 10*autoResizeRatio, 180*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 6*autoResizeRatio, vRowHeight, vGap, vRowHeight, vGap, vRowHeight, vGap, vRowHeight, vGap, vRowHeight, vGap,
                        vRowHeight, TableLayout.FILL } }));
        result.add(drawerLineTipLabel, "1, 1");
        result.add(drawerParallelLineTipLabel, "1, 3");
        result.add(drawerLevelLineTipLabel, "1, 5");
        result.add(drawerArrowLineTipLabel, "1, 7");
        result.add(drawerTextTipLabel, "1, 9");
        result.add(drawerTextBGTipLabel, "1, 11");

        result.add(drawerLineColorEditor, "2, 1");
        result.add(drawerParallelLineColorEditor, "2, 3");
        result.add(drawerLevelLineColorEditor, "2, 5");
        result.add(drawerArrowLineColorEditor, "2, 7");
        result.add(drawerTextColorEditor, "2, 9");
        result.add(drawerTextBGColorEditor, "2, 11");

        result.setBorder(BorderFactory.createTitledBorder(""));

        return result;
    }

    private JPanel createApproxSetupPane() {
        approxSwitchOnBtn = new JRadioButton("Enable", true);
        approxSwitchOffBtn = new JRadioButton("Disable");
        ButtonGroup approxSwitchBtnGp = new ButtonGroup();
        approxSwitchBtnGp.add(approxSwitchOnBtn);
        approxSwitchBtnGp.add(approxSwitchOffBtn);
        JPanel abovePane = new JPanel(new TableLayout(new double[][] { { 80*autoResizeRatio, 80*autoResizeRatio, TableLayout.FILL },
                { TableLayout.FILL } }));
        abovePane.add(approxSwitchOnBtn, "0, 0");
        abovePane.add(approxSwitchOffBtn, "1, 0");

        attachOpenChkBox = new JCheckBox("option 1", true);
        attachCloseChkBox = new JCheckBox("option 2", true);
        attachHeighChkBox = new JCheckBox("option 3", true);
        attachLowChkBox = new JCheckBox("option 4", true);
        JPanel netherPane = new JPanel(new TableLayout(new double[][] { { 5*autoResizeRatio, 140*autoResizeRatio, 10*autoResizeRatio, 140*autoResizeRatio, TableLayout.FILL },
                { 0.5, 0.5 } }));
        netherPane.add(attachOpenChkBox, "1, 0");
        netherPane.add(attachHeighChkBox, "3, 0");
        netherPane.add(attachCloseChkBox, "1, 1");
        netherPane.add(attachLowChkBox, "3, 1");

        setBoxSelectStatus(false);

        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, TableLayout.FILL }, { 0, 20*autoResizeRatio, 5*autoResizeRatio, 40*autoResizeRatio, 5*autoResizeRatio } }));
        result.add(abovePane, "1, 1");
        result.add(netherPane, "1, 3");
        result.setBorder(BorderFactory.createTitledBorder("Approximation"));
        return result;
    }

    private void setBoxSelectStatus(boolean status) {
        attachOpenChkBox.setEnabled(status);
        attachCloseChkBox.setEnabled(status);
        attachHeighChkBox.setEnabled(status);
        attachLowChkBox.setEnabled(status);
    }

    private JPanel createLineSetupPane() {
        lineStyleLineSegmentBtn = new JRadioButton("", true);
        lineStyleLineTrendBtn = new JRadioButton();
        ButtonGroup lineStyleLineBtnGp = new ButtonGroup();
        lineStyleLineBtnGp.add(lineStyleLineSegmentBtn);
        lineStyleLineBtnGp.add(lineStyleLineTrendBtn);

        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 100*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(lineStyleLineSegmentBtn, "1, 1");
        result.add(lineStyleLineTrendBtn, "2, 1");
        result.setBorder(BorderFactory
                .createTitledBorder(SystemProperty.getResource("DrawerSetup.LineStyleSetup.line")));
        return result;
    }

    private JPanel createParallelLinePane() {
        lineStyleParallelSegmentBtn = new JRadioButton();
        lineStyleParallelTrendBtn = new JRadioButton("", true);
        ButtonGroup lineStyleParallelBtnGp = new ButtonGroup();
        lineStyleParallelBtnGp.add(lineStyleParallelSegmentBtn);
        lineStyleParallelBtnGp.add(lineStyleParallelTrendBtn);

        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 100*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(lineStyleParallelSegmentBtn, "1, 1");
        result.add(lineStyleParallelTrendBtn, "2, 1");
        result.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("DrawerSetup.LineStyleSetup.paralleLine")));
        return result;
    }

    @Override
    public void setData2Model(DataModel model) {
        model.setColorLineChart(drawerLineColorEditor.getSelectedColor());
        model.setColorParallel(drawerParallelLineColorEditor.getSelectedColor());
        model.setColorLevel(drawerLevelLineColorEditor.getSelectedColor());
        model.setColorArrow(drawerArrowLineColorEditor.getSelectedColor());
        model.setColorTextItem(drawerTextColorEditor.getSelectedColor());
        model.setColorTextBG(drawerTextBGColorEditor.getSelectedColor());

        if (approxSwitchOnBtn.isSelected()) {
            model.setAttachOpenChk(attachOpenChkBox.isSelected());
            model.setAttachCloseChk(attachCloseChkBox.isSelected());
            model.setAttachHeighChk(attachHeighChkBox.isSelected());
            model.setAttachLowChk(attachLowChkBox.isSelected());
        } else {
            model.setAttachOpenChk(false);
            model.setAttachCloseChk(false);
            model.setAttachHeighChk(false);
            model.setAttachLowChk(false);
        }

        model.setLineTrend(lineStyleLineTrendBtn.isSelected());
        model.setParallelSegment(lineStyleParallelSegmentBtn.isSelected());

        StringBuffer aprxOnOff = new StringBuffer();
        if (approxSwitchOnBtn.isSelected()) {
            aprxOnOff.append("1");
        } else {
            aprxOnOff.append("0");
        }

        if (attachOpenChkBox.isSelected()) {
            aprxOnOff.append("1");
        } else {
            aprxOnOff.append("0");
        }

        if (attachHeighChkBox.isSelected()) {
            aprxOnOff.append("1");
        } else {
            aprxOnOff.append("0");
        }

        if (attachLowChkBox.isSelected()) {
            aprxOnOff.append("1");
        } else {
            aprxOnOff.append("0");
        }

        if (attachCloseChkBox.isSelected()) {
            aprxOnOff.append("1");
        } else {
            aprxOnOff.append("0");
        }
        model.setApproxStr(Integer.valueOf(aprxOnOff.toString().trim(), 2).toString());
    }

    @Override
    public void setData2Panel(DataModel model) {
        drawerLineColorEditor.setSelectedColor(model.getColorLineChart());
        drawerParallelLineColorEditor.setSelectedColor(model.getColorParallel());
        drawerLevelLineColorEditor.setSelectedColor(model.getColorLevel());
        drawerArrowLineColorEditor.setSelectedColor(model.getColorArrow());
        drawerTextColorEditor.setSelectedColor(model.getColorTextItem());
        drawerTextBGColorEditor.setSelectedColor(model.getColorTextBG());

        if (model.isLineTrend()) {
            lineStyleLineTrendBtn.setSelected(true);
        } else {
            lineStyleLineSegmentBtn.setSelected(true);
        }
        if (model.isParallelSegment()) {
            lineStyleParallelSegmentBtn.setSelected(true);
        } else {
            lineStyleParallelTrendBtn.setSelected(true);
        }

        boolean[] statusArr = { true, true, true, true, true };
        if (model.getApproxStr() != null) {
            String approxStr = model.getApproxStr();
            String binaryString = Integer.toBinaryString(Integer.valueOf(approxStr));
            char[] charArray = binaryString.toCharArray();
            char[] tempArray = { '0', '0', '0', '0', '0' };
            int index = 4;
            for (int i = charArray.length - 1; i > -1; i--) {
                tempArray[index] = charArray[i];
                index--;
            }
            statusArr[0] = (tempArray[0] == '1');
            statusArr[1] = (tempArray[1] == '1');
            statusArr[2] = (tempArray[2] == '1');
            statusArr[3] = (tempArray[3] == '1');
            statusArr[4] = (tempArray[4] == '1');
        }

        if (statusArr[0]) {
            approxSwitchOnBtn.setSelected(true);
            setBoxSelectStatus(true);
        } else {
            approxSwitchOffBtn.setSelected(true);
            setBoxSelectStatus(false);
        }

        attachOpenChkBox.setSelected(statusArr[1]);
        attachHeighChkBox.setSelected(statusArr[2]);
        attachLowChkBox.setSelected(statusArr[3]);
        attachCloseChkBox.setSelected(statusArr[4]);
    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("DrawerSetup.titleTip"));

        drawerLineTipLabel.setText(SystemProperty.getResource("DrawerSetup.ColorSetup.drawerLineTip"));
        drawerParallelLineTipLabel.setText(SystemProperty.getResource("DrawerSetup.ColorSetup.drawerParallelLineTip"));
        drawerLevelLineTipLabel.setText(SystemProperty.getResource("DrawerSetup.ColorSetup.drawerLevelLineTip"));
        drawerArrowLineTipLabel.setText(SystemProperty.getResource("DrawerSetup.ColorSetup.drawerArrowLineTip"));
        drawerTextTipLabel.setText(SystemProperty.getResource("DrawerSetup.ColorSetup.drawerTextTip"));
        drawerTextBGTipLabel.setText(SystemProperty.getResource("DrawerSetup.ColorSetup.drawerTextBGTip"));

        approxSetupPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("DrawerSetup.ApproxSetup.title")));
        approxSwitchOnBtn.setText(SystemProperty.getResource("DrawerSetup.ApproxSetup.SwitchONOpt"));
        approxSwitchOffBtn.setText(SystemProperty.getResource("DrawerSetup.ApproxSetup.SwitchOFFOpt"));
        attachOpenChkBox.setText(SystemProperty.getResource("DrawerSetup.ApproxSetup.AttachOpenOpt"));
        attachCloseChkBox.setText(SystemProperty.getResource("DrawerSetup.ApproxSetup.AttachCloseOpt"));
        attachHeighChkBox.setText(SystemProperty.getResource("DrawerSetup.ApproxSetup.AttachHeighOpt"));
        attachLowChkBox.setText(SystemProperty.getResource("DrawerSetup.ApproxSetup.AttachLowOpt"));

        lineSetupPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("DrawerSetup.LineStyleSetup.line")));
        parallelLinePane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("DrawerSetup.LineStyleSetup.paralleLine")));
        lineStyleLineSegmentBtn.setText(SystemProperty.getResource("DrawerSetup.LineStyleSetup.SegmentOpt"));
        lineStyleLineTrendBtn.setText(SystemProperty.getResource("DrawerSetup.LineStyleSetup.TrendPlainOpt"));
        lineStyleParallelSegmentBtn
                .setText(SystemProperty.getResource("DrawerSetup.LineStyleSetup.ParallelSegmentOpt"));
        lineStyleParallelTrendBtn.setText(SystemProperty.getResource("DrawerSetup.LineStyleSetup.ParallelPlainOpt"));

        setFont();
    }

    public void setFont() {
        Font font = SystemProperty.getSystemFont();
        Font font1 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));

        drawerLineTipLabel.setFont(font1);
        drawerParallelLineTipLabel.setFont(font1);
        drawerLevelLineTipLabel.setFont(font1);
        drawerArrowLineTipLabel.setFont(font1);
        drawerTextTipLabel.setFont(font1);
        drawerTextBGTipLabel.setFont(font1);

        approxSwitchOnBtn.setFont(font1);
        approxSwitchOffBtn.setFont(font1);
        attachOpenChkBox.setFont(font1);
        attachCloseChkBox.setFont(font1);
        attachHeighChkBox.setFont(font1);
        attachLowChkBox.setFont(font1);

        lineStyleParallelSegmentBtn.setFont(font1);
        lineStyleParallelTrendBtn.setFont(font1);
        lineStyleLineSegmentBtn.setFont(font1);
        lineStyleLineTrendBtn.setFont(font1);
    }

}
