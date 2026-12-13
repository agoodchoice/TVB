package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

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
import com.etnet.ui.sector.bean.VcmDataAccess;
import com.etnet.ui.sector.bean.VcmDataAccess.VcmRecordStruct;
import com.etnet.ui.translog.TransPercentageBar;

public class VcmTableRenderer extends DefaultTableCellRenderer {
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
    private VcmDataAccess dataAccess;
    double autoResizeRatio = IQController.monitorRatio;

    public VcmDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(VcmDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public VcmTableRenderer() {
        super();
        imageLabel.setLayout(new UnResizableTableLayout(new double[][] { { 0.20, 0.80 },
                { UnResizableTableLayout.FILL } }));
        imageLabel.add(arrowLabel, "0,0");
        imageLabel.add(textLabel, "1,0");
        arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);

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

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (column == 0) {
            font = tableValueFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else if (column == 1) {
            font = tableValueFont;
            this.setHorizontalAlignment(SwingConstants.CENTER);
        } else if (column == 2) {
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
            VcmRecordStruct si = dataAccess.getData(row);
            String highlightCode = dataAccess.getHighlightCode();
            
          //  System.err.println("highlightCode=" + highlightCode +"\t si.getCode()=" + si.getCode());
            
            if ((highlightCode != null) && (si != null)) {
                if (highlightCode.equals(si.getCode())) {
                    bgColor = highlightBgColor;
                }
            }
        }

        this.setBackground(bgColor);
        this.setForeground(textColor);
        String str = (String) value;
        this.setIcon(null);
        this.setText(str);

        //        textLabel.setText(str);
        //        textLabel.setFont(font);

        //        if (column == 2) {
        //            imageLabel.setBackground(bgColor);
        //            textLabel.setFont(font);
        //
        //            WcmRecordAccess si = dataAccess.getData(row);
        //
        //            if (row >= 0 && si != null) {
        //                if (Util.todouble(si.getStockChange()) > 0) {
        //                    image.setImage(raiseImage.getImage());
        //                    textLabel.setForeground(upColor);
        //                    arrowLabel.setIcon(image);
        //                } else if (Util.todouble(si.getStockChange()) < 0) {
        //                    image.setImage(lowImage.getImage());
        //                    textLabel.setForeground(downColor);
        //                    arrowLabel.setIcon(image);
        //                } else {
        //                    arrowLabel.setIcon(null);
        //                    textLabel.setForeground(textColor);
        //                }
        //
        //                textLabel.setText(str);
        //                textLabel.setFont(font);
        //            } else {
        //                arrowLabel.setIcon(null);
        //                textLabel.setText("");
        //            }
        //            return imageLabel;
        //        } else {
        //            this.setForeground(textColor);
        //
        //            this.setIcon(null);
        //            this.setText(str);
        //        }
        //
        //        if (column == 7 || column == 8) {
        //            String tempStr = str == null ? str : str.trim();
        //            this.setToolTipText(tempStr);
        //        } else {
        //            this.setToolTipText(null);
        //        }
        //
        return this;
    }
}
