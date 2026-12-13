package com.etnet.ui.limitalarm.setup;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.EventObject;
import java.util.List;

import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQCheckBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.limitalarm.LimitAlarmComboBoxDecorate;
import com.etnet.ui.limitalarm.LimitAlarmComboBoxUpdate;
import com.etnet.ui.limitalarm.LimitChangeFireListener;
import com.etnet.ui.limitalarm.report.LimitAlarmReportScreen;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmConfig;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmSetupDataAccess;
import com.etnet.ui.translog.Util;

public class LimitAlarmSetupPanel extends JPanel implements LimitAlarmComboBoxUpdate {
    static double width = 940;
    static double height = 630;
    static double topHeight = 40;
    static double midHeight = 520;
    static double bottomHeight = 70;

    LimitAlarmSetupDataAccess dataAccess;

    JPanel topPanel = new JPanel();
    IQLabel titleLabel = new IQLabel();
    IQLabel autoPopupTextLabel = new IQLabel();
    IQLabel soundAlertTextLabel = new IQLabel();
    IQCheckBox autoPopupCheckBox = new IQCheckBox();
    IQCheckBox soundAlertCheckBox = new IQCheckBox();
    double autoResizeRatio = IQController.getInstance().monitorRatio;

    // middle scrollPanel part
    IQScrollPane scrollPane = new IQScrollPane();
    private LimitChangeFireListener changeListner = new LimitChangeFireListener();

    public LimitChangeFireListener getChangeListner() {
        return changeListner;
    }

    IQTable table = new IQTable() {
        // final DecimalFormat doubleFormat = new DecimalFormat("#.###");
        public void changeSelection(int rowIndex, int columnIndex, boolean toggle, boolean extend) {
            super.changeSelection(rowIndex, columnIndex, toggle, extend);
            if (table.isCellSelected(rowIndex, columnIndex)) {
                table.editCellAt(rowIndex, columnIndex);
            }
        }

        public boolean editCellAt(int row, int column) {
            return this.editCellAt(row, column, null);
        }

        @Override
        public TableCellEditor getCellEditor(int row, int column) {
            if (column == 0 && editor != null)
                return editor;
            return super.getCellEditor(row, column);
        }

        // below method has duplicated called to LASetupTableModel's setValueAt(..) function,
        // so it has save to call for setValuePropertie(), but still keep requestFocus() and selectAll().
        public boolean editCellAt(int row, int column, EventObject e) {
            boolean result = super.editCellAt(row, column, e);

            if (table.isEditing()) {
                Component editor = table.getEditorComponent();
                JTextField jtextEditor = null;

                if (editor instanceof JTextField) {
                    jtextEditor = (JTextField) editor;
                } else if (editor instanceof JComboBox) {
                    jtextEditor = (JTextField) limitSetupComboBoxDecorate.getTextField();
                }

                if (!jtextEditor.requestFocusInWindow()) {
                    jtextEditor.requestFocus();
                }
                jtextEditor.selectAll();
            }
            return result;
        }

    };

    LimitAlarmSetupTabelModel model = new LimitAlarmSetupTabelModel(this);
    LimitAlarmSetupTabelCellRenderer renderer = new LimitAlarmSetupTabelCellRenderer();
    LimitAlarmComboBoxDecorate limitSetupComboBoxDecorate = new LimitAlarmComboBoxDecorate(this);
    private DefaultCellEditor editor;

    JPanel bottomPanel = new JPanel();
    IQButton okButton = new IQButton();
    IQButton cancelButton = new IQButton();

    private JDialog dialog;
    private static LimitAlarmSetupPanel setupPanel;

    public static LimitAlarmSetupPanel getInstance() {
        if (setupPanel == null) {
            setupPanel = new LimitAlarmSetupPanel();
        }
        return setupPanel;
    }

    private LimitAlarmSetupPanel() {
        createGUI();
        model.setTable(table);
    }

    public void createGUI() {
        double[][] size = { { UnResizableTableLayout.FILL },
                { topHeight *autoResizeRatio, midHeight *autoResizeRatio, bottomHeight *autoResizeRatio } };
//        double[][] size = { { UnResizableTableLayout.FILL },
//                { topHeight / height, midHeight / height, bottomHeight / height } };
        this.setLayout(new UnResizableTableLayout(size));

        createTopPanel();
        createBottomPanel();

        this.add(topPanel, "0,0");
        this.add(scrollPane, "0,1");
        this.add(bottomPanel, "0,2");

        scrollPane.getViewport().add(table);
        // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        IQLabel cornerLabel = new IQLabel();
        cornerLabel.setOpaque(true);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, cornerLabel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        table.setModel(model);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowHeight((int)(20*autoResizeRatio));
        table.setRowSelectionAllowed(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = table.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);

        setTableColumnWidth();

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                int column = table.getSelectedColumn();
                if (row < dataAccess.getRowCount() && column == 12) {
                    LimitAlarmConfig.CodeConfig info = dataAccess.getViewRowValue(row);
                    if (info != null && info.getCode() != null) {
                        String confirm_del = ResManager.getText("LimitAlarm.setup_tableCfmMsgDel");
                        String confirm_dialog_title = ResManager.getText("LimitAlarm.setup_tableCfmTitle");
                        // int option = JOptionPane.showConfirmDialog(table.getParent(), confirm_del,
                        // confirm_dialog_title, JOptionPane.YES_NO_OPTION);
                        /** Modified by chris, using IQOptionPane instead of JOptionPane */
                        int option = Util.showYesNoOptionDialog(table.getParent(), confirm_del);
                        if (option == JOptionPane.YES_OPTION) {
                            dataAccess.removeCodeConfig(info);
                            model.fireTableDataChanged();
                        }
                    }
                }
            }
        });

        editor = new DefaultCellEditor(this.limitSetupComboBoxDecorate.getComboBox()) {
            private static final long serialVersionUID = 1L;

            {
                limitSetupComboBoxDecorate.getComboBox().removeActionListener(delegate);
                final DefaultCellEditor thisCellEditor = this;
                delegate = new EditorDelegate() {
                    private static final long serialVersionUID = 1L;

                    public void setValue(Object value) {
                        limitSetupComboBoxDecorate.getTextField().setText(value == null ? "" : value.toString());
                    }

                    public Object getCellEditorValue() {
                        return limitSetupComboBoxDecorate.getTextField().getText();
                    }

                    public boolean shouldSelectCell(EventObject anEvent) {
                        if (anEvent instanceof MouseEvent) {
                            MouseEvent e = (MouseEvent) anEvent;
                            return e.getID() != MouseEvent.MOUSE_DRAGGED;
                        }
                        return true;
                    }

                    public boolean stopCellEditing() {
                        if (limitSetupComboBoxDecorate.getComboBox().isEditable()) {
                            // Commit edited value.
                            limitSetupComboBoxDecorate.getComboBox().actionPerformed(
                                                                                     new ActionEvent(thisCellEditor, 0,
                                                                                             ""));
                        }
                        return super.stopCellEditing();
                    }
                };
            }

            public boolean stopCellEditing() {
                if (limitSetupComboBoxDecorate.isPinYinSearchVisiable()) {
                    return false;
                }
                return super.stopCellEditing();
            }
        };

        limitSetupComboBoxDecorate.setClearTextField(false);
        limitSetupComboBoxDecorate.setNeedAjustPinYinSearchShowLocation(true);
    }

    private void createTopPanel() {
        double[][] Panelsize = {
                { 10 *autoResizeRatio, 130 *autoResizeRatio, 80 *autoResizeRatio, 370 *autoResizeRatio, 20 *autoResizeRatio, 80 *autoResizeRatio, 20 *autoResizeRatio, 80 *autoResizeRatio,
                        50 *autoResizeRatio }, { 10 *autoResizeRatio, 20 *autoResizeRatio, 10 *autoResizeRatio } };
//        double[][] Panelsize = {
//                { 10 / width, 130 / width, 80 / width, 370 / width, 20 / width, 80 / width, 20 / width, 80 / width,
//                        50 / width }, { 10 / topHeight, 20 / topHeight, 10 / topHeight } };

        topPanel.setLayout(new UnResizableTableLayout(Panelsize));
        topPanel.add(titleLabel, "1,1");
        topPanel.add(autoPopupCheckBox, "4,1");
        topPanel.add(autoPopupTextLabel, "5,1");
        topPanel.add(soundAlertCheckBox, "6,1");
        topPanel.add(soundAlertTextLabel, "7,1");
        topPanel.setBackground(new Color(10, 50, 95));

        titleLabel.setForeground(Color.WHITE);
        autoPopupTextLabel.setForeground(Color.WHITE);
        soundAlertTextLabel.setForeground(Color.WHITE);

        autoPopupCheckBox.setOpaque(false);
        soundAlertCheckBox.setOpaque(false);
    

        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        autoPopupTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        soundAlertTextLabel.setHorizontalAlignment(SwingConstants.LEFT);

        autoPopupCheckBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                dataAccess.setPopup(autoPopupCheckBox.isSelected());
            }
        });
        soundAlertCheckBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                dataAccess.setSound(soundAlertCheckBox.isSelected());
            }
        });
    }

    private void createBottomPanel() {
        double[][] bottomSize = new double[][] { { 365 *autoResizeRatio, 100 *autoResizeRatio, 10 *autoResizeRatio, 100 *autoResizeRatio, 365 *autoResizeRatio },
                { 10 *autoResizeRatio, 30 *autoResizeRatio, 10 *autoResizeRatio } };
//        double[][] bottomSize = new double[][] { { 365 / width, 100 / width, 10 / width, 100 / width, 365 / width },
//                { 10 / bottomHeight, 30 / bottomHeight, 10 / bottomHeight } };
        bottomPanel.setLayout(new UnResizableTableLayout(bottomSize));
        bottomPanel.add(okButton, "1, 1");
        bottomPanel.add(cancelButton, "3, 1");

        okButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (table.isEditing()) {
                    table.getCellEditor().stopCellEditing();
                    if (model.isWarnedWhenLastEdit()) {
                        return;
                    }
                }
                if (dataAccess.storeConfig()) {
                    LimitAlarmSetupPanel.this.setActive(false);
                    LimitAlarmReportScreen.getInstance().filterComboBoxGetFocus();
                    changeListner.fireChange(null);
                } else {
                    Util.showMessageDialog(dialog, ResManager.getText("LimitAlarm.setup_saveFailed"));
                }
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cancelData();
            }
        });
    }

    public void setDialog(final JDialog dialog) {
        this.dialog = dialog;
        this.limitSetupComboBoxDecorate.setDialog(dialog);
        if (dialog != null) {
            dialog.setSize((int) (width*autoResizeRatio), (int) (640*autoResizeRatio)); // don't use hard-coded unknown values: 4 and 30
            Dimension d = Toolkit.getDefaultToolkit().getScreenSize();
            // disply Setup Popup Dialog display in Whole screen's middle
//            dialog.setLocation((int) ((d.getWidth() - width) / 2), (int) ((d.getHeight() - height) / 2));
         double x =(d.getWidth()-width*autoResizeRatio)/2;
         double y =(d.getHeight()-640*autoResizeRatio)/2;
         if (x<0) {
        	 x=0;
         }
         if (y<0){
        	 y=0;        	 
         }
            dialog.setLocation((int)x, (int)y);
            
            dialog.setResizable(false);
            dialog.setContentPane(setupPanel);
            dialog.setModal(true);
            dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            dialog.setTitle(container_title);
            dialog.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    if (table.getCellEditor() != null) {
                        table.getCellEditor().stopCellEditing();
                    }
                    if (dataAccess.isHaveDataChange()) {
                        int option = Util.showYesNoOptionDialog(dialog, ResManager
                                .getText("LimitAlarm.setup_cancelTip"));
                        if (option == JOptionPane.OK_OPTION) {
                            cancelData();
                        }
                    } else {
                        cancelData();
                    }
                }
            });
        }
    }

    public int getScrollBarBottomY() {
        return Util.getJLayeredPaneLocation(scrollPane).height + scrollPane.getSize().height;
    }

    private void cancelData() {
        model.fireTableDataChanged();
        if (table.isEditing()) {
            table.getCellEditor().cancelCellEditing();
        }
        LimitAlarmSetupPanel.this.setActive(false);
        dataAccess.setLimitAlarmCodeConfig(dataAccess.getOrigConfig().getConfigList());
    }

    private void refreshView() {
        model.fireTableDataChanged();
        autoPopupCheckBox.setSelected(dataAccess.isPopup());
        soundAlertCheckBox.setSelected(dataAccess.isSound());
    }

    private void setTableColumnWidth() {
        // Production 7.4.3 layout cd nam bit ask chg vol lstQ &cp
        // Util.setColumnWidth(table, new int[] { 68, 127, 60, 60, 70, 75, 75, 75, 95, 35 });

        // Table width is 940 and height is 530 in IQ7.5
        // Util.setColumnWidth(table, new int[] { 45, 140, 75, 75, 75, 75, 75, 75, 105 });
        // Util.setColumnWidth(table, new int[] { 73, 177, 70, 70, 80, 80, 85, 80, 90, 80, 80, 85, 35 });
        // Util.setColumnWidth(table, new int[] { 72, 164, 70, 70, 80, 80, 85, 80, 90, 79, 79, 102, 35 }); //total: 1086

        // Chinese version OK version
        // Util.setColumnWidth(table, new int[] { 72, 164, 70, 70, 72, 72, 85, 102, 79, 79, 88, 98, 35 }); //1086

        // Both Chinese & English verson
        // Util.setColumnWidth(table, new int[] { 74, 169, 60, 60, 68, 68, 85, 102, 96, 96, 75, 98, 35 }); //1086
        Util.setColumnWidthbyRatio(table, new int[] { 79, 180, 60, 60, 68, 68, 81, 90, 100, 100, 79, 98, 35 },autoResizeRatio); // 1086
//        Util.setColumnWidth(table, new int[] { 74, 160, 60, 60, 68, 68, 85, 102, 96, 96, 75, 98, 35 }); // 1086

        // test
        // table.setBaseColWidth(Util.getColumnWidth(table));

    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
        if (isActive) {
            if (table.isEditing()) {
                table.getCellEditor().cancelCellEditing();
            }
            table.scrollRectToVisible(table.getCellRect(0, 0, true));
            this.refreshView();
            dialog.setVisible(isActive);
        } else {
            dialog.dispose();
        }
    }

    public LimitAlarmConfig.CodeConfig getPopupConfig(String code) {
        List<LimitAlarmConfig.CodeConfig> configList = dataAccess.getViewConfigList();
        for (int i = 0; i < configList.size(); i++) {
            if (code.equals(configList.get(i).getCode())) {
                return configList.get(i);
            }
        }

        // return new LimitAlarmConfig.CodeConfig();
        return (configList.size() < LimitAlarmSetupTabelModel.MAX_ROW) ? (new LimitAlarmConfig.CodeConfig()) : null;
    }

    public boolean storeConfig(LimitAlarmConfig.CodeConfig config) {
        if (config == null) {
            return false;
        }
        boolean isContain = false;
        List<LimitAlarmConfig.CodeConfig> configList = dataAccess.getViewConfigList();
        for (int i = 0; i < configList.size(); i++) {
            if (configList.get(i).getCode() != null && configList.get(i).getCode().equals(config.getCode())) {
                isContain = true;
                break;
            }
        }
        if (!isContain) {
            configList.add(config);
        }
        return dataAccess.storeConfig();
    }

    public LimitAlarmSetupDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(LimitAlarmSetupDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
        autoPopupCheckBox.setSelected(dataAccess.isPopup());
        soundAlertCheckBox.setSelected(dataAccess.isSound());
    }

    public void setFont() {
        Font textFont = ResManager.getFont("AlarmTextFont",autoResizeRatio);
        Font titleFont = ResManager.getFont("AlarmTitleTextFont",autoResizeRatio);

        autoPopupTextLabel.setFont(textFont);
        soundAlertTextLabel.setFont(textFont);
        okButton.setFont(textFont);
        cancelButton.setFont(textFont);
        titleLabel.setFont(titleFont);
        renderer.setFont();
        limitSetupComboBoxDecorate.setFont();
        limitSetupComboBoxDecorate.getComboBox().setFont(ResManager.getFont("PinYinSrhFont",autoResizeRatio));
        limitSetupComboBoxDecorate.getTextField().setFont(ResManager.getFont("AlarmTableValueFont",autoResizeRatio));
    }

    public void setColor() {
        renderer.setColor();
        limitSetupComboBoxDecorate.setColor();
        table.repaint();
    }

    private String container_title;

    public void setText() {
        String tip_title = ResManager.getText("LimitAlarm.setup_tipTitle");
        String tip_popup = ResManager.getText("LimitAlarm.setup_tipPopup");
        String tip_sound = ResManager.getText("LimitAlarm.setup_tipSound");
        String tip_OK = ResManager.getText("LimitAlarm.setup_tipOK");
        String tip_cancel = ResManager.getText("LimitAlarm.setup_tipCancel");

        titleLabel.setText(tip_title);
        autoPopupTextLabel.setText(tip_popup);
        soundAlertTextLabel.setText(tip_sound);
        okButton.setText(tip_OK);
        cancelButton.setText(tip_cancel);
        container_title = ResManager.getText("LimitAlarm.setup_frameTitle");
        if (dialog != null) {
            dialog.setTitle(container_title);
        }
        ResManager.getText("LimitAlarm.setup_warnConfigFull");
        ResManager.getText("LimitAlarm.setup_warnConfigAlreadyExisted");
        model.setText();
        model.fireTableDataChanged();
        model.fireTableRowsUpdated(-1, -1);
        setTableColumnWidth();
        renderer.setText();
        limitSetupComboBoxDecorate.setText();
    }

    public void addStock(String code, boolean isCallByPinYin) {
        if (isCallByPinYin) {
            fireTableSetValue(code, true);
        } else {
            fireTableSetValue(code, false);
            this.editor.stopCellEditing();
        }
    }

    private void fireTableSetValue(String code, boolean isVal) {
        this.limitSetupComboBoxDecorate.getTextField().setText(code);
        this.limitSetupComboBoxDecorate.getTextField().selectAll();
        if (isVal) {
            this.model.setValueAt(code, this.table.getEditingRow(), this.table.getEditingColumn());
        }
    }

    public void addIndexFuture(IndexFutStruct info) {
        fireTableSetValue(info.getHSCode(), true);
    }

    public void texFieldInsertUpdate(String text) {
        // TODO Auto-generated method stub

    }

    public void textFieldRemoveUpdate(String text) {
        // TODO Auto-generated method stub

    }

    public void fireExistHandler() {
        if (this.table.getEditingRow() > -1) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    limitSetupComboBoxDecorate.getTextField().setText("");
                    editor.stopCellEditing();
                }
            });
        }
    }

}
