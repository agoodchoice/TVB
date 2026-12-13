package com.etnet.ui.chart.tvchart;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;
import java.util.EventObject;
import java.util.Map;

import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableColumnModel;

import com.etnet.client.IQController;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.comm.AbstractUpdateScreen;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;
import com.etnet.ui.util.PinYinSearchHelper;

public class TVPortfolioPanel extends IQPanel implements ITVBSave {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private AbstractUpdateScreen updateScreen;
    private IQTable table;
    private TVFutrueIndexComboBox comboBox;
    private DefaultCellEditor editor;
    private IQScrollPane scrollPane;
    private TVPortfolioTableRenderer renderer;
    private TVPortfolioTableModel model;
    private TVPortfolioDataAccess dataAccess;
    private long panelType;
    private Map<String, Object> needSaveParameterMap;
    private PinYinSearchHelper pinYinSearchHelper;
    public static final String porfolioType = "portfolioType";
    double autoResizeRatio = IQController.monitorRatio;

    public TVPortfolioPanel(long panelType) {
        this.panelType = panelType;
        initHeaderUpdateScreen();
        creatGUI();
    }

    public TVPortfolioPanel(Screen screen, long panelType) {
        super.screen = screen;
        this.panelType = panelType;
        initHeaderUpdateScreen();
        creatGUI();
    }

    private void creatGUI() {
        initTable();
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(this.scrollPane, "0,0");
    }

    private void initTable() {
        comboBox = new TVFutrueIndexComboBox(Util.getChartFutureAndIndexFullNameList()); // PY-search AAA
        comboBox.setPopupWidth(575, 3);
        comboBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (e.getModifiers() != ActionEvent.MOUSE_EVENT_MASK) {
                    return;
                }
                changeCode();
            }
        });
        comboBox.addItemListener(new ItemListener() {
            private boolean isUserAction;

            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    if (!isUserAction) {
                        isUserAction = !isUserAction;
                        return;
                    }
                    changeCode();
                }
            }
        });
        comboBox.getTextField().addKeyListener(new KeyListener() {
            public void keyPressed(KeyEvent e) {
                final int row = table.getEditingRow();
                if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && !pinYinSearchHelper.isPinYinSearchVisible()) {
                    if (row > -1) {
                        pinYinSearchHelper.setCanShowPinYinSearch(false);
                        TVBPortfolioDataInfo dataInfo = dataAccess.getDataInfoAccordingToRowIndex(row);
                        if (dataInfo != null && dataInfo.getCode() != null) {
                            if (dataAccess.saveCodeToServer(row, null)) {
                                dataAccess.removeCode(row);
                                stopTableCellEditing();
                                model.fireTableRowsUpdated(row, row);
                                SwingUtilities.invokeLater(new Runnable() {
                                    public void run() {
                                        table.editCellAt(row, 0);
                                    }
                                });
                            }
                        }
                        pinYinSearchHelper.setCanShowPinYinSearch(true);
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    goToPrevRow(row);
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    goToNextRow(row);
                }
            }

            public void keyReleased(KeyEvent e) {
            }

            public void keyTyped(KeyEvent e) {
            }
        });

        comboBox.getTextField().addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final int row = table.getEditingRow();
                String code = comboBox.getTextField().getText().trim();
                if (!StaticDataController.isAShareCode(code)) {
                    code = Util.codeTrim(code);
                }
                if (!pinYinSearchHelper.isPinYinSearchVisible()
                        && (IndexFutureUtil.containDisplayCodeOrRealCode(code) || StaticDataController
                                .isValidSecCode(code))) {
                    editor.stopCellEditing();
                    goToNextRow(row);
                } else if ("".equals(code)) {
                    goToNextRow(row);
                } else {// if code is invalidate code, warning and roll back.
                    table.editCellAt(row, 0);
                }
            }
        });

        table = new IQTable() {
            private static final long serialVersionUID = 1L;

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
                        jtextEditor = (JTextField) comboBox.getTextField();
                    }

                    if (!jtextEditor.requestFocusInWindow()) {
                        jtextEditor.requestFocus();
                    }
                    final JTextField tempTextField = jtextEditor;
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            tempTextField.selectAll();
                        }
                    });
                }
                return result;
            }

        };
        editor = new DefaultCellEditor(this.comboBox) {
            private static final long serialVersionUID = 1L;

            {
                comboBox.removeActionListener(delegate);
                final DefaultCellEditor thisCellEditor = this;
                delegate = new EditorDelegate() {
                    private static final long serialVersionUID = 1L;

                    public void setValue(Object value) {
                        Font codeFont = ResManager.getFont("TVBPortfolioTableValueFont");
                        Font newFont = new Font("PMingLiU", codeFont.getStyle(), (int) (codeFont.getSize() * table
                                .getRatio()));
                        comboBox.setFont(ResManager.getFont("PinYinSrhFont",autoResizeRatio));
                        comboBox.getTextField().setFont(newFont);
                        if (value != null) {
                            String code = value.toString();
                            int index = code.indexOf(".");
                            if (index != -1) {
                                code = code.substring(0, index);
                            }
                            comboBox.getTextField().setText(code);
                        } else {
                            comboBox.getTextField().setText("");
                        }
                    }

                    public Object getCellEditorValue() {
                        return comboBox.getTextField().getText();
                    }

                    public boolean shouldSelectCell(EventObject anEvent) {
                        if (anEvent instanceof MouseEvent) {
                            MouseEvent e = (MouseEvent) anEvent;
                            return e.getID() != MouseEvent.MOUSE_DRAGGED;
                        }
                        return true;
                    }

                    public boolean stopCellEditing() {
                        if (comboBox.isEditable()) {
                            // Commit edited value.
                            comboBox.actionPerformed(new ActionEvent(thisCellEditor, 0, ""));
                        }
                        return super.stopCellEditing();
                    }
                };
            }

            public boolean stopCellEditing() {
                if (pinYinSearchHelper.isPinYinSearchVisible()) {
                    return false;
                }
                return super.stopCellEditing();
            }
        };
        scrollPane = new IQScrollPane();
        scrollPane.getViewport().add(table);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        dataAccess = new TVPortfolioDataAccess(this.updateScreen, this.panelType);

        model = new TVPortfolioTableModel();
        model.setDataAccess(dataAccess);
        dataAccess.setModel(model);
        model.setTable(table);
        table.setModel(model);
        renderer = new TVPortfolioTableRenderer();
        renderer.setDataAccess(dataAccess);
        table.setDefaultRenderer(Object.class, renderer);
        table.setBaseHeaderHeight(50);
        table.setRowSelectionAllowed(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setShowRowNumInScreen(model.getRowCount());
        comboBox.setNotFilterList(Arrays.asList(new String[] { "*" }));

        JTableHeader th = table.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);

        setTableColumnWidth();

        //pinYinSearchHelper = PinYinSearchHelper.newInstance().initChartPinYinSearch(screen, this.comboBox, (int)(478*autoResizeRatio), (int)(250*autoResizeRatio));
        pinYinSearchHelper = PinYinSearchHelper.newInstance().initChartPinYinSearch(screen, this.comboBox, (int)(508*autoResizeRatio), (int)(250*autoResizeRatio),
        		this.screen.isTV3_Mode());
        pinYinSearchHelper.setClearTextField(false);
        pinYinSearchHelper.addPinYinSearchListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                final int row = table.getEditingRow();
                Object newObj = evt.getNewValue();
                if (newObj instanceof String) {
                    addStock(newObj.toString(), true);
                } else if (newObj instanceof IndexFutStruct) {
                    addIndexFuture((IndexFutStruct) newObj);
                }
                goToNextRow(row);
            }
        });
    }

    private void goToNextRow(final int row) {
        if (row < table.getRowCount()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    int tempRow = row + 1 >= table.getRowCount() ? 0 : row + 1;
                    table.editCellAt(tempRow, 0);
                }
            });
        }
    }

    private void changeCode() {
        String fullName = (String) comboBox.getSelectedItem();
        if ((fullName == null) || (fullName.trim().equalsIgnoreCase(""))) {
            return;
        }
        IndexFutStruct istruct = IndexFutureUtil.fullName2FuStruct(fullName);
        if (istruct == null)
            return;
        addIndexFuture(istruct);
        comboBox.setSelectedItem("");
        goToNextRow(table.getEditingRow());
    }

    private void goToPrevRow(final int row) {
        if (row > -1) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    int tempRow = row - 1 < 0 ? table.getRowCount() - 1 : row - 1;
                    table.editCellAt(tempRow, 0);
                }
            });
        }
    }

    private void setTableColumnWidth() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                // Util.setColumnWidth(table, new int[] { 130, 290, 160, 160, 120 }); // 1086
                Util.setColumnWidth(table, new int[] { 90, 444, 106, 104, 120 }); // 1086
            }
        });
    }

    private void initHeaderUpdateScreen() {
        updateScreen = new AbstractUpdateScreen() {
            private static final long serialVersionUID = 1L;

            @Override
            public void update(DataStruct obj) {
                TVPortfolioPanel.this.update(obj);
            }
        };
        updateScreen.setCommandController(CommandController.getInstance());
    }

    protected synchronized void update(DataStruct obj) {
        if (this.dataAccess != null) {
            this.dataAccess.update(obj);
            this.model.fireTableDataChanged();
        }
    }

    @Override
    public void clearData() {
        this.dataAccess.clearData();
        this.model.fireTableDataChanged();
    }

    public void stopTableCellEditing() {
        if (this.table.getEditingRow() > -1) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    comboBox.getTextField().setText("");
                    editor.stopCellEditing();
                }
            });
        }
    }

    @Override
    public void active() {
        dataAccess.getDataFromServer();
        final int row = dataAccess.getFirstNullRow();
        if (row != -1) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    table.editCellAt(row, 0);
                }
            });
        }
    }

    @Override
    public void inactive() {
        pinYinSearchHelper.setCodeSearchVisible(false);
        this.editor.stopCellEditing();
        dataAccess.inactive();
        this.clearData();
    }

    public void addIndexFuture(IndexFutStruct info) {
        fireTableUpdateRightNow(info.getHSCode(), true);
    }

    public void addStock(String code, boolean isCallByPinYin) {
        fireTableUpdateRightNow(code, isCallByPinYin);
        if (!isCallByPinYin) {
            this.editor.stopCellEditing();
        }
    }

    private void fireTableUpdateRightNow(String code, boolean isCallByPinYin) {
        String displayCode = IndexFutureUtil.realCode2DisplayCode(code);
        if (displayCode != null) {
            code = displayCode;
        }
        this.comboBox.getTextField().setText(code);
        this.comboBox.getTextField().selectAll();
        if (isCallByPinYin) {
            this.model.setValueAt(code, this.table.getEditingRow(), this.table.getEditingColumn());
        }
    }

    public void texFieldInsertUpdate(String text) {
    }

    public void textFieldRemoveUpdate(String text) {
    }

    public void setText() {
        model.setText();
        TableColumnModel columnModel = table.getColumnModel();
        int count = columnModel.getColumnCount();
        for (int i = 0; i < count; i++) {
            columnModel.getColumn(i).setHeaderValue(model.getColumnName(i));
        }
        comboBox.refreshComboBoxData(Util.getChartFutureAndIndexFullNameList(), this.pinYinSearchHelper);
        table.getTableHeader().repaint();
    }

    public void setFont() {
        if (table.getCellEditor() != null) {
            table.getCellEditor().stopCellEditing();
        }
        renderer.setFont();
    }

    public void setColor() {
        this.renderer.setColor();
        table.getTableHeader().repaint();
        this.model.fireTableDataChanged();
    }

    public void setNeedSaveParameterMap(Map<String, Object> map) {
        this.needSaveParameterMap = map;
        this.needSaveParameterMap.put(porfolioType, this.panelType);
    }

    public void destory() {
        comboBox.destory();
        this.dataAccess.deleteCodeFile();
        this.dataAccess = null;
    }

}
