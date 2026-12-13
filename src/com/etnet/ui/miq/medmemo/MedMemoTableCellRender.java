package com.etnet.ui.miq.medmemo;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.memo.bean.DataAccess;
import com.etnet.ui.translog.Util;

public class MedMemoTableCellRender extends DefaultTableCellRenderer {
    private Color colNameBgColor = null;
    private Color evenRowBgColor = null;
    private Color oddRowBgColor = null;
    private Color colNameColor = null;
    private Color textFgColor = null;
    private Color callBullHighlightFgColor;
    private Color putBearHighlightFgColor;
    private Color inlineCodeFgColor;
    private Color secNameFgColor;
    private Color fgColor;
    private Color bgColor;
    private Font font;
    private Font tableHeaderNameFont = null;
    private Font nameFont = null;
    private Font valueFont = null;

    private ImageIcon ascImage = ResManager.getIcon(StaticConst.ICON_ASC_02);
    private ImageIcon descImage = ResManager.getIcon(StaticConst.ICON_DESC_02);
    private ImageIcon image = new ImageIcon();

    private IQLabel imageLabel = new IQLabel();
    private IQLabel arrowLabel = new IQLabel();
    private JLabel textLabel = new JLabel();

    private DataAccess dataAccess;
    private int type = MiqMemoScreen.CALLING_CBBC_TAG;
    private int sortColumn = 0;

    public MedMemoTableCellRender(int type) {
        this.type = type;
        imageLabel.setLayout(new TableLayout(new double[][] { { 0.25, TableLayout.FILL }, { TableLayout.FILL } }));
        imageLabel.add(arrowLabel, "0,0");
        imageLabel.add(textLabel, "1,0");
        arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);
    }

    public DataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        String text = (String) value;
        if (row == -1) {
            font = tableHeaderNameFont;
        } else if (column == 1 || column == 2) {
            font = nameFont;
        } else if ((column == 3) && (type == MiqMemoScreen.CALLING_CBBC_TAG)) {
            font = nameFont;
        } else {
            font = valueFont;
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }

        /* set alignment */
        switch (column) {
        case 0:
            this.setHorizontalAlignment(SwingConstants.CENTER);
            break;
        case 1:
            this.setHorizontalAlignment(SwingConstants.LEFT);
            break;
        case 2:
            this.setHorizontalAlignment(SwingConstants.CENTER);
            break;
        case 3: {
            if (type == MiqMemoScreen.CALLING_CBBC_TAG) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
            break;
        }
        case 4:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 5:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 6:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 7:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        }

        if (row < 0) {
            bgColor = colNameBgColor;
            fgColor = colNameColor;

            if (column == this.sortColumn) {
                int width = (int) Math.rint(table.getRowHeight() * 12d / 25d);
                if (width == 0)
                    width = 1;
                if (dataAccess.isAsc())
                    image.setImage(ascImage.getImage().getScaledInstance((int) Math.rint(width * 1.5),
                                                                         (int) Math.rint(width * 1.5),
                                                                         Image.SCALE_DEFAULT));
                else
                    image.setImage(descImage.getImage().getScaledInstance((int) Math.rint(width * 1.5),
                                                                          (int) Math.rint(width * 1.5),
                                                                          Image.SCALE_DEFAULT));
                this.setIcon(image);
                this.setIconTextGap(0);
                this.setHorizontalTextPosition(SwingConstants.LEFT);
            } else {
                this.setIcon(null);
                this.setIconTextGap(0);
                this.setHorizontalTextPosition(SwingConstants.LEFT);
            }
        } else {
            this.setIcon(null);
            if (row % 2 == 0) {
                bgColor = evenRowBgColor;
                fgColor = textFgColor;
            } else {
                bgColor = oddRowBgColor;
                fgColor = textFgColor;
            }

            if ((column == 0) && (text != null)) {

                int type = DataLoadScreen.SEC_TYPE_NONE;
                String code = Util.codeTrim(text);
                type = Util.getSecType(code);
                if (type == DataLoadScreen.SEC_TYPE_WARR) {
                    type = Util.getWarrantType(code);
                } else if (type == DataLoadScreen.SEC_TYPE_CBBC) {
                    type = Util.getCBBCType(code);
                }

                if ((type == DataLoadScreen.SEC_TYPE_CALL) || (type == DataLoadScreen.SEC_TYPE_BULL)) {
                    fgColor = callBullHighlightFgColor;
                } else if ((type == DataLoadScreen.SEC_TYPE_PUT) || (type == DataLoadScreen.SEC_TYPE_BEAR)) {
                    fgColor = putBearHighlightFgColor;
                } else if (type == DataLoadScreen.SEC_TYPE_WAR_INL) {
                	fgColor = this.inlineCodeFgColor;
                }
            } else if (column == 1) {
                fgColor = secNameFgColor;
            }
        }

        this.setBackground(bgColor);
        this.setForeground(fgColor);
        this.setFont(font);
        this.setText(text);
        return this;
    }

    public int getSortColumn() {
        return sortColumn;
    }

    public void setSortColumn(int sortColumn) {
        this.sortColumn = sortColumn;
    }

    public void setFonts(Font nameFont, Font valueFont) {
        // this.tableHeaderNameFont = ResManager.getFont("MiqMemoScreen.TableHeaderNameFont");
        // this.nameFont = ResManager.getFont("MiqMemoScreen.TableContentNameFont");
        // this.valueFont = ResManager.getFont("WarrantCBBCMemo.TableContentValueFont");
        this.tableHeaderNameFont = ResManager.getFont("MiqMemoScreen.TableHeaderNameFont");
        this.nameFont = nameFont;
        this.valueFont = valueFont;
    }

    public void setColor() {
        this.oddRowBgColor = ResManager.getColor("MemoScreen.RowBGColor_1");
        this.evenRowBgColor = ResManager.getColor("MemoScreen.RowBGColor_2");

        this.colNameBgColor = ResManager.getColor("MemoScreen.ColumeTitleBgColor");
        this.colNameColor = ResManager.getColor("MemoScreen.ColumeTitleFgColor");

        this.textFgColor = ResManager.getColor("MemoScreen.textFgColor");
        this.putBearHighlightFgColor = ResManager.getColor("MemoScreen.PutBearHighlightFgColor");
        this.callBullHighlightFgColor = ResManager.getColor("MemoScreen.CallBullHighlightFgColor");
        this.secNameFgColor = ResManager.getColor("MemoScreen.SecNameFgColor");
        this.inlineCodeFgColor = ResManager.getColor("MonitorListScreen.InlineFgColor");
        this.setIcon();
    }

    private void setIcon() {
        ascImage = ResManager.getIcon(StaticConst.ICON_ASC_02);
        descImage = ResManager.getIcon(StaticConst.ICON_DESC_02);
    }
}
