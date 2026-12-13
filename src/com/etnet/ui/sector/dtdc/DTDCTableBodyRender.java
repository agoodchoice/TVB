package com.etnet.ui.sector.dtdc;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.sector.bean.DTDCDataAccess;
import com.etnet.ui.sector.bean.DTDCInfo;
import com.etnet.ui.translog.TransPercentageBar;
import com.etnet.ui.translog.Util;

public class DTDCTableBodyRender extends DefaultTableCellRenderer {
    private Color oddRowBgColor = null;
    private Color evenRowBgColor = null;
    private Color upColor = null;
    private Color downColor = null;
    private Color textColor = null;
    private Color highlightBgColor = null;
    private Color bgColor;
    private ImageIcon raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    private ImageIcon lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    private ImageIcon image = new ImageIcon();
    private IQLabel cellLabel = new IQLabel();
    private IQLabel cellTextLabel = new IQLabel();
    private IQLabel textLabel = new IQLabel();
    private IQLabel compositeLabel = new IQLabel();
    private IQLabel arrowLabel = new IQLabel();
    private DTDCDataAccess dataAccess;
    private IQLabel newsLabel = new IQLabel();
    private IQLabel chartLabel = new IQLabel();
    private IQLabel companyLabel = new IQLabel();
    private Font font;
    private Font textFont = null;
    private Font numberFont = null;
    private TransPercentageBar bar = new TransPercentageBar();
    private double ratio = 1.0;
    private double xratio = 1.0;
    private double yratio = 1.0;
    private IQLabel stockLinkLabel = new IQLabel();
    private ImageIcon newsImage = ResManager.getIcon(StaticConst.ICON_LINK_CHART_02);
    private ImageIcon chartImage = ResManager.getIcon(StaticConst.ICON_LINK_COMPANY_02);
    private ImageIcon companyImage = ResManager.getIcon(StaticConst.ICON_LINK_NEWS_02);
    private ImageIcon tempNewsImage = new ImageIcon();
    private ImageIcon tempChartImage = new ImageIcon();
    private ImageIcon tempCompanyImage = new ImageIcon();
    private double linkLabelWidth = 65.0;
    private double[] linkImgSize = { 2.0 / linkLabelWidth, 19.0 / linkLabelWidth, 2.0 / linkLabelWidth,
            19.0 / linkLabelWidth, 2.0 / linkLabelWidth, 19.0 / linkLabelWidth, 2.0 / linkLabelWidth };
    double autoResizeRatio = IQController.monitorRatio;

    public DTDCTableBodyRender(DTDCDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        compositeLabel.setLayout(new UnResizableTableLayout(new double[][] { { 0.2, UnResizableTableLayout.FILL, 5 },
                { UnResizableTableLayout.FILL } }));
        compositeLabel.add(arrowLabel, "0,0");
        compositeLabel.add(textLabel, "1,0");

        arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        compositeLabel.setOpaque(true);
        cellLabel.setLayout(new UnResizableTableLayout(new double[][] { { 5, UnResizableTableLayout.FILL, 5 },
                { UnResizableTableLayout.FILL } }));
        cellLabel.add(cellTextLabel, "1,0");
        cellLabel.setOpaque(true);

        stockLinkLabel.setLayout(new UnResizableTableLayout(new double[][] { linkImgSize,
                { UnResizableTableLayout.FILL } }));
        stockLinkLabel.add(newsLabel, "1,0");
        stockLinkLabel.add(chartLabel, "3,0");
        stockLinkLabel.add(companyLabel, "5,0");
        stockLinkLabel.setOpaque(true);
        newsLabel.setIcon(tempNewsImage);
        chartLabel.setIcon(tempChartImage);
        companyLabel.setIcon(tempCompanyImage);
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean hasFocus,
            int row, int col) {
        col = table.convertColumnIndexToModel(col);
        DTDCInfo info = dataAccess.get(row);

        if (col == 0 || col == 9) {
            font = textFont;
        } else {
            font = numberFont;
        }

        if (info == null) {
            if (row % 2 == 1) {
                bgColor = oddRowBgColor;
            } else {
                bgColor = evenRowBgColor;
            }
            cellTextLabel.setText("");
            cellLabel.setBackground(bgColor);
            this.setText("");
            this.setBackground(bgColor);
            return this;
        }

        if (null != info.getCode() && info.getCode().equals(dataAccess.getCurrSelectedCode())) {
            bgColor = highlightBgColor;
        } else if (row % 2 == 1) {
            bgColor = oddRowBgColor;
        } else {
            bgColor = evenRowBgColor;
        }

        String str = value + "";
        this.setText(str);
        if (col == 9 || col == 0) {
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else if (col == 2 || col == 1) {
            this.setHorizontalAlignment(SwingConstants.CENTER);
        } else {
            this.setHorizontalAlignment(SwingConstants.RIGHT);
        }

        if (col == 3) {
            compositeLabel.setBackground(bgColor);
            textLabel.setFont(font);

            if (row >= 0 && info != null) {
                if (Util.todouble(info.getHkdChange()) > 0) {
                    image.setImage(raiseImage.getImage());
                    image.setImage(raiseImage.getImage()
                            .getScaledInstance(Math.max((int) (raiseImage.getIconWidth() * autoResizeRatio), 1),
                                               Math.max((int) (raiseImage.getIconHeight() * autoResizeRatio), 1),
                                               Image.SCALE_DEFAULT));
                    textLabel.setForeground(upColor);
                    arrowLabel.setIcon(image);
                } else if (Util.todouble(info.getHkdChange()) < 0) {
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
            return compositeLabel;
        }
        if (col == 4) {
            compositeLabel.setBackground(bgColor);
            textLabel.setFont(font);

            if (row >= 0 && info != null) {
                if (Util.todouble(info.getCnyChange()) > 0) {
                    image.setImage(raiseImage.getImage());
                    image.setImage(raiseImage.getImage()
                            .getScaledInstance(Math.max((int) (raiseImage.getIconWidth() * autoResizeRatio), 1),
                                               Math.max((int) (raiseImage.getIconHeight() * autoResizeRatio), 1),
                                               Image.SCALE_DEFAULT));
                    textLabel.setForeground(upColor);
                    arrowLabel.setIcon(image);
                } else if (Util.todouble(info.getCnyChange()) < 0) {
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
            return compositeLabel;

        } else if (col == 8) {
            bar.setRatio(ratio * autoResizeRatio);
            bar.setXratio(xratio * autoResizeRatio);
            bar.setYratio(yratio * autoResizeRatio);
            bar.setBackground(bgColor);
            Long hkdVol = info.getHkdVol() == null ? 0 : info.getHkdVol();
            Long cnyVol = info.getCnyVol() == null ? 0 : info.getCnyVol();
            double hkdVolArr = 0;
            double cnyVolArr = 0;
            double hkdVolChange = (double) hkdVol;
            double cnyVolChange = (double) cnyVol;
            if (!(hkdVol == 0 && cnyVol == 0)) {
                hkdVolArr = hkdVolChange / (hkdVolChange + cnyVolChange);
                cnyVolArr = cnyVolChange / (hkdVolChange + cnyVolChange);
            }
            bar.setPercents(new double[] { hkdVolArr, 0, 0, cnyVolArr });
            return bar;

        } else if (col == 9) {
            if (null != info.getCode()) {
                //                tempNewsImage.setImage(newsImage.getImage());
                //                tempChartImage.setImage(chartImage.getImage());
                //                tempCompanyImage.setImage(companyImage.getImage());
                tempNewsImage.setImage(newsImage.getImage()
                        .getScaledInstance(Math.max((int) (newsImage.getIconWidth() * autoResizeRatio), 1),
                                           Math.max((int) (newsImage.getIconHeight() * autoResizeRatio), 1),
                                           Image.SCALE_DEFAULT));
                tempChartImage.setImage(chartImage.getImage()
                        .getScaledInstance(Math.max((int) (chartImage.getIconWidth() * autoResizeRatio), 1),
                                           Math.max((int) (chartImage.getIconHeight() * autoResizeRatio), 1),
                                           Image.SCALE_DEFAULT));
                tempCompanyImage.setImage(companyImage.getImage()
                        .getScaledInstance(Math.max((int) (companyImage.getIconWidth() * autoResizeRatio), 1),
                                           Math.max((int) (companyImage.getIconHeight() * autoResizeRatio), 1),
                                           Image.SCALE_DEFAULT));
                stockLinkLabel.setBackground(bgColor);
                return stockLinkLabel;
            }
        } else {
            cellTextLabel.setText(str);
            cellTextLabel.setForeground(textColor);
        }

        this.setBackground(bgColor);
        this.setForeground(textColor);
        this.setFont(font);
        return this;

    }

    public void setColor() {
        upColor = ResManager.getColor(StaticConst.COLOR_UP);
        downColor = ResManager.getColor(StaticConst.COLOR_DOWN);

        oddRowBgColor = ResManager.getColor("RowBGColor_1");
        evenRowBgColor = ResManager.getColor("RowBGColor_2");
        highlightBgColor = ResManager.getColor("BullTurnoverBGColor");
        textColor = ResManager.getColor("TextColor");

        raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    }

    public void setFont() {
        textFont = ResManager.getFont("SectorScreen.TableNameFont", autoResizeRatio);
        numberFont = ResManager.getFont("SectorScreen.TableValueFont", autoResizeRatio);
    }

    public int getClickedImage(double mouseRatio) {
        double d1 = linkImgSize[0];
        double d2 = d1 + linkImgSize[1];
        double d3 = d2 + linkImgSize[2];
        double d4 = d3 + linkImgSize[3];
        double d5 = d4 + linkImgSize[4];
        double d6 = d5 + linkImgSize[5];

        if (mouseRatio < d1)
            return -1;
        if (mouseRatio >= d1 && mouseRatio < d2)
            return 0;
        if (mouseRatio >= d2 && mouseRatio < d3)
            return -1;
        if (mouseRatio >= d3 && mouseRatio < d4)
            return 1;
        if (mouseRatio >= d4 && mouseRatio < d5)
            return -1;
        if (mouseRatio >= d5 && mouseRatio < d6)
            return 2;
        return -1;
    }
}
