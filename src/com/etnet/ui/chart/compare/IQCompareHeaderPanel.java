package com.etnet.ui.chart.compare;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import org.jfree.data.time.DateRange;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.newsscreen.Calender;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.commchart.bean.ChartMainDataInfo;
import com.etnet.ui.chart.commchart.bean.MainChartDataAccess.DataType;
import com.etnet.ui.chart.compare.bean.CodeInfo;
import com.etnet.ui.chart.compare.bean.CompareSetupInfo;
import com.etnet.ui.chart.compare.setup.CompareSetupPanel;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQImageLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.translog.Util;

public class IQCompareHeaderPanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private Font numberFont = new Font("Arial", Font.BOLD, 14);
    public Font wordFont = ResManager.getFont("CompareChart.TableWordFont");
    private CompareHeaderDataHandler dataHandler = new CompareHeaderDataHandler();
    private CompareTableCellRenderer tableCellRenderer = new CompareTableCellRenderer(dataHandler, this);
    private CompareHeaderTableModel tableModel = new CompareHeaderTableModel(dataHandler, this);
    private IQScrollPane scroll;
    private IQTable table;
    private IQLabel compareTimeNameLabel;
    private IQLabel compareEndTimeLabel;
    private Observer dataTypeAction;
    private MyTextFieldCellEditor inputCodeCellEditor;
    private IQCompareChartController compareChartController;
    private IQTextField compareBeginTimeTextField;
    private Calender startCalender;
    private String timeFormatErrorTip;
    private CompareSetupPanel setupPanel;
    private IQButton setupButton;
    private List<CodeInfo> codeInfoList;
    protected int currIndex;
    private JPanel compareTimePanel;
    private SimpleDateFormat dateFomat = new SimpleDateFormat("dd/MM/yyyy");
    private IQLabel middleLabel;
    private IQLabel middleLabel_Ext;
    //private IQLabel imageLabel;
    private IQImageLabel imageLabel = new IQImageLabel();
    private IQButton comapareResetButton;
    double autoResizeRatio= IQController.monitorRatio;
    ImageIcon image = new ImageIcon();

    public IQCompareHeaderPanel(IQCompareChartController compareChartController) {
        this.compareChartController = compareChartController;
        this.dateFomat.setLenient(false);
        createGUI();
    }

    private void createGUI() {
        startCalender = new Calender(new Date());
        startCalender.setDefaultDate();
        startCalender.setSize(new Dimension((int)(200*autoResizeRatio), (int)(202*autoResizeRatio)));
        startCalender.inactive();
        startCalender.addActionListener(new Observer() {
            public void update(Observable o, Object arg) {
                handleSelfDefineTime(compareBeginTimeTextField, arg.toString());
            }
        });
        inputCodeCellEditor = new MyTextFieldCellEditor();
        inputCodeCellEditor.setClickCountToStart(1);
        compareTimeNameLabel = new IQLabel() {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                Dimension dimension = super.getPreferredSize();
                if (super.getGraphics() != null) {
                    Font newFont = new Font(wordFont.getName(), wordFont.getStyle(),
                            (int) (wordFont.getSize() * TableLayout.ratio));
                    int width = super.getGraphics().getFontMetrics(newFont)
                            .stringWidth(ResManager.getText("CompareChart.comparePeriod"));
                    dimension.setSize(width, dimension.getHeight());
                }
                return dimension;
            }
        };
                
        imageLabel.setImageDigitalResize(true);
        imageLabel.setRatio(autoResizeRatio);
        imageLabel.setImage(ResManager.getIcon(StaticConst.ICON_CALENDAR));
        
        middleLabel = new IQLabel("") {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                Dimension dimension = super.getPreferredSize();
                if (super.getGraphics() != null) {
                    Font newFont = new Font(wordFont.getName(), wordFont.getStyle(),
                            (int) (wordFont.getSize() * TableLayout.ratio));
                    int width = super.getGraphics().getFontMetrics(newFont)
                            .stringWidth(" " + ResManager.getText("NewsScreen.To")) + 22;
                    int height =  super.getGraphics().getFontMetrics(newFont).getHeight();
                    dimension.setSize(width, height);
                }
                return dimension;
            }
        };
        
        middleLabel_Ext = new IQLabel() {
            private static final long serialVersionUID = 1L;
            //IQLabel middleLabel;
            {
            	TableLayout layout = new TableLayout(new double[][] {
                    {TableLayout.PREFERRED,TableLayout.PREFERRED },
                    {TableLayout.FILL}
            	});
            	
            	this.setLayout(layout);
            	this.add(imageLabel,"0,0");
            	this.add(middleLabel,"1,0");
            }
            
            @Override
            public Dimension getPreferredSize() {
                //Dimension dimension = super.getPreferredSize();
                
//                IconImage temp = imageLabel.getImage();
//              newImage.setImage(image.getImage()
//              .getScaledInstance((int) (image.getIconWidth() * ratio),
//                                 (int) (image.getIconHeight() * ratio),
//                                 Image.SCALE_DEFAULT));
//              
            	Dimension dimension_image = imageLabel.getPreferredSize();
            	Dimension dimension_text = middleLabel.getPreferredSize();
                //setImageDimension(dimension);
            	double maxHeight = dimension_image.getHeight();
            	if(maxHeight <  dimension_text.getHeight()){
            		maxHeight =  dimension_text.getHeight();
            	}
            	
            	
                dimension_image.setSize(dimension_image.getWidth() + dimension_text.getWidth(), maxHeight);
                return dimension_image;
            }
        };
        
        imageLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
            	//Dimension dimension = super.getPreferredSize();
                // if (e.getPoint().x < getIconWidth && isHaveCompareCode()) {
                if (isHaveCompareCode()) {
                    Point location = compareBeginTimeTextField.getLocationOnScreen();
                    location.setLocation(location.x, location.y + compareBeginTimeTextField.getHeight() + 6);
                    startCalender.setLocation(location);
                    startCalender.active(compareBeginTimeTextField.getText().trim());
                }
            }
        });
        compareEndTimeLabel = new IQLabel();
        compareBeginTimeTextField = createBeginTimeTextField();
        compareBeginTimeTextField.setBorder(BorderFactory.createLineBorder(Color.gray));
        compareBeginTimeTextField.setHorizontalAlignment(IQTextField.CENTER);
        compareTimeNameLabel.setHorizontalAlignment(IQLabel.RIGHT);
        compareEndTimeLabel.setHorizontalAlignment(IQLabel.LEFT);
        compareTimePanel = new JPanel();
        compareTimePanel.setOpaque(false);
        comapareResetButton = new IQButton("Reset");
        comapareResetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                compareChartController.resetCompareTime();
            }
        });
        compareTimePanel.setLayout(new TableLayout(new double[][] {
                { 0.015, TableLayout.PREFERRED, TableLayout.PREFERRED, 0.07, 0.15, 0.15,
                        TableLayout.FILL, 0.32, 10 }, { 0.16, TableLayout.FILL, 0.16 } }));
        compareTimePanel.add(compareTimeNameLabel, "1,0,1,2");
        compareTimePanel.add(compareBeginTimeTextField, "2,1");
        // compareTimePanel.add(middleLabel, "3,0,3,2");
        compareTimePanel.add(middleLabel_Ext, "3,0,3,2");
        
        compareTimePanel.add(compareEndTimeLabel, "4,0,4,2");
        compareTimePanel.add(comapareResetButton, "5,1");

        setupButton = new IQButton();
        setupButton.setFocusPainted(false);
        Insets oldInset = setupButton.getMargin();
        setupButton.setMargin(new Insets(oldInset.top, 3, oldInset.bottom, 3));
        setupButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showSetup();
            }
        });
        compareTimePanel.add(setupButton, "7,1");

        table = initTable();
        scroll = new IQScrollPane();
        scroll.getViewport().add(table);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        this.setLayout(new TableLayout(new double[][] { { 14, TableLayout.FILL, 14 }, { 0.18, TableLayout.FILL } }));
        this.add(compareTimePanel, "1,0");
        this.add(scroll, "1,1");
    }

    public boolean isHaveCompareCode() {
        if (this.codeInfoList != null) {
            for (int i = 0; i < this.codeInfoList.size(); i++) {
                if (this.codeInfoList.get(i).getCode() != null) {
                    return true;
                }
            }
        }
        return false;
    }

    public int getCurrIndex() {
        return currIndex;
    }

    public void showSetup() {
        DataType dataType = IQCompareChartController.getDataTypeByIndex(currIndex);
        boolean isPrice = dataType == DataType.price ? true : false;
        setupPanel.showSetup(setupButton, codeInfoList, isPrice);
    }

    public CompareSetupInfo getCompareSetupInfo(String code, int index) {
        return this.compareChartController.getCompareSetInfo(index);
    }

    private IQTextField createBeginTimeTextField() {
        final IQTextField textField = new IQTextField() {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                Dimension dimension = super.getPreferredSize();
                if (super.getGraphics() != null) {
                    Font newFont = new Font(numberFont.getName(), numberFont.getStyle(),
                            (int) (numberFont.getSize() * TableLayout.ratio));
                    int width = super.getGraphics().getFontMetrics(newFont).stringWidth("DD/MM/YYYY");
                    dimension.setSize(width, dimension.getHeight());
                }
                return dimension;
            }
        };
        textField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                textField.selectAll();
            }

            public void focusLost(FocusEvent e) {
            }
        });
        textField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String time = textField.getText().trim();
                if (dateFomat.toPattern().length() != time.length()) {
                    Util.showMessageDialog(textField, timeFormatErrorTip);
                    return;
                }
                handleSelfDefineTime(textField, time);
            }
        });
        return textField;
    }

    private void handleSelfDefineTime(final IQTextField textField, String time) {
        try {
            Date date = dateFomat.parse(time);
            DateRange dataRange = compareChartController.getOrigionTimeRange();
            if (dataRange != null) {
                if (date.before(dataRange.getLowerDate())) {
                    selfDefineTimeWarning(textField, new Date[] { dataRange.getLowerDate(), dataRange.getUpperDate() },
                                          ResManager.getText("CompareChart.lessTime"));
                } else if (date.after(dataRange.getUpperDate())) {
                    selfDefineTimeWarning(textField, new Date[] { dataRange.getLowerDate(), dataRange.getUpperDate() },
                                          ResManager.getText("CompareChart.overTime"));
                } else {
                    textField.setText(time);
                    compareChartController.changeCompareBeginTime(date);
                    refreshCompareTimePeriod();
                    compareChartController.backFocusToHeaderComboBox();
                }
            }
        } catch (ParseException e1) {
            Util.showMessageDialog(textField, timeFormatErrorTip);
        }
    }

    private void selfDefineTimeWarning(final IQTextField textField, Date[] compareTime, String tipText) {
        String beginTime = dateFomat.format(compareTime[0]);
        String endTime = dateFomat.format(compareTime[1]);
        tipText = tipText.replace("{1}", beginTime).replace("{2}", endTime);
        Util.showMessageDialog(compareBeginTimeTextField, tipText);
        textField.requestFocusInWindow();
        textField.setText(beginTime);
        textField.selectAll();
    }

    public CompareSetupPanel initSeupPanel(JFrame frame) {
        this.setupPanel = new CompareSetupPanel(frame);
        this.setupPanel.setFont();
        this.setupPanel.setColor();
        this.setupPanel.setText();
        return setupPanel;
    }

    public CompareSetupPanel getSetupPanel() {
        return setupPanel;
    }

    private IQTable initTable() {
        final IQTable table = new IQTable() {
            private static final long serialVersionUID = 1L;

            @Override
            public TableCellEditor getCellEditor(int row, int column) {
                if (column == 1 && inputCodeCellEditor != null)
                    return inputCodeCellEditor;
                return super.getCellEditor(row, column);
            }
        };
        table.setRowHeight(18);
        table.setBaseHeaderHeight(25);
        table.setModel(tableModel);
        table.setDefaultRenderer(Object.class, tableCellRenderer);
        table.setRowSelectionAllowed(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                Point point = new Point(e.getX(), e.getY());
                int row = table.rowAtPoint(point);
                int column = table.columnAtPoint(point);
                if (row >= 0 && row < dataHandler.getRowCount() && column == 0) {
                    CompareTableDataInfo info = dataHandler.getDataByRow(row);
                    if (info != null && info.getCode() != null) {
                        compareChartController.removeCompareCode(row);
                    }
                }
            }
        });
        setTableColumnWidth(table);

        final JTableHeader th = table.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(tableCellRenderer);
        th.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                TableColumnModel colModel = table.getColumnModel();
                int columnModelIndex = colModel.getColumnIndexAtX(e.getX());
                if (columnModelIndex == 1 || columnModelIndex == 0 || columnModelIndex == 2) {
                    TableColumn fist = table.getColumnModel().getColumn(0);
                    TableColumn second = table.getColumnModel().getColumn(1);
                    TableColumn third = table.getColumnModel().getColumn(2);
                    // because of the cell of column 0, column 1 and column 2 was combined, so compute it total width.
                    int totalWidth = fist.getWidth() + second.getWidth() + third.getWidth();
                    int index = tableCellRenderer.getSelectedRadioButtonIndex(totalWidth, e.getX());
                    th.repaint();
                    if (dataTypeAction != null && index != -1 && currIndex != index) {
                        fireTableChanged();
                        dataTypeAction.update(null, index);
                        currIndex = index;
                    }
                }
            }
        });

        table.getTableHeader().setUI(new CompareTableHeaderUI(tableCellRenderer));
        return table;
    }

    public void setSelectPriceRadioButton(boolean b) {
        tableCellRenderer.setSelectPriceRadioButton(b);
        this.currIndex = b ? 1 : 0;
        table.getTableHeader().repaint();
    }

    public IQTable getTable() {
        return table;
    }

    public MyTextFieldCellEditor getInputCodeCellEditor() {
        return inputCodeCellEditor;
    }

    public void fireTableChanged() {
        inputCodeCellEditor.stopCellEditing();
        this.dataHandler.fireTableDataChanged();
        this.tableModel.fireTableDataChanged();
    }

    public void addDataTypeAction(Observer dataTypeAction) {
        this.dataTypeAction = dataTypeAction;
    }

    @Override
    public void clearData() {
        this.compareBeginTimeTextField.setText("");
        this.compareEndTimeLabel.setText("");
        this.dataHandler.clearData();
        this.tableModel.fireTableDataChanged();
        if (this.setupPanel != null) {
            this.setupPanel.clearData();
        }
    }

    public void clearDataType() {
        this.currIndex = 0;
        this.tableCellRenderer.clearData();
    }

    public void setCodeInfoList(List<CodeInfo> codeInfoList) {
        this.codeInfoList = codeInfoList;
        dataHandler.setCodeInfoList(codeInfoList);
    }

    private void setTableColumnWidth(final JTable table) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Util.setColumnWidth(table, new int[] { 26, 66, 156, 60, 70, 75, 145, 145 });
            }
        });
    }

    public void freshValue(Map<String, ChartMainDataInfo> codeToMainDataInfoMap, int index,
            Map<String, ChartData> codeToChartDataMap, List<Date> timeList) {
        this.dataHandler.freshValue(codeToMainDataInfoMap, index, codeToChartDataMap, timeList);
        refreshCompareTimePeriod();
        this.tableModel.fireTableDataChanged();
    }

    private void refreshCompareTimePeriod() {
        if (this.dataHandler.getCompareTime() != null) {
            String time = this.dataHandler.getCompareTime();
            int i = time.indexOf("-");
            if (i >= 0) {
                if (!compareBeginTimeTextField.isFocusOwner() || compareEndTimeLabel.getText().equals("")) {
                    this.compareBeginTimeTextField.setText(time.substring(0, i).trim());
                }
                this.compareEndTimeLabel.setText(time.substring(i + 1));
            } else {
                this.compareBeginTimeTextField.setText("");
                this.compareEndTimeLabel.setText("");
            }
        }
    }

    public void setFont() {
        numberFont = ResManager.getFont("CompareChart.TableNumFont");
        wordFont = ResManager.getFont("CompareChart.TableWordFont");
        middleLabel.setBaseFont(wordFont);
        compareTimeNameLabel.setBaseFont(wordFont);
        compareEndTimeLabel.setBaseFont(numberFont);
        this.tableCellRenderer.setFont();
        inputCodeCellEditor.setFont();
        compareBeginTimeTextField.setBaseFont(numberFont);
        this.comapareResetButton.setBaseFont(ResManager.getFont("CompareChart.SetupButtonFont"));
        this.setupButton.setBaseFont(ResManager.getFont("CompareChart.SetupButtonFont"));
        if (this.setupPanel != null) {
            this.setupPanel.setFont();
        }
    }

    public void setColor() {
        this.tableCellRenderer.setColor();
        this.setupButton.setBackground(ResManager.getColor("NewsBarBGColor"));
        this.comapareResetButton.setBackground(ResManager.getColor("NewsBarBGColor"));
        compareTimePanel.setBorder(BorderFactory.createLineBorder(Color.gray));
        compareBeginTimeTextField.setBackground(ResManager.getColor("CompareChart.TableInputCellBg"));
        if (compareChartController.getDataModel() != null) {
            scroll.getViewport().setBackground(
                                               compareChartController.getDataModel().getCurrentColorConfig()
                                                       .getAppBodyBGColor());
            this.setBackground(compareChartController.getDataModel().getCurrentColorConfig().getAppBodyBGColor());
            Color fgColor = compareChartController.getDataModel().getCurrentColorConfig().getAppNormalTextColor();
            this.compareTimeNameLabel.setForeground(fgColor);
            this.compareBeginTimeTextField.setForeground(fgColor);
            this.compareEndTimeLabel.setForeground(fgColor);
            middleLabel.setForeground(fgColor);
        }
        if (this.setupPanel != null) {
            this.setupPanel.setColor();
        }
    }

    public void setText() {
        tableModel.setText();
        middleLabel.setText(" " + ResManager.getText("NewsScreen.To"));
        compareTimeNameLabel.setText(ResManager.getText("CompareChart.comparePeriod"));
        this.tableCellRenderer.setText();
        updateTableHeaderTitle();
        timeFormatErrorTip = ResManager.getText("CompareChart.DateFormatError");
        setupButton.setText(ResManager.getText("CompareChart.QuicklySetup"));
        this.comapareResetButton.setText(ResManager.getText("CompareChart.ResetTime"));
        if (this.setupPanel != null) {
            this.setupPanel.setText();
        }
    }

    private void updateTableHeaderTitle() {
        int colomnCount = table.getColumnCount();
        for (int i = 0; i < colomnCount; i++) {
            String title = table.getColumnName(i);
            table.getColumnModel().getColumn(0).setHeaderValue(title);
        }
        this.table.getTableHeader().repaint();
    }

    public class MyTextFieldCellEditor extends DefaultCellEditor {

        private static final long serialVersionUID = 1L;
        final IQLabel inputLabel = new IQLabel();
        private IQTextField textField;

        public MyTextFieldCellEditor() {
            this(new IQTextField());
        }

        public MyTextFieldCellEditor(final IQTextField textField) {
            super(textField);
            this.textField = textField;
            inputLabel.setOpaque(true);
            inputLabel.setLayout(new TableLayout(CompareTableCellRenderer.INPUT_LAYOUT_RATIO));
            inputLabel.add(super.getComponent(), "0,1");
            textField.setBorder(BorderFactory.createLineBorder(new Color(128, 128, 128)));
            textField.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    String code = getCellEditorValue() == null ? "" : getCellEditorValue().toString();
                    if (!StaticDataController.isAShareCode(code)) {
                        code = Util.codeTrim(code);
                    }
                    compareChartController.changeCodeByTableInput(table.getEditingRow(), code);
                }
            });
        }

        public IQTextField getTextField() {
            return textField;
        }

        @Override
        public Component getTableCellEditorComponent(final JTable table, Object value, boolean isSelected,
                final int row, final int column) {
            super.getTableCellEditorComponent(table, value, isSelected, row, column);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    textField.selectAll();
                }
            });
            inputLabel.setBackground(CompareTableCellRenderer.bgColor);
            if (row == 0) {
                inputLabel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(128, 128, 128)));
            } else if (row == table.getRowCount() - 1) {
                inputLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(128, 128, 128)));
            } else {
                inputLabel.setBorder(null);
            }
            return inputLabel;
        }

        public void setFont() {
            textField.setBaseFont(ResManager.getFont("CompareChart.SetupCommonFont"));
        }
    }

    public DataModel getDataModel() {
        return this.compareChartController.getDataModel();
    }

    public void clearTableHighLowTempData() {
        this.dataHandler.clearTableHighLowTempData();
    }
}
