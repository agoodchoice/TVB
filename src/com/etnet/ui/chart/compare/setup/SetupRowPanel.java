package com.etnet.ui.chart.compare.setup;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import javax.swing.ButtonGroup;
import javax.swing.DefaultButtonModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JRadioButton;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.color.my.ColorButton;
import com.etnet.ui.chart.compare.bean.CodeInfo;
import com.etnet.ui.chart.compare.bean.CompareSetupInfo;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQCheckBox;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class SetupRowPanel extends IQPanel {

    private static final long serialVersionUID = 1L;
    private JRadioButton leftCheckBox;
    private JRadioButton rightCheckBox;
    private JLabel lineNameLabel = new JLabel();
    private StockInputPanel codeInputPanel;
    private JLabel nameLabel = new JLabel();
    private ColorButton colorButton = new ColorButton();
    private JLabel deleteLabel;
    private JLabel upMoveLabel;
    private JLabel downMoveLabel;
    private int row;
    private CompareSetupPanel compareSetupPanel;
    private ButtonGroup group;
    private IQCheckBox displayOrNotCheckBox;
    private boolean isMainRow;
    private boolean isShowYAxis;
    private SetupRowPanel nextSetupRowPanel;
    private SetupRowPanel previousRowPanel;
    private String currCode;
    private TableLayout tableLayout;
    double autoResizeRatio = IQController.monitorRatio;
  
    ImageIcon image1 = new ImageIcon();
  
    ImageIcon image2 = new ImageIcon();
   
    ImageIcon image3 = new ImageIcon();
   

    public SetupRowPanel(CompareSetupPanel compareSetupPanel, int row, boolean isMainRow, boolean isShowYAxis) {
        this.isMainRow = isMainRow;
        this.isShowYAxis = isShowYAxis;
        this.row = row;
        this.compareSetupPanel = compareSetupPanel;
        this.initComponent();
        this.createGUI();

    }

    public void setNextRowPanel(SetupRowPanel nextSetupRowPanel) {
        this.nextSetupRowPanel = nextSetupRowPanel;
    }

    public void setPreviousRowPanel(SetupRowPanel previousRowPanel) {
        this.previousRowPanel = previousRowPanel;
    }

    private void initComponent() {
        codeInputPanel = new StockInputPanel(this.compareSetupPanel);
        if (isShowYAxis || this.isMainRow) {
            leftCheckBox = new JRadioButton();
            rightCheckBox = new JRadioButton();
            rightCheckBox.setSelected(true);
            group = new ButtonGroup();
            group.add(this.leftCheckBox);
            group.add(this.rightCheckBox);
        }
        displayOrNotCheckBox = new IQCheckBox();
        displayOrNotCheckBox.setSelected(true);
        deleteLabel = new JLabel();
        upMoveLabel = new JLabel();
        downMoveLabel = new JLabel();

        deleteLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                codeInputPanel.setText("");
                nameLabel.setText("");
                currCode = "";
                if (codeInputPanel.isEditable()) {
                    codeInputPanel.setFocus();
                }
            }
        });

        upMoveLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                swapCode(previousRowPanel);
            }
        });

        downMoveLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                swapCode(nextSetupRowPanel);
            }
        });
    }

    private void swapCode(SetupRowPanel rowPanel) {
        if (rowPanel != null) {
            String thisCode = codeInputPanel.getText();
            if (!thisCode.equals("")) {
                String previOrNextCode = rowPanel.getCodeTextField().getText();
                rowPanel.setCode(thisCode);
                this.setCode(previOrNextCode);
            }
        }
    }

    private void createGUI() {
        lineNameLabel.setHorizontalAlignment(JLabel.RIGHT);
        codeInputPanel.addChangeListener(new ChangeListener() {
            public void itemChange(String code, boolean isNextFocus) {
                inputCode(code.trim(), isNextFocus);
            }
        });
        codeInputPanel.addChangeLayoutListener(new Observer() {
            public void update(Observable o, Object arg) {
                compareSetupPanel.layoutChange();
            }
        });
        tableLayout = new TableLayout(new double[][] {
                { 0.04, 0.10, 0.12, 0.02, TableLayout.FILL, 0.05, 0.05, 10, 0.18, 10, 0.04, 0.04, 0.04 },
                { 0.1, TableLayout.FILL, 0.1 } });
        this.setLayout(tableLayout);
        if (!isMainRow) {
            this.add(displayOrNotCheckBox, "0,0,0,2");
        }
        this.add(lineNameLabel, "1,0,1,2");
        this.add(codeInputPanel, "2,1");
        this.add(nameLabel, "4,0,4,2");
        if (isShowYAxis) {
            this.add(leftCheckBox, "5,0,5,2");
            this.add(rightCheckBox, "6,0,6,2");
        }
        if (isMainRow) {
            this.add(rightCheckBox, "6,0,6,2");
        }
        this.add(colorButton, "8,1");
        this.add(deleteLabel, "10,0,10,2");
        this.add(upMoveLabel, "11,0,11,2");
        this.add(downMoveLabel, "12,0,12,2");
    }

    public boolean getConfig(List<CodeInfo> newCodeInfoList, CodeInfo info, CompareSetupInfo setupInfo) {
        boolean isChange = false;
        if (info != null) {
            CodeInfo newInfo = formatRealCode(this.codeInputPanel.getText().trim());
            if (!newInfo.equals(info)) {
                isChange = true;
            }
            if (displayOrNotCheckBox != null) {
                newInfo.setDisplay(displayOrNotCheckBox.isSelected());
                if (info.isDisplay() != this.displayOrNotCheckBox.isSelected()) {
                    isChange = true;
                }
            }
            newCodeInfoList.add(newInfo);
        }
        if (setupInfo != null) {
            if (this.leftCheckBox != null) {
                if (setupInfo.isLeftAxis() != this.leftCheckBox.isSelected()) {
                    isChange = true;
                    setupInfo.setLeftAxis(this.leftCheckBox.isSelected());
                }
            }
            if (!this.colorButton.getSelectedColor().equals(setupInfo.getColor())) {
                isChange = true;
                setupInfo.setColor(this.colorButton.getSelectedColor());
            }
        }
        return isChange;
    }

    protected void setFocus() {
        if (this.codeInputPanel.isEditable()) {
            this.codeInputPanel.setFocus();
        }
    }

    public void setColorButtonDefaultColor(Color color) {
        this.colorButton.setSelectedColor(color);
    }

    public StockInputPanel getCodeTextField() {
        return codeInputPanel;
    }

    public boolean setCode(String code) {
        if (code.equals("")) {
            this.codeInputPanel.setText(code);
            this.nameLabel.setText("");
            this.currCode = "";
            return false;
        }
        if (IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
            code = IndexFutureUtil.realCode2DisplayCode(code) == null ? code : IndexFutureUtil
                    .realCode2DisplayCode(code);
            this.codeInputPanel.setText(code);
            this.nameLabel.setText(IndexFutureUtil.displayCode2IndexFutStruct(code).getName());
        } else if (StaticDataController.isAShareCode(code)) {
            this.nameLabel.setText(Util.getSecName(Util.formatAShareCode(code)));
            this.codeInputPanel.setText(Util.getDisCode(code));
        } else if (Util.validateCode(code)) {
            this.nameLabel.setText(Util.getSecName(Util.codeTrim(code)));
            this.codeInputPanel.setText(Util.formatCode(code));
        }
        this.currCode = this.codeInputPanel.getText().trim();
        return true;
    }

    public String getCurrCode() {
        return currCode;
    }

    private SetupRowPanel getFirstRowPanel() {
        SetupRowPanel temp = this.previousRowPanel;
        while (temp != null) {
            if (temp.previousRowPanel == null) {
                return temp;
            } else {
                temp = temp.previousRowPanel;
            }
        }
        return temp == null ? this : temp;
    }

    private void inputCode(String code, boolean nextFocus) {
        if (code.equals("")) {
            this.codeInputPanel.setText(code);
            this.nameLabel.setText("");
            if (nextFocus) {
                gotoNextRow();
            }
            return;
        }
        String formatCode = formatDisplayCode(code);
        if (formatCode == null) {
            this.nameLabel.setText("");
            this.codeInputPanel.setText("");
            Util.showMessageDialog(codeInputPanel, ResManager.getText("CompareChart.validateCode"));
            codeInputPanel.setFocus();
        } else if (this.compareSetupPanel.isExistCode(this, formatCode)) {
            this.codeInputPanel.setText("");
            this.nameLabel.setText("");
            Util.showMessageDialog(codeInputPanel, formatCode + ResManager.getText("CompareChart.codeAlreadyExist"));
            codeInputPanel.setFocus();
        } else {
            setCode(formatCode);
            if (nextFocus) {
                gotoNextRow();
            }
        }
    }

    private void gotoNextRow() {
        if (nextSetupRowPanel != null && nextSetupRowPanel.codeInputPanel.isEditable()) {
            nextSetupRowPanel.setFocus();
        } else {
            getFirstRowPanel().setFocus();
        }
    }

    private String formatDisplayCode(String inputCode) {
        String displayCode = null;
        if (IndexFutureUtil.containDisplayCodeOrRealCode(inputCode)) {
            displayCode = IndexFutureUtil.realCode2DisplayCode(inputCode) == null ? inputCode.toUpperCase()
                    : IndexFutureUtil.realCode2DisplayCode(inputCode);
        } else if (StaticDataController.isAShareCode(inputCode)) {
            displayCode = Util.getDisCode(inputCode);
        } else if (StaticDataController.isValidSecCode(Util.codeTrim(inputCode))) {
            displayCode = Util.formatCode(Util.codeTrim(inputCode));
        }
        return displayCode;
    }

    private CodeInfo formatRealCode(String displayCode) {
        CodeInfo codeInfo = new CodeInfo();
        String realCode = null;
        if (IndexFutureUtil.containDisplayCodeOrRealCode(displayCode)) {
            IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(displayCode);
            realCode = IndexFutureUtil.getIndexFutRealCode(struct);
            codeInfo.setType(struct.getType());
            codeInfo.setFutureMonth(struct.getmonth());
        } else if (StaticDataController.isAShareCode(displayCode)) {
            realCode = Util.formatAShareCode(displayCode);
            codeInfo.setType(0);
        } else if (StaticDataController.isValidSecCode(Util.codeTrim(displayCode))) {
            realCode = Util.codeTrim(displayCode);
            codeInfo.setType(0);
        }
        codeInfo.setCode(realCode);
        return codeInfo;
    }

    public void setDisplayOrNot(boolean isDisplay) {
        if (this.displayOrNotCheckBox != null) {
            this.displayOrNotCheckBox.setSelected(isDisplay);
        }
    }

    public void clearSelecte() {
        group.setSelected(new DefaultButtonModel(), true);
    }

    public JRadioButton getLeftCheckBox() {
        return leftCheckBox;
    }

    public JRadioButton getRightCheckBox() {
        return rightCheckBox;
    }

    @Override
    public void clearData() {
        this.currCode = "";
        codeInputPanel.clearData();
        this.nameLabel.setText("");
        if (this.isMainRow) {
            this.displayOrNotCheckBox.setSelected(true);
        }
    }

    public IQCheckBox getDisplayOrNotCheckBox() {
        return displayOrNotCheckBox;
    }

    public void setText() {
        lineNameLabel.setText(ResManager.getText("CompareChart.Setup_CompareLineTitle") + this.row + ": ");
        codeInputPanel.refreshComboBoxData(Util.getChartFutureAndIndexFullNameList());
    }

    public void setFont() {
        Font baseFont = SystemProperty.getSystemFont();
        Font baseFont1=(new Font(baseFont.getName(), Font.PLAIN, (int)((baseFont.getSize() + 1)*autoResizeRatio)));
        
        
        lineNameLabel.setFont(baseFont1);
//        codeInputPanel.setFont(ResManager.getFont("CompareChart.SetupCodeFont",autoResizeRatio));
        codeInputPanel.setBaseFont(ResManager.getFont("CompareChart.SetupCodeFont",autoResizeRatio));
        nameLabel.setFont(baseFont1);
    }

    public void setColor() {
        Color fg = Color.black;
        this.lineNameLabel.setForeground(fg);
        this.codeInputPanel.setTextFgColor(fg);
        this.nameLabel.setForeground(fg);
//        this.deleteLabel.setIcon(ResManager.getIcon("ChartCompareSetup_ClearIcon"));
        ImageIcon deleteImage=(ResManager.getIcon("ChartCompareSetup_ClearIcon"));
        image1.setImage(deleteImage.getImage()
                .getScaledInstance(Math.max((int) (deleteImage.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (deleteImage.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        deleteLabel.setIcon(image1);
        
//        this.upMoveLabel.setIcon(ResManager.getIcon(StaticConst.ICON_ARROW_UP_GREEN));
        ImageIcon upMoveImage=(ResManager.getIcon(StaticConst.ICON_ARROW_UP_GREEN));
        image2.setImage(upMoveImage.getImage()
                .getScaledInstance(Math.max((int) (upMoveImage.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (upMoveImage.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        upMoveLabel.setIcon(image2);
//        this.downMoveLabel.setIcon(ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_GREEN));
        ImageIcon downMoveImage=(ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_GREEN));
        image3.setImage(downMoveImage.getImage()
                .getScaledInstance(Math.max((int) (downMoveImage.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (downMoveImage.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        downMoveLabel.setIcon(image3);
    }

    public void setVisibleRadioButton(boolean b) {
        if (this.isShowYAxis || this.isMainRow) {
            this.leftCheckBox.setVisible(b);
            this.rightCheckBox.setVisible(b);
            if (b) {
                tableLayout.setColumn(5, 0.06);
                tableLayout.setColumn(6, 0.06);
            } else {
                tableLayout.setColumn(5, 0);
                tableLayout.setColumn(6, 0);
            }
        }
    }

    public boolean stopIfInputeState() {
        return this.codeInputPanel.stopIfInputeState();
    }

    public void changeLayout2Normal() {
        if (!this.codeInputPanel.isShowTextField()) {
            this.codeInputPanel.changeToShowTextFieldLayout(true);
        }
    }
}
