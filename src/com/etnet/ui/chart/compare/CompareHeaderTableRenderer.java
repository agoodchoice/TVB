package com.etnet.ui.chart.compare;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.compare.bean.CompareSetupInfo;
import com.etnet.ui.componets.IQImageLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.translog.Util;

class CompareTableCellRenderer extends DefaultTableCellRenderer {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private Font numberFont;
    private Font wordFont;
    private CompareHeaderDataHandler handler;
    public static Color bgColor;
    private JPanel headercellPanel;
    private JLabel showLabel;
    private JRadioButton priceRadioButton;
    private JRadioButton percentRadioButton;
    private double[] columnRatio = { 0.3, 0.42, 0.28, TableLayout.FILL };
    private Color inputCellBgColor;
    private IQLabel inputCellLabel;
    private IQLabel aSharePrefixLabel;
    private IQLabel highlightLabel;
    private Color fgColor = Color.black;
    private Color borderColor;
    private IQCompareHeaderPanel compareHeaderPanel;
    private Color dimTextColor;
    private Color dimBgColor;
    double autoResizeRatio = IQController.monitorRatio;
    ImageIcon image1 = new ImageIcon();
 
    public static double[][] INPUT_LAYOUT_RATIO = new double[][] { { TableLayout.FILL, 0.1 },
            { 0.05, TableLayout.FILL, 0.025 } };

    public CompareTableCellRenderer(CompareHeaderDataHandler handler, IQCompareHeaderPanel compareHeaderPanel) {
        this.handler = handler;
        this.compareHeaderPanel = compareHeaderPanel;
        initGUI();
    }

    private void initGUI() {
        aSharePrefixLabel = new IQLabel();
        aSharePrefixLabel.setHorizontalAlignment(IQLabel.CENTER);

        highlightLabel = new IQLabel();
        highlightLabel.setOpaque(true);
        highlightLabel.setLayout(new TableLayout(new double[][] { { 0.3, TableLayout.FILL }, { TableLayout.FILL } }));
        highlightLabel.add(aSharePrefixLabel, "0,0");

        inputCellLabel = new IQLabel();
        inputCellLabel.setOpaque(true);
        inputCellLabel.setLayout(new TableLayout(INPUT_LAYOUT_RATIO));

        createHeaderDataTypeChangeCell();
    }

    private void createHeaderDataTypeChangeCell() {
        showLabel = new JLabel();
        showLabel.setHorizontalAlignment(IQLabel.CENTER);
        priceRadioButton = new JRadioButton();
        percentRadioButton = new JRadioButton();
        percentRadioButton.setSelected(true);
        ButtonGroup buttonGroup = new ButtonGroup();
        buttonGroup.add(priceRadioButton);
        buttonGroup.add(percentRadioButton);
        headercellPanel = new JPanel();
        headercellPanel.setLayout(new TableLayout(new double[][] { columnRatio, { TableLayout.FILL } }));
        headercellPanel.add(showLabel, "0,0");
        headercellPanel.add(percentRadioButton, "1,0");
        headercellPanel.add(priceRadioButton, "2,0");
        headercellPanel.revalidate();
    }

    public int getSelectedRadioButtonIndex(int columnWidth, int x) {
        double gap = columnWidth * columnRatio[0];
        if (x > gap && x < gap + columnRatio[1] * columnWidth) {
            percentRadioButton.setSelected(true);
            return 0;
        } else if (x > gap + columnRatio[1] * columnWidth) {
            priceRadioButton.setSelected(true);
            return 1;
        }
        return -1;
    }

    public void setSelectPriceRadioButton(boolean b) {
        if (b) {
            this.priceRadioButton.setSelected(true);
        } else {
            this.percentRadioButton.setSelected(true);
        }
    }

    public void clearData() {
        priceRadioButton.setSelected(false);
        percentRadioButton.setSelected(true);
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (this.compareHeaderPanel.getDataModel() != null) {
            bgColor = this.compareHeaderPanel.getDataModel().getCurrentColorConfig().getAppBodyBGColor();
            fgColor = this.compareHeaderPanel.getDataModel().getCurrentColorConfig().getAppNormalTextColor();
        }
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            Font numberFonts = new Font(numberFont.getName(), numberFont.getStyle(), (int) (numberFont.getSize() * t
                    .getRatio()));
            Font wordFonts = new Font(wordFont.getName(), wordFont.getStyle(),
                    (int) (wordFont.getSize() * t.getRatio()));
            if (row == -1) {
                if (column == 2) {
                    showLabel.setFont(wordFonts);
                    this.priceRadioButton.setFont(wordFonts);
                    this.percentRadioButton.setFont(wordFonts);
                    this.priceRadioButton.setBackground(bgColor);
                    this.percentRadioButton.setBackground(bgColor);
                    this.priceRadioButton.setForeground(fgColor);
                    this.percentRadioButton.setForeground(fgColor);
                    this.showLabel.setForeground(fgColor);
                    headercellPanel.setBackground(bgColor);
                    return this.headercellPanel;
                } else {
                    this.setFont(wordFonts);
                }
            } else {
                if (column == 2) {
                    this.setFont(wordFonts);
                } else {
                    this.setFont(numberFonts);
                }
            }
        }
        if (row == -1) {
            this.setForeground(fgColor);
        } else {
            if (column == 1 || column == 2) {
                CompareTableDataInfo info = this.handler.getDataByRow(row);
                if (info != null) {
                    CompareSetupInfo setupInfo = this.compareHeaderPanel.getCompareSetupInfo(info.getCode(), row);
                    if (this.priceRadioButton.isSelected() && row > 1) {
                        this.setForeground(dimTextColor);
                        this.aSharePrefixLabel.setForeground(dimTextColor);
                    } else {
                        this.setForeground(setupInfo.getColor());
                        this.aSharePrefixLabel.setForeground(setupInfo.getColor());
                    }
                } else {
                    this.aSharePrefixLabel.setForeground(fgColor);
                    this.setForeground(fgColor);
                }
            } else {
                this.setForeground(fgColor);
            }
        }
        setColumnAglin(row, column);
        this.setValue(value);
        setCellBorder(table, row, column);
        if (column == 0 && row < this.handler.getRowCount() && row >= 0) {
            CompareTableDataInfo info = this.handler.getDataByRow(row);
            if (info != null && info.getCode() != null) {
            	autoResizeRatio = com.etnet.ui.chart.TableLayout.ratio;

            	ImageIcon deleteImage=(ResManager.getIcon("ChartCompareSetup_ClearIcon"));
                image1.setImage(deleteImage.getImage()
                        .getScaledInstance(Math.max((int) (deleteImage.getIconWidth() * autoResizeRatio), 1),
                                           Math.max((int) (deleteImage.getIconHeight() * autoResizeRatio), 1),
                                           Image.SCALE_DEFAULT));
             
                
                this.setIcon(image1);
            } else {
                this.setIcon(null);
            }
        } else {
            this.setIcon(null);
        }
        if (column == 1 && row > -1 && row <= this.handler.getRowCount()) {
            this.setBorder(null);
            if (row == 0) {
                inputCellLabel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor));
            } else if (row == table.getRowCount() - 1) {
                inputCellLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor));
                this.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, bgColor));
            } else {
                inputCellLabel.setBorder(null);
            }
            inputCellLabel.setBackground(bgColor);
            inputCellLabel.removeAll();
            if (value != null && StaticDataController.isAShareCode(value.toString())) {
                highlightLabel.add(this, "1,0");
                inputCellLabel.add(highlightLabel, "0,1");
                aSharePrefixLabel.setText(Util.getDisplayTypeWhenAShare(value.toString()));
            } else {
                inputCellLabel.add(this, "0,1");
            }
            if (this.priceRadioButton.isSelected() && row > 1) {
                highlightLabel.setBackground(dimBgColor);
                this.setBackground(dimBgColor);
            } else {
                highlightLabel.setBackground(inputCellBgColor);
                this.setBackground(inputCellBgColor);
            }
            this.setValue(value);
            return this.inputCellLabel;
        } else {
            this.setBackground(bgColor);
        }
        return this;
    }

    private void setCellBorder(JTable table, int row, int column) {
        if (row == 0) {
            if (column == 0) {
                this.setBorder(BorderFactory.createMatteBorder(1, 1, 0, 0, borderColor));
            } else if (column == table.getColumnCount() - 1) {
                this.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 1, borderColor));
            } else {
                this.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor));
            }
        } else if (row == table.getRowCount() - 1) {
            if (column == 0) {
                this.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, borderColor));
            } else if (column == table.getColumnCount() - 1) {
                this.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, borderColor));
            } else {
                this.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor));
            }
        } else if (row > 0 && column == 0) {
            this.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, borderColor));
        } else if (row > 0 && column == table.getColumnCount() - 1) {
            this.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, borderColor));
        } else {
            this.setBorder(null);
        }
    }

    private void setColumnAglin(int row, int column) {
        if (column == 1 || row == -1 || column == 0) {
            this.setHorizontalAlignment(JLabel.CENTER);
        } else if (column == 2) {
            this.setHorizontalAlignment(JLabel.LEFT);
        } else {
            this.setHorizontalAlignment(JLabel.RIGHT);
        }
    }

    public void setFont() {
        numberFont = ResManager.getFont("CompareChart.TableNumFont");
        wordFont = ResManager.getFont("CompareChart.TableWordFont");
    }

    public void setColor() {
        dimBgColor = new Color(212, 212, 212);
        dimTextColor = new Color(185, 185, 185);
        inputCellBgColor = ResManager.getColor("CompareChart.TableInputCellBg");
        this.showLabel.setForeground(this.fgColor);
        borderColor = new Color(128, 128, 128);
    }

    public void setText() {
        this.showLabel.setText(ResManager.getText("CompareChart.Setup_Display"));
        this.percentRadioButton.setText(ResManager.getText("CompareChart.Setup_Percentage"));
        this.priceRadioButton.setText(ResManager.getText("CompareChart.Setup_Price"));
    }

}
