package com.etnet.ui.limitalarm.report;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQController;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQCheckBox;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.limitalarm.LimitAlarmChecker;
import com.etnet.ui.limitalarm.LimitAlarmComboBoxDecorate;
import com.etnet.ui.limitalarm.LimitAlarmComboBoxUpdate;
import com.etnet.ui.limitalarm.arlertwindow.LimitAlarmAddWindow;
import com.etnet.ui.limitalarm.report.bean.LimitAlarmReport;
import com.etnet.ui.limitalarm.report.bean.LimitAlarmReportDataAccess;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmSetupDataAccess;
import com.etnet.ui.translog.Util;

public class LimitAlarmReportScreen extends Screen implements LimitAlarmComboBoxUpdate {
    JPanel panel = new JPanel();
    IQButton setupButton = new IQButton();
    IQButton closeButton = new IQButton();
    IQButton clearAllButton = new IQButton();
    JLabel titleLabel = new JLabel();
    JLabel filterLabel = new JLabel();
    LimitAlarmComboBoxDecorate filterComboBox = new LimitAlarmComboBoxDecorate(this);
    IQCheckBox allCheckBox = new IQCheckBox();

    IQTable table = new IQTable();// 20*13,50,115,74,80,58,74,47,41
    IQScrollPane scrollPane = new IQScrollPane();
    LimitAlarmReportTabelModel model = new LimitAlarmReportTabelModel();
    LimitAlarmReportTabelCellRenderer renderer = new LimitAlarmReportTabelCellRenderer();

    Color bgColor = new Color(234, 234, 234);
    Color buttonColor = new Color(231, 231, 214);
    Color comboBoxColor = Color.WHITE;
    private JTextField filterTextField = filterComboBox.getTextField();
    private double autoResizeRatio = IQController.monitorRatio;
    
    @Override
    public int getFunctionViewType() {
        return FunctionView.POPUP_SCREEN_FUNCTIONVIEW;
    }

    public void setFrame(JFrame frame) {
        this.frame = frame;
        if (frame != null) {
            // frame.setSize(600, 650);
            filterComboBox.setFrame(frame);
            frame.setTitle(container_title);
            JDialog setupDialog = new JDialog(frame);
            setupPanel.setDialog(setupDialog);
        }
    }

    LimitAlarmReportDataAccess dataAccess;
    LimitAlarmSetupPanel setupPanel;
    private LimitAlarmChecker alarmChecker;
    private LimitAlarmReportDataAccess limitAlarmReportDataAccess;

    private LimitAlarmReportScreen() {
        createGUI();
        moreInit();
        setFont();
        setColor();
        setText();
    }

    private void moreInit() {
        limitAlarmReportDataAccess = new LimitAlarmReportDataAccess();
        this.setDataAccess(limitAlarmReportDataAccess);

        LimitAlarmSetupDataAccess setupDataAccess = new LimitAlarmSetupDataAccess();
        setupPanel = LimitAlarmSetupPanel.getInstance();
        setupPanel.setDataAccess(setupDataAccess);
        this.alarmChecker = new LimitAlarmChecker(setupDataAccess);
        alarmChecker.setReportPanel(this);
        setupDataAccess.setDataUser(alarmChecker);
    }


    public void createGUI() {

        double height = 570;
        double width = 680;
        double[][] size = { { 10 / width, 480 / width, 100 / width, 10 / width, 60 / width, 20 / width },
                { 2*autoResizeRatio, 25*autoResizeRatio, 3*autoResizeRatio, UnResizableTableLayout.FILL } };
        double[][] PanelSize = {
                { 10 / width, 150 / width, 55 / width, 80 / width, 80 / width, 100 / width, 15 / width, 75 / width,
                        15 / width, 60 / width, 40 / width }, { 5 / 30.0, 20 / 30.0, 5 / 30.0 } };
        this.setLayout(new UnResizableTableLayout(size));
        this.setBackground(bgColor);
        this.add(panel, "0,0,5,2");
        // panel.setBackground(new Color(10, 50, 95));
        panel.setLayout(new UnResizableTableLayout(PanelSize));
        titleLabel.setForeground(Color.WHITE);
        allCheckBox.setOpaque(false);
        allCheckBox.setFocusable(false);
        allCheckBox.setSelected(true);
        // filterTextField.setBorder(BorderFactory.createLoweredBevelBorder());
        filterComboBox.setClearTextField(false);
        filterLabel.setHorizontalAlignment(JLabel.RIGHT);

        panel.add(titleLabel, "1,1");
        panel.add(filterLabel, "2,1");
        panel.add(filterComboBox, "3,1");
        panel.add(allCheckBox, "4,1");
        panel.add(clearAllButton, "5,1");
        panel.add(setupButton, "7,1");
        panel.add(closeButton, "9,1");
        this.add(scrollPane, "0, 3, 5, 3");

        titleLabel.setHorizontalAlignment(JLabel.LEFT);

        Insets zeroInsets = new Insets(0, 0, 0, 0);
        setupButton.setMargin(zeroInsets);
        closeButton.setMargin(zeroInsets);
        clearAllButton.setMargin(zeroInsets);

        scrollPane.getViewport().add(table);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        table.setModel(model);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowHeight((int)(20*autoResizeRatio));
        table.setBaseHeaderHeight((int)(20 * autoResizeRatio));
        table.setRowSelectionAllowed(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = table.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);

        setTableColumnWidth();

        ActionListener l = new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                btn_actionPerformed(e);
            }

        };
        setupButton.addActionListener(l);
        closeButton.addActionListener(l);
        clearAllButton.addActionListener(l);

        initFilterAction();
    }

    private void initFilterAction() {
        allCheckBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent arg0) {
                checkBoxAction();
            }
        });
    }

    private void checkBoxAction() {
        if (allCheckBox.isSelected()) {
            filterTextField.setText("");
            this.scrollPane.getVerticalScrollBar().setValue(0);
            limitAlarmReportDataAccess.showAllReportData();
            clearAllButton.setText(tip_clearAll);
            model.fireTableDataChanged();
        } else if (filterTextField.getText().equals("")) {
            allCheckBox.setSelected(true);
        }
    }

    private void filterItem(String text, boolean isSelected) {
        if (!text.equals("")) {
            this.scrollPane.getVerticalScrollBar().setValue(0);
            allCheckBox.setSelected(false);
            clearAllButton.setText(tip_ClearFilter);
            limitAlarmReportDataAccess.filterData(text);
            if (Util.validateCode(text) || isSelected) {
                comboBoxSelectAll();
            }
            model.fireTableDataChanged();
        }
    }

    private void comboBoxSelectAll() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                filterTextField.selectAll();
            }
        });
    }

    private void btn_actionPerformed(ActionEvent e) {
        if (e.getSource() == closeButton) {
            frame.setVisible(false);
            return;
        }
        if (e.getSource() == setupButton) {
            if (setupPanel != null) {
                setupPanel.setActive(true);
            }
        } else if (e.getSource() == clearAllButton) {
            int option = Util.showYesNoOptionDialog(dialog, ResManager.getText("LimitAlarm.ClearRecords"));
            if (option == JOptionPane.OK_OPTION) {
                if (this.allCheckBox.isSelected()) {
                    limitAlarmReportDataAccess.clearAllRecords();
                } else {
                    limitAlarmReportDataAccess.clearRecords(filterComboBox.getTextField().getText());
                    limitAlarmReportDataAccess.showAllReportData();
                    filterComboBox.getTextField().setText("");
                }
                model.fireTableDataChanged();
                filterTextField.requestFocusInWindow();
            }
        }
    }

    private void setTableColumnWidth() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableRowsUpdated(-1, -1);
                Util.setColumnWidth(table, new int[] { 80, 80, 180, 180, 140 });
            }
        });
    }

    public static void main(String[] args) {
        Util.testPanel(LimitAlarmReportScreen.getInstance(), 1020, 800);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    private static LimitAlarmReportScreen reportPanel;

    public static LimitAlarmReportScreen getInstance() {
        if (reportPanel == null) {
            reportPanel = new LimitAlarmReportScreen();
        }
        return reportPanel;
    }

    ReadedChangeListener readedChangeListener;

    public void setReadedChangeListener(ReadedChangeListener readedChangeListener) {
        this.readedChangeListener = readedChangeListener;
    }

    public LimitAlarmReportDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(LimitAlarmReportDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
    }

    public LimitAlarmChecker getAlarmChecker() {
        return alarmChecker;
    }

    boolean hasUnread = false;

    public void addReport(LimitAlarmReport report) {
        this.dataAccess.addReport(report);
        if (!this.isShowing() && !hasUnread) {
            hasUnread = true;
            if (readedChangeListener != null)
                readedChangeListener.readed_changed(hasUnread);
        }
        model.fireTableDataChanged();
    }

    public void setFont() {
        Font textFont = ResManager.getFont("AlarmTextFont",autoResizeRatio);
        Font titleFont = ResManager.getFont("AlarmTitleTextFont",autoResizeRatio);

        setupButton.setFont(textFont);
        closeButton.setFont(textFont);
        clearAllButton.setFont(textFont);
        titleLabel.setFont(titleFont);
        filterLabel.setFont(ResManager.getFont("AlarmFilterTextFont",autoResizeRatio));
        allCheckBox.setFont(ResManager.getFont("AlarmFilterTextFont",autoResizeRatio));
      
        renderer.setFont();

        setupPanel.setFont();
        alarmChecker.setFont();
        LimitAlarmAddWindow.setFont();
        filterComboBox.setFont();
    }

    public void setColor() {
    	setTableColumnWidth();
        renderer.setColor();
        // table.repaint();
        model.fireTableStructureChanged();

        setupPanel.setColor();
        alarmChecker.setColor();
        // panel.setBackground(new Color(10, 50, 95));
        bgColor = ResManager.getColor("Report_TitleBarBGColor");
        panel.setBackground(bgColor);
        filterLabel.setForeground(Color.WHITE);
        allCheckBox.setForeground(Color.WHITE);
        LimitAlarmAddWindow.setColor();
        filterComboBox.setColor();
    }

    private String container_title;
    private String tip_ClearFilter;
    private String tip_clearAll;

    public void setText() {
        String title = ResManager.getText("LimitAlarm.report_frameTitle");
        String tip_title = ResManager.getText("LimitAlarm.report_tipTitle");
        String tip_setup = ResManager.getText("LimitAlarm.report_tipSetup");
        String tip_close = ResManager.getText("LimitAlarm.report_tipClose");
        tip_clearAll = ResManager.getText("LimitAlarm.report_tipClearAll");
        tip_ClearFilter = ResManager.getText("LimitAlarm.report_tipClearFiler");

        setupButton.setText(tip_setup);
        closeButton.setText(tip_close);
        if (allCheckBox.isSelected()) {
            clearAllButton.setText(tip_clearAll);
        } else {
            clearAllButton.setText(tip_ClearFilter);
        }
        titleLabel.setText(tip_title);
        container_title = title;
        if (frame != null) {
            frame.setTitle(container_title);
        }
        model.setText();
        LimitAlarmReport.setText();
        model.fireTableDataChanged();
        setTableColumnWidth();

        setupPanel.setText();
        alarmChecker.setText();
        filterLabel.setText(ResManager.getText("LimitAlarm.report_filter"));
        this.allCheckBox.setText(ResManager.getText("LimitAlarm.report_showall"));
        LimitAlarmAddWindow.setText();
        filterComboBox.setText();
    }

    public void setCommandController(CommandController commandController) {
        super.setCommandController(commandController);
        this.alarmChecker.setCommandController(commandController);
    }

    public void active(String code) {
        this.isActive = true;
        // System.err.println("**test hasUnread="+hasUnread);
        // if (hasUnread) {
        hasUnread = false;
        // if (readedChangeListener != null)
        // readedChangeListener.readed_changed(hasUnread);
        if (readedChangeListener != null) {
            readedChangeListener.readed_changed(hasUnread);
            LimitAlarmReportScreen.getInstance().getDataAccess().setUnread(hasUnread);
        }
        // }
        if (!frame.isShowing()) {
            table.scrollRectToVisible(table.getCellRect(0, 0, true));
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                filterTextField.requestFocusInWindow();
            }
        });
    }

    public void inactive() {
        this.isActive = false;

    }

    public void update(DataStruct dataStruct) {
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_ADD:
            scrollPane.scroll(SwingConstants.VERTICAL, 1);
            break;
        case ScreenAction.KEY_SUBTRANT:
            scrollPane.scroll(SwingConstants.VERTICAL, -1);
            break;
        default:
            break;
        }
    }

    public void filterComboBoxGetFocus() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                filterComboBox.requestFocusInWindow();
            }
        });
    }

    public void addIndexFuture(IndexFutStruct info) {
        String displayCode = info.getHSCode();
        if (displayCode != null) {
            filterItem(displayCode, true);
        }
    }

    public void addStock(String code, boolean isCallByPinYin) {
        filterItem(code, false);
    }

    public void texFieldInsertUpdate(String text) {

    }

    public void textFieldRemoveUpdate(String text) {
        if (text.equals("")) {
            this.allCheckBox.setSelected(true);
            checkBoxAction();
        }
    }

}
