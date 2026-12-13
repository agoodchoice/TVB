package com.etnet.ui.sector.etf;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.EtfDataAccess;
import com.etnet.ui.sector.bean.EtfStockInfo;
import com.etnet.ui.translog.TransPercentageBar;
import com.etnet.ui.translog.Util;

public class ETFTableRenderer extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;
    private Color oddRowBgColor = null;
    private Color evenRowBgColor = null;
    private Color highlightBgColor = null;
    private Color bgColor = null;
    private Font tableNameFont = null;
    private Font tableValueFont = null;
    private Font font;
    private ImageIcon raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    private ImageIcon lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    private ImageIcon image = new ImageIcon();
    private TransPercentageBar bar = new TransPercentageBar();
    private Color upColor = null;
    private Color downColor = null;
    private Color textColor = null;

    private IQLabel imageLabel = new IQLabel();
    private IQLabel arrowLabel = new IQLabel();
    private JLabel textLabel = new JLabel();
    private EtfDataAccess dataAccess;
    double autoResizeRatio = IQController.monitorRatio;

    public EtfDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(EtfDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public ETFTableRenderer() {
        super();
        imageLabel.setLayout(new UnResizableTableLayout(new double[][] { { 0.20, 0.80 },
                { UnResizableTableLayout.FILL } }));
        imageLabel.add(arrowLabel, "0,0");
        imageLabel.add(textLabel, "1,0");
        arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);

    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (column == 0) {
            this.setHorizontalAlignment(SwingConstants.CENTER);
            font = tableValueFont;
        } else if (column == 1 || column == 7 || column == 8) {
            font = tableNameFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else {
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            font = tableValueFont;
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);

        bgColor = (row % 2 == 0) ? evenRowBgColor : oddRowBgColor;
        if (dataAccess != null) {
            EtfStockInfo si = dataAccess.getData(row);
            String highlightCode = dataAccess.getHighlightCode();
            if ((highlightCode != null) && (si != null)) {
                if (highlightCode.equals(si.getCode())) {
                    bgColor = highlightBgColor;
                }
            }
        }

        this.setBackground(bgColor);

        String str = (String) value;
        if (column == 2) {
            imageLabel.setBackground(bgColor);
            textLabel.setFont(font);

            EtfStockInfo si = dataAccess.getData(row);

            if (row >= 0 && si != null) {
                if (Util.todouble(si.getStockChange()) > 0) {
                    image.setImage(raiseImage.getImage());
                    image.setImage(raiseImage.getImage()
                            .getScaledInstance(Math.max((int) (raiseImage.getIconWidth() * autoResizeRatio), 1),
                                               Math.max((int) (raiseImage.getIconHeight() * autoResizeRatio), 1),
                                               Image.SCALE_DEFAULT));
                    textLabel.setForeground(upColor);
                    arrowLabel.setIcon(image);
                } else if (Util.todouble(si.getStockChange()) < 0) {
                    image.setImage(lowImage.getImage());
                    image.setImage(lowImage.getImage()
                            .getScaledInstance(Math.max((int) (raiseImage.getIconWidth() * autoResizeRatio), 1),
                                               Math.max((int) (raiseImage.getIconHeight() * autoResizeRatio), 1),
                                               Image.SCALE_DEFAULT));
                    textLabel.setForeground(downColor);
                    arrowLabel.setIcon(image);
                } else {
                    arrowLabel.setIcon(null);
                    textLabel.setForeground(textColor);
                }

                textLabel.setText(str);
                textLabel.setFont(font);
            } else {
                arrowLabel.setIcon(null);
                textLabel.setText("");
            }
            return imageLabel;
        } else {
            this.setForeground(textColor);

            this.setIcon(null);
            this.setText(str);
        }

        if (column == 7 || column == 8) {
            String tempStr = str == null ? str : str.trim();
            this.setToolTipText(tempStr);
        } else {
            this.setToolTipText(null);
        }

        return this;
    }

    public void setColor() {
        oddRowBgColor = ResManager.getColor("RowBGColor_1");
        evenRowBgColor = ResManager.getColor("RowBGColor_2");
        upColor = ResManager.getColor(StaticConst.COLOR_UP);
        downColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        textColor = ResManager.getColor("TextColor");
        highlightBgColor = ResManager.getColor("BullTurnoverBGColor");

        raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    }

    public void setFont() {
        bar.setBaseFont(ResManager.getFont("BidAskForceBarFont"));
        tableNameFont = ResManager.getFont("SectorScreen.TableNameFont", autoResizeRatio);
        tableValueFont = ResManager.getFont("SectorScreen.TableValueFont", autoResizeRatio);
    }
}
