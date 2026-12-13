package com.etnet.ui.portfolio.setup;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.EventObject;
import java.util.List;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.portfoliostruct.PortStockInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel.UpdateType;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfo;
import com.etnet.ui.portfolio.setup.been.AddInfo;
import com.etnet.ui.portfolio.setup.been.SetUpDataAccess;
import com.etnet.ui.translog.Util;

public class PortfolioSetPanel extends ActivePanel {
    SetupPanel setupPanel;
    SetUpDataAccess dataAccess;
    final DecimalFormat intFormat = new DecimalFormat("###,###,###,###,###");

    public PortfolioSetPanel() {
        createGUI();
        setColor();
        setText();
        setFont();
        this.setDataAccess(new SetUpDataAccess());
        model.setTable(table);
    }

    IQLabel codeTextLabel = new IQLabel();
    IQLabel volumeTextLabel = new IQLabel();
    IQLabel priceTextLabel = new IQLabel();
    IQLabel handFeeTextLabel = new IQLabel();
    IQLabel transDateTextLabel = new IQLabel();

    IQTextField codeTextField = new IQTextField();
    IQComboBox buySellComboBox = new IQComboBox();
    IQTextField volumeTextField = new IQTextField();
    IQTextField priceTextField = new IQTextField();
    IQTextField handFeeTextField = new IQTextField();
    IQTextField transDateTextField = new IQTextField();
    double autoResizeRatio=IQController.getInstance().monitorRatio;
    IQButton addButton = new IQButton();
    IQTable table = new IQTable() {
        public void changeSelection(int rowIndex, int columnIndex, boolean toggle, boolean extend) {
            super.changeSelection(rowIndex, columnIndex, toggle, extend);
            if (table.isCellSelected(rowIndex, columnIndex)) {
                table.editCellAt(rowIndex, columnIndex);
            }
        }

        public boolean editCellAt(int row, int column) {
            return this.editCellAt(row, column, null);
        }

        public boolean editCellAt(int row, int column, EventObject e) {
            boolean result = super.editCellAt(row, column, e);
            if (table.isEditing() && table.getEditorComponent() instanceof JTextField) {
                JTextField editor = (JTextField) table.getEditorComponent();
                // Object obj = table.getValueAt(row, column);
                // if (obj != null && obj instanceof Double && (column < 8)
                // && (Double.valueOf(doubleFormat.format((Double) obj)) < 1000000)) {
                // editor.setText(doubleFormat.format((Double) obj));
                // }
                // if (obj != null && obj instanceof Double && (column == 8)
                // && (Double.valueOf(doubleFormat.format((Double) obj)) <= 9999999999.999)) {
                // editor.setText(doubleFormat.format((Double) obj));
                // }
                editor.requestFocusInWindow();
                if (((PortfolioSetTabelModel) table.getModel()).getRealValueAt(row, column) != null) {
                    editor.setText(((PortfolioSetTabelModel) table.getModel()).getRealValueAt(row, column).toString());
                }

                editor.selectAll();
            }
            return result;
        }
    };// 20*13,50,115,74,80,58,74,47,41
    IQScrollPane scrollPane = new IQScrollPane();
    PortfolioSetTabelModel model = new PortfolioSetTabelModel();
    PortfolioSetTabelCellRenderer renderer = new PortfolioSetTabelCellRenderer();

    public void createGUI() {
        double height = 328;
        double width = 681;
        double[][] size = {
                { 5 *autoResizeRatio, 4 *autoResizeRatio, 29 *autoResizeRatio, 54 *autoResizeRatio, 52 *autoResizeRatio, 48 *autoResizeRatio,
                	75 *autoResizeRatio, 33 *autoResizeRatio,81 *autoResizeRatio, 41 *autoResizeRatio, 75 *autoResizeRatio, 55 *autoResizeRatio,
                	75 *autoResizeRatio, 36 *autoResizeRatio, 9 *autoResizeRatio },// +100
                { 5 *autoResizeRatio, 26 *autoResizeRatio, 5 *autoResizeRatio, 286 *autoResizeRatio, 3 *autoResizeRatio, 3 *autoResizeRatio } };
//        double[][] size = {
//                { 5 / width, 4 / width, 29 / width, 54 / width, 52 / width, 48 / width, 80 / width, 33 / width,
//                        81 / width, 41 / width, 80 / width, 55 / width, 80 / width, 36 / width, 9 / width },// +100
//                { 5 / height, 26 / height, 5 / height, 286 / height, 3 / height, 3 / height } };
        this.setLayout(new UnResizableTableLayout(size));
        if (!Parameters.isBOC) {
            this.add(codeTextLabel, "1,1,2,1");
            this.add(codeTextField, "3,1");
            this.add(buySellComboBox, "4,1");
            this.add(volumeTextLabel, "5,1");
            this.add(volumeTextField, "6,1");
            this.add(priceTextLabel, "7,1");
            this.add(priceTextField, "8,1");
            this.add(handFeeTextLabel, "9,1");
            this.add(handFeeTextField, "10,1");
            this.add(transDateTextLabel, "11,1");
            this.add(transDateTextField, "12,1");
            this.add(addButton, "13,1");
            this.add(scrollPane, "2,3,13,3");
        } else {
            this.add(scrollPane, "2,0,13,4");
        }

        addButton.setMargin(new Insets(0, 0, 0, 0));

        codeTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        volumeTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        priceTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        handFeeTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        transDateTextLabel.setHorizontalAlignment(SwingConstants.CENTER);

        scrollPane.getViewport().add(table);
        IQLabel label = new IQLabel();
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, label);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        table.setModel(model);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowHeight((int)(20*autoResizeRatio));
//        table.setRowHeight(20);
        table.setRowSelectionAllowed(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JTableHeader th = table.getTableHeader();
        th.setResizingAllowed(true);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);

        setTableColumnWidth();

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addStock();
            }
        });

        codeTextField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addStock();
            }
        });

        buySellComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                buyOrSell = buySellComboBox.getSelectedIndex();
                if (buyOrSell == 1) {
                    priceTextField.setText("");
                    priceTextField.setEnabled(false);
                    handFeeTextField.setText("");
                    priceTextField.setEnabled(false);
                    handFeeTextField.setEnabled(false);
                } else {
                    priceTextField.setEnabled(true);
                    handFeeTextField.setEnabled(true);
                }
            }
        });

        transDateTextField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                String text = transDateTextField.getText();
                if (text.equals(transFormatStr)) {
                    transDateTextField.setText("");
                    transDateTextField.setForeground(blackColor);
                }
            }

            public void focusLost(FocusEvent e) {
                if (transDateTextField.getText().equals("")) {
                    transDateTextField.setText(transFormatStr);
                    transDateTextField.setForeground(grayColor);
                }
            }

        });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                int column = table.getSelectedColumn();
                if (row < dataAccess.getRowCount() && column == 7) {
                    int option = Util.showYesNoOptionDialog(PortfolioSetPanel.this, confirmDeleteStr);
                    if (option == JOptionPane.YES_OPTION) {
                        StockInfo info = dataAccess.getData(row);
                        dataAccess.removeStock(info);
                        model.fireTableDataChanged();
                    }
                }
            }
        });

        codeTextField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                JTextComponent t = (JTextComponent) e.getSource();
                t.selectAll();
                stopCellEditing();
            }

            public void focusLost(FocusEvent e) {
            }
        });
        buySellComboBox.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                stopCellEditing();
            }

            public void focusLost(FocusEvent e) {
            }
        });
        volumeTextField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                JTextComponent t = (JTextComponent) e.getSource();
                t.selectAll();
                stopCellEditing();
            }

            public void focusLost(FocusEvent e) {
            }
        });
        volumeTextField.addKeyListener(new KeyAdapter() {
            String inputStr = "";
            String trimCommasStr = "";
            String formatCommasStr = "";

            public void keyReleased(KeyEvent e) {
                formatCommasStr = "";
                try {
                    inputStr = volumeTextField.getText().trim();

                    trimCommasStr = trimCommas(inputStr);
                    formatCommasStr = formatStr(trimCommasStr);
                    volumeTextField.setText(formatCommasStr);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        priceTextField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                JTextComponent t = (JTextComponent) e.getSource();
                t.selectAll();
                stopCellEditing();
            }

            public void focusLost(FocusEvent e) {
            }
        });
        priceTextField.addKeyListener(new KeyAdapter() {
            String inputStr = "";
            String trimCommasStr = "";
            String formatCommasStr = "";

            public void keyReleased(KeyEvent e) {
                formatCommasStr = "";
                try {
                    inputStr = priceTextField.getText().trim();

                    trimCommasStr = trimCommas(inputStr);
                    formatCommasStr = formatStr(trimCommasStr);
                    priceTextField.setText(formatCommasStr);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        handFeeTextField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                JTextComponent t = (JTextComponent) e.getSource();
                t.selectAll();
                stopCellEditing();
            }

            public void focusLost(FocusEvent e) {
            }
        });
        handFeeTextField.addKeyListener(new KeyAdapter() {
            String inputStr = "";
            String trimCommasStr = "";
            String formatCommasStr = "";

            public void keyReleased(KeyEvent e) {
                formatCommasStr = "";
                try {
                    inputStr = handFeeTextField.getText().trim();

                    trimCommasStr = trimCommas(inputStr);
                    formatCommasStr = formatStr(trimCommasStr);
                    handFeeTextField.setText(formatCommasStr);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        transDateTextField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                JTextComponent t = (JTextComponent) e.getSource();
                t.selectAll();
                stopCellEditing();
            }

            public void focusLost(FocusEvent e) {
            }
        });
    }

    private void stopCellEditing() {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
    }

    private void cancelCellEditing() {
        if (table.isEditing()) {
            table.getCellEditor().cancelCellEditing();
        }
    }

    public void addStock() {
        String codeStr = codeTextField.getText().trim();
        String volumeStr = trimCommas(volumeTextField.getText().trim());
        String priceStr = trimCommas(priceTextField.getText().trim());
        String handFeeStr = trimCommas(handFeeTextField.getText().trim());
        String transDateStr = transDateTextField.getText().trim();
        AddInfo info = validateAddInfo(codeStr, volumeStr, priceStr, handFeeStr, transDateStr, buyOrSell);
        if (dataAccess.getRowCount() > 49) {
            Util.showMessageDialog(this, maxNumStr);
            return;
        }
        final int oldRowCount = dataAccess.getRowCount();
        if (info != null) {
            int ret = dataAccess.addStock(info);
            if (ret == 1) {
                Util.showMessageDialog(PortfolioSetPanel.this, notAddSecStr);
                codeTextField.requestFocusInWindow();
                return;
            } else if (ret == 2) {
                Util.showMessageDialog(PortfolioSetPanel.this, largerThanHoldStr);
                volumeTextField.requestFocusInWindow();
                return;
            }
            final int newRowCount = dataAccess.getRowCount();
            model.fireTableDataChanged();
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    codeTextField.setText("");
                    volumeTextField.setText("");
                    priceTextField.setText("");
                    handFeeTextField.setText("");
                    transDateTextField.setText(transFormatStr);
                    transDateTextField.setForeground(grayColor);
                    if (newRowCount > oldRowCount) {
                        JScrollBar bar = scrollPane.getVerticalScrollBar();
                        bar.setValue(bar.getMaximum());
                    }
                }
            });
        } else
            return;
    }

    int buyOrSell = 0;

    String notAddSecStr;
    String largerThanHoldStr;
    String confirmDeleteStr;
    String promptStr;

    String validStockStr_HK;
    String validStockStr_SH;
    String validNumStr;
    String validDateStr;
    String secNotExistStr;
    String insertPriceStr;
    String insertVolumeStr;
    String secAlreadExistStr;
    String storeSucStr;
    String storeFailStr;
    String todayDate;
    String maxNumStr;

    String transFormatStr = "DD/MM/YYYY";

    public AddInfo validateAddInfo(String codeStr, String volumeStr, String priceStr, String handFeeStr,
            String transDateStr, int buyOrSell) {
        Long volume = null;
        Double price = null;
        Double handFee = null;

        if (transDateStr.equals(transFormatStr))
            transDateStr = Util.formatDate(System.currentTimeMillis());

        codeStr = Util.codeTrim(codeStr);
        if (Util.validateCode(codeStr)) {
            if (setupPanel.getPortfolioCode() != Util.getPortfolioAShareCode()
                    && StaticDataController.isAShareCode(codeStr)) {
                Util.showMessageDialog(this, validStockStr_HK);
                codeTextField.requestFocus();
                return null;
            } else if (setupPanel.getPortfolioCode() == Util.getPortfolioAShareCode()
                    && !StaticDataController.isAShareCode(codeStr)) {
                Util.showMessageDialog(this, validStockStr_SH);
                codeTextField.requestFocus();
                return null;
            }
            if (!StaticDataController.isValidSecCode(codeStr)) {
                Util.showMessageDialog(this, secNotExistStr);
                codeTextField.requestFocus();
                return null;
            }
        } else {
            if (setupPanel.getPortfolioCode() != Util.getPortfolioAShareCode()) {
                Util.showMessageDialog(this, validStockStr_HK);
                codeTextField.requestFocus();
                return null;
            } else {
                Util.showMessageDialog(this, validStockStr_SH);
                codeTextField.requestFocus();
                return null;
            }
        }

        if (Util.validateLong(volumeStr, true, false, false) < 0) {
            Util.showMessageDialog(this, validNumStr);
            volumeTextField.requestFocusInWindow();
            return null;
        } else if (!volumeStr.equals("")) {
            if (volumeStr.length() < 14) {
                volume = Long.parseLong(volumeStr);
                if (volume >= 10000000000l) {
                    Util.showMessageDialog(this, validNumStr);
                    volumeTextField.requestFocusInWindow();
                    return null;
                }
            } else {
                Util.showMessageDialog(this, validNumStr);
                volumeTextField.requestFocusInWindow();
                return null;
            }
        }

        if (Util.validateDouble(priceStr, true, false, false) < 0) {
            Util.showMessageDialog(this, validNumStr);
            priceTextField.requestFocusInWindow();
            return null;
        } else if (!priceStr.equals("")) {
            if (priceStr.length() < 12) {
                price = Double.parseDouble(priceStr);
                if (price >= 10000000) {
                    Util.showMessageDialog(this, validNumStr);
                    priceTextField.requestFocusInWindow();
                    return null;
                }
            } else {
                Util.showMessageDialog(this, validNumStr);
                priceTextField.requestFocusInWindow();
                return null;
            }
        }

        if (Util.validateDouble(handFeeStr, true, false, false) < 0) {
            Util.showMessageDialog(this, validNumStr);
            handFeeTextField.requestFocusInWindow();
            return null;
        } else if (!handFeeStr.equals("")) {
            if (handFeeStr.length() < 12) {
                handFee = Double.parseDouble(handFeeStr);
                if (handFee >= 10000000) {
                    Util.showMessageDialog(this, validNumStr);
                    handFeeTextField.requestFocusInWindow();
                    return null;
                }
            } else {
                Util.showMessageDialog(this, validNumStr);
                handFeeTextField.requestFocusInWindow();
                return null;
            }
        }

        if (Util.validateDate(transDateStr, true) < 0) {
            Util.showMessageDialog(this, validDateStr);
            transDateTextField.requestFocusInWindow();
            return null;
        }
        if (buyOrSell == 0) {
            if ((price != null && price != 0) && (volume == null || volume == 0)) {
                Util.showMessageDialog(this, insertVolumeStr);
                volumeTextField.requestFocusInWindow();
                return null;
            }
            if ((price == null || price == 0) && volume != null) {
                Util.showMessageDialog(this, insertPriceStr);
                priceTextField.requestFocusInWindow();
                return null;
            }
            if ((handFee != null && handFee != 0)) {
                if (volume == null || volume == 0) {
                    Util.showMessageDialog(this, insertVolumeStr);
                    volumeTextField.requestFocusInWindow();
                    return null;
                }
                if (price == null || price == 0) {
                    Util.showMessageDialog(this, insertPriceStr);
                    priceTextField.requestFocusInWindow();
                    return null;
                }
            }
            if (volume == null || volume == 0) {
                if (dataAccess.getDataMap().containsKey(codeStr) && !Parameters.isBOC) {
                    Util.showMessageDialog(this, secAlreadExistStr);
                    codeTextField.requestFocusInWindow();
                    return null;
                }
            }
        } else {
            if (volume == null || volume == 0) {
                Util.showMessageDialog(this, insertVolumeStr);
                volumeTextField.requestFocusInWindow();
                return null;
            }
        }

        // if (buyOrSell == 0) {
        // if (!Util.validateCode(codeStr)) {
        // Util.showMessageDialog(this, validStockStr);
        // return null;
        // }
        // if (Util.validateLong(volumeStr, true, false, false) < 0) {
        // Util.showMessageDialog(this, validNumStr);
        // return null;
        // } else if (!volumeStr.equals("")) {
        // volume = Long.parseLong(volumeStr);
        // }
        // if (Util.validateDouble(priceStr, true, false, false) < 0) {
        // Util.showMessageDialog(this, validNumStr);
        // return null;
        // } else if (!priceStr.equals("")) {
        // price = Double.parseDouble(priceStr);
        // }
        // if (Util.validateDouble(handFeeStr, true, false, false) < 0) {
        // Util.showMessageDialog(this, validNumStr);
        // return null;
        // } else if (!handFeeStr.equals(""))
        // handFee = Double.parseDouble(handFeeStr);
        // if (Util.validateDate(transDateStr, true) < 0) {
        // Util.showMessageDialog(this, validDateStr);
        // return null;
        // }
        // codeStr = Util.codeTrim(codeStr);
        // if (!StaticDataController.isValidSecCode(codeStr)) {
        // Util.showMessageDialog(this, secNotExistStr);
        // return null;
        // }
        // if ((price == null || price == 0) && volume != null) {
        // Util.showMessageDialog(this, insertPriceStr);
        // return null;
        // } else if (price != null && (volume == null || price == 0)) {
        // Util.showMessageDialog(this, insertVolumeStr);
        // return null;
        // } else if (price == null && volume == null && dataAccess.getDataMap().containsKey(codeStr)) {
        // Util.showMessageDialog(this, secAlreadExistStr);
        // return null;
        // }
        // } else {
        // ;
        // }

        // if (price == null && volume == null && (handFee != null || !transDateStr.equals(""))) {
        // Util.showMessageDialog(this, "");
        // return null;
        // }

        AddInfo info = new AddInfo();
        info.setCode(Util.formatAShareCode(codeStr));
        info.setPrice(price);
        info.setVolume(volume);
        info.setHandFee(handFee);
        info.setTransDate(transDateStr);
        if (buyOrSell == 0)
            info.setBuyOrSell(true);
        else
            info.setBuyOrSell(false);
        return info;
    }

    private void setTableColumnWidth() {
        Util.setColumnWidthbyRatio(table, new int[] { 56, 120, 80, 80, 80, 74, 85, 61 },autoResizeRatio);
//        Util.setColumnWidth(table, new int[] { 53, 131, 80, 80, 80, 74, 99, 41 });
    }

    public static void main(String[] args) {
        Util.testPanel(new PortfolioSetPanel(), 681, 328);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                clearInput();
                changePortfolio(setupPanel.getPortfolioCode());
            } else {
                stopCellEditing();
                dataAccess.clearData();
            }
        }
    }

    public void update(List<PortStockInfo> list) {
        dataAccess.setStockList(list);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableDataChanged();
                cancelCellEditing();
            }
        });
    }

    public void cancel() {
    }

    public void changePortfolio(final int portfolioCode) {
        dataAccess.requestPortfolio(portfolioCode, this);
        model.setPortfolioCode(portfolioCode);
    }

    public void reset() {
    }

    public void clearInput() {
        codeTextField.setText("");
        volumeTextField.setText("");
        priceTextField.setText("");
        handFeeTextField.setText("");
        transDateTextField.setText(transFormatStr);
        transDateTextField.setForeground(grayColor);
        codeTextField.requestFocusInWindow();
        buySellComboBox.setSelectedIndex(0);
        buyOrSell = buySellComboBox.getSelectedIndex();
        priceTextField.setEnabled(true);
        handFeeTextField.setEnabled(true);
    }

    public void save() {
        stopCellEditing();
        if (dataAccess.isDataChanged()) {
            if (dataAccess.getRowCount() > 50) {
                Util.showMessageDialog(this, maxNumStr);
                return;
            }
            int state = dataAccess.checkData();
            if (state == 1) {
                Util.showMessageDialog(this, insertVolumeStr);
                return;
            } else if (state == 2) {
                Util.showMessageDialog(this, insertPriceStr);
                return;
            }
            boolean successedFlag = dataAccess.storeStock(setupPanel.getPortfolioCode(), setupPanel.getScreen());
            if (successedFlag) {
                clearInput();
                Util.showMessageDialog(this, storeSucStr);
                setupPanel.updateScreen(UpdateType.RECORD);
            } else {
                Util.showMessageDialog(this, storeFailStr);
            }
        }
    }

    public SetUpDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SetUpDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
    }

    public SetupPanel getParentPanel() {
        return setupPanel;
    }

    public void setParentPanel(SetupPanel setupPanel) {
        this.setupPanel = setupPanel;
    }

    public void setText() {
        codeTextLabel.setText(ResManager.getText("PortfolioScreen.setup.code"));
        volumeTextLabel.setText(ResManager.getText("PortfolioScreen.setup.shares"));
        priceTextLabel.setText(ResManager.getText("PortfolioScreen.setup.price"));
        handFeeTextLabel.setText(ResManager.getText("PortfolioScreen.setup.HandFee"));
        transDateTextLabel.setText(ResManager.getText("PortfolioScreen.setup.transDate"));
        addButton.setText(ResManager.getText("PortfolioScreen.setup.add"));

        Vector<String> comboBoxList = new Vector<String>();
        comboBoxList.add(ResManager.getText("PortfolioScreen.setup.buy"));
        comboBoxList.add(ResManager.getText("PortfolioScreen.setup.sell"));
        DefaultComboBoxModel comboBoxModel = new DefaultComboBoxModel(comboBoxList);
        buySellComboBox.setModel(comboBoxModel);

        notAddSecStr = ResManager.getText("PortfolioScreen.setup.notAddSec");
        largerThanHoldStr = ResManager.getText("PortfolioScreen.setup.largerThanHold");
        confirmDeleteStr = ResManager.getText("PortfolioScreen.setup.confirmDelete");
        promptStr = ResManager.getText("PortfolioScreen.setup.promptSec");

        validStockStr_HK = ResManager.getText("PortfolioScreen.setup.validHKStock");
        validStockStr_SH = ResManager.getText("PortfolioScreen.setup.validSHStock");
        validNumStr = ResManager.getText("PortfolioScreen.setup.validNum");
        validDateStr = ResManager.getText("PortfolioScreen.setup.validDate");
        secNotExistStr = ResManager.getText("PortfolioScreen.setup.secNotExist");
        insertPriceStr = ResManager.getText("PortfolioScreen.setup.inputPrice");
        insertVolumeStr = ResManager.getText("PortfolioScreen.setup.inputVolume");
        secAlreadExistStr = ResManager.getText("PortfolioScreen.setup.secAlreadExist");
        storeSucStr = ResManager.getText("PortfolioScreen.setup.storeSuc");
        storeFailStr = ResManager.getText("PortfolioScreen.setup.storeFail");
        maxNumStr = ResManager.getText("PortfolioScreen.setup.maxNum");
        model.setText();

        model.fireTableRowsUpdated(-1, -1);
        setTableColumnWidth();
    }

    Color grayColor;
    Color blackColor;

    public void setColor() {
        // Color bgColor = ResManager.getColor("PortfolioSetPanelBGColor");
        Color bgColor = new Color(234, 234, 234);
        Color buttonColor = new Color(231, 231, 214);
        // Color comboBoxColor = ResManager.getColor("Background_colour");
        Color comboBoxColor = new Color(255, 255, 255);
        // blackColor = ResManager.getColor("Text");
        blackColor = new Color(0, 0, 0);

        // grayColor = ResManager.getColor("PortfolioScreen.setup.textGray");
        grayColor = new Color(204, 204, 204);

        this.setBackground(bgColor);
        addButton.setBackground(buttonColor);
        buySellComboBox.setBackground(comboBoxColor);

        codeTextLabel.setForeground(blackColor);
        codeTextField.setForeground(blackColor);
        buySellComboBox.setForeground(blackColor);
        volumeTextLabel.setForeground(blackColor);
        volumeTextField.setForeground(blackColor);
        priceTextLabel.setForeground(blackColor);
        priceTextField.setForeground(blackColor);
        handFeeTextLabel.setForeground(blackColor);
        handFeeTextField.setForeground(blackColor);
        transDateTextLabel.setForeground(blackColor);
        transDateTextField.setForeground(grayColor);
        addButton.setForeground(blackColor);
        renderer.setColor();
    }

    public void setFont() {
        Font comboBoxFont = ResManager.getFont("PortfolioScreen.setup.tableTextFont",autoResizeRatio);
        Font labelFont = ResManager.getFont("PortfolioScreen.setup.tableTextFont",autoResizeRatio);

        codeTextLabel.setFont(labelFont);
        codeTextField.setFont(labelFont);
        buySellComboBox.setFont(comboBoxFont);
        volumeTextLabel.setFont(labelFont);
        volumeTextField.setFont(labelFont);
        priceTextLabel.setFont(labelFont);
        priceTextField.setFont(labelFont);
        handFeeTextLabel.setFont(labelFont);
        handFeeTextField.setFont(labelFont);
        transDateTextLabel.setFont(labelFont);
        transDateTextField.setFont(labelFont);
        addButton.setFont(labelFont);

        renderer.setFont();
    }

    public String trimCommas(String inStr) {
        String value = inStr;
        if (inStr != null && !inStr.equals("")) {
            int length = inStr.length();
            StringBuffer strTemp = new StringBuffer();
            int index = inStr.indexOf(",");
            if (index != -1) {
                strTemp.append(inStr.substring(0, index)).append(inStr.substring(index + 1, length));
                inStr = trimCommas(strTemp.toString());
            }
            value = inStr;
        }
        return value;
    }

    public String formatStr(String str) {
        String dotSubStr1 = "";
        String dotSubStr2 = "";
        String formatCommasStr = "";
        if (str != null && !str.equals("")) {
            int dotIndex = str.indexOf(".");
            int dotlastIndex = str.lastIndexOf(".");

            if (dotIndex == -1) {
                dotSubStr1 = str;
            } else if (dotlastIndex == dotIndex) {
                dotSubStr1 = str.substring(0, dotIndex);
                dotSubStr2 = str.substring(dotIndex, str.length());
            } else {
                return str;
            }

            char[] source = dotSubStr1.toCharArray();
            for (int i = 0; i < source.length; i++) {
                if (!Character.isDigit(source[i])) {
                    return str;
                }
            }
            formatCommasStr = intFormat.format(Integer.parseInt(dotSubStr1)) + dotSubStr2;
        }
        return formatCommasStr;
    }
}
