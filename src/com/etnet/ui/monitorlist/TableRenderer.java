package com.etnet.ui.monitorlist;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.monitorlist.bean.DataAccess;
import com.etnet.ui.monitorlist.bean.Info;
import com.etnet.ui.monitorlist.bean.Session;
import com.etnet.ui.translog.Util;

public class TableRenderer extends DefaultTableCellRenderer {
    private Color oddRowBgColor;
    private Color evenRowBgColor;
    private Color upFgColor;
    private Color downFgColor;
    private Color unchangeFgColor;
    private Color bidColor;
    private Color askColor;
    private Color highlightBgColor;
    private Color highlightFgColor;
    private Color callBullCodeFgColor;
    private Color putBearCodeFgColor;
    private Color inlineCodeFgColor;
    private Color calledCBBCCodeFgColor;
    private Color secNameFgColor;
    private Color bgColor;
    private Color fgColor;

    private Font tableNameFont;
    private Font tableValueFont;
    private Font font;

    private IQLabel imageLabel = new IQLabel();
    private IQLabel iconLabel = new IQLabel();
    // private IQLabel textLabel = new IQLabel();
    private JLabel textLabel = new JLabel();

    private ImageIcon upIcon = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    private ImageIcon downIcon = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    private ImageIcon starOnIcon = ResManager.getIcon(StaticConst.ICON_STAR_ON);
    private ImageIcon starOffIcon = ResManager.getIcon(StaticConst.ICON_STAR_OFF);
    private ImageIcon tempImageIcon = new ImageIcon();

    private DataAccess dataAccess;
    double autoResizeRatio = IQController.embedIQRatio;  //IQController.ratio;

    public TableRenderer() {
        imageLabel.setLayout(new TableLayout(new double[][] { { 0.3, 0.7 }, { TableLayout.FILL } }));
        imageLabel.add(iconLabel, "0,0");
        imageLabel.add(textLabel, "1,0");
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);
    }

    public Component getTableCellRendererComponent4CBBC(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column){

        column = table.convertColumnIndexToModel(column);
        boolean isHighlightRow = false;
        String text = "";
        if (value != null) {
            text = value.toString();
        }

//        double ratio = 1.0;

//        if (table instanceof IQTable) {
//            autoResizeRatio = ((IQTable) table).getRatio();
//         
//        }
// Totlly, there were 22 cols.
        
        if (dataAccess.isWarrant()) {
            if ((column == 1) || (column == 20) || (column == 21)) {
                font = tableNameFont;
            } else {
                font = tableValueFont;
            }
        } else {
            if ((column == 1) || (column == 18) || (column == 19)) {
                font = tableNameFont;
            } else {
                font = tableValueFont;
            }
        }

        if ((column == 9) && (!dataAccess.isWarrant())) {
            List<String> codeList = dataAccess.getCalledCBBCCodelist();
            Info info = dataAccess.getData(row);
            if ((codeList != null) && (info != null) && (codeList.contains(info.getCode()))) {
                font = tableNameFont;
            }
        }

//        int fontSize = (int) (font.getSize() * ratio);
        
//        if (fontSize >= 15) {
//            fontSize = 14;
//        }
//        IQTable t = (IQTable) table;
//        if(autoResizeRatio!=1){
//        	font = new Font(font.getName(), font.getStyle(),  (int) ((font.getSize()-4) * t.getRatio())); 	
//        }else{
//            font = new Font(font.getName(), font.getStyle(),  (int) (font.getSize()));    	
//        }
        
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
                font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));

        }

        /* set background */
        bgColor = (row % 2 == 0) ? evenRowBgColor : oddRowBgColor;
        if (dataAccess != null) {
            Info info = dataAccess.getData(row);
            if ((info != null) && (info.getCode().equalsIgnoreCase(dataAccess.getCbbcWarCode()))) {
                bgColor = highlightBgColor;
                isHighlightRow = true;
            }
        }

        if ((column == 0) || (column == 2)) {
            imageLabel.setBackground(bgColor);
        } else {
            this.setBackground(bgColor);
        }

        /* set foreground */
        fgColor = isHighlightRow ? highlightFgColor : unchangeFgColor;

        if (column == 0) {
            Info info = dataAccess.getData(row);
            if (info != null) {
                int width = (int) Math.rint(table.getRowHeight() * 12d / 19d);
                if (width == 0)
                    width = 1;

                int type = dataAccess.isWarrant() ? DataLoadScreen.SEC_TYPE_WARR : DataLoadScreen.SEC_TYPE_CBBC;
                boolean isStar = Session.getFocusSecCode(type).contains(Util.codeTrim(text));

                if (isStar) {
                    tempImageIcon.setImage(starOnIcon.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
                } else {
                    tempImageIcon.setImage(starOffIcon.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
                }

                iconLabel.setIcon(tempImageIcon);
            } else {
                iconLabel.setIcon(null);
            }

            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
            textLabel.setHorizontalAlignment(SwingConstants.LEFT);

            if (info != null) {
                int type = DataLoadScreen.SEC_TYPE_NONE;
                if (!dataAccess.isWarrant()) // CBBC
                {
                    type = Util.getCBBCType(Util.codeTrim(text));
                    if (type == DataLoadScreen.SEC_TYPE_BULL) {
                        fgColor = callBullCodeFgColor;
                    } else if (type == DataLoadScreen.SEC_TYPE_BEAR) {
                        fgColor = putBearCodeFgColor;
                    }

                    // add on 2010-12-1, to get CBBC called or not
                    if (info.isCalled()) {
                        fgColor = calledCBBCCodeFgColor;
                    }

                } else {
                    type = Util.getWarrantType(Util.codeTrim(text));
                    if (type == DataLoadScreen.SEC_TYPE_CALL) {
                        fgColor = callBullCodeFgColor;
                    } else if (type == DataLoadScreen.SEC_TYPE_PUT) {
                        fgColor = putBearCodeFgColor;
                    } else if (type == DataLoadScreen.SEC_TYPE_WAR_INL) {
                        fgColor = this.inlineCodeFgColor;
                    }
                }
            }

            textLabel.setForeground(fgColor);
            textLabel.setText(text);
            textLabel.setFont(font);

            return imageLabel;
        } else if (column == 1) {
            fgColor = secNameFgColor;
        } else if (column == 2) {
            int width;
            int height;
//            if (IQController.embedIQRatio > 1.0) {
////                width = (int) Math.rint(table.getRowHeight() * IQController.embedIQRatio * 7d / 19d);
////                height = (int) Math.rint(table.getRowHeight() * IQController.embedIQRatio * 9d / 19d);
//                width = (int) Math.rint(table.getRowHeight() * 7d / 19d);
//                height = (int) Math.rint(table.getRowHeight() * 12d / 19d);
//                
//            } else {
//                width = (int) Math.rint(table.getRowHeight() * 10d / 19d);
//                height = (int) Math.rint(table.getRowHeight() * 13d / 19d);
//            }
            
            width = (int) Math.rint(table.getRowHeight() * 10d / 19d);
            height = (int) Math.rint(table.getRowHeight() * 13d / 19d);

            Info wi = dataAccess.getData(row);
            if (wi != null) {
                if (Util.todouble(wi.getChg()) > 0) {
                	double autoResizeRatio = IQController.embedIQRatio;
//                	tempImageIcon.setImage(upIcon.getImage()
//                          .getScaledInstance(Math.max((int) (upIcon.getIconWidth() * autoResizeRatio), 1),
//                                             Math.max((int) (upIcon.getIconHeight() * autoResizeRatio), 1),
//                                             Image.SCALE_DEFAULT));
                	tempImageIcon.setImage(upIcon.getImage()
                	                          .getScaledInstance(Math.max(width, 1),
                	                                             Math.max(height, 1),
                	                                             Image.SCALE_DEFAULT));
                	
//                    tempImageIcon.setImage(upIcon.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                    iconLabel.setIcon(tempImageIcon);
                    fgColor = upFgColor;
                } else if (Util.todouble(wi.getChg()) < 0) {
                	double autoResizeRatio = IQController.embedIQRatio;
//                	tempImageIcon.setImage(downIcon.getImage()
//                            .getScaledInstance(Math.max((int) (downIcon.getIconWidth() * autoResizeRatio), 1),
//                                               Math.max((int) (downIcon.getIconHeight() * autoResizeRatio), 1),
//                                               Image.SCALE_DEFAULT));
                	tempImageIcon.setImage(downIcon.getImage()
                	                       .getScaledInstance(Math.max(width, 1),
                                                              Math.max(height, 1),
                                                              Image.SCALE_DEFAULT));
                	
//                    tempImageIcon.setImage(downIcon.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                    iconLabel.setIcon(tempImageIcon);
                    fgColor = downFgColor;
                } else {
                    iconLabel.setIcon(null);
                    fgColor = isHighlightRow ? highlightFgColor : unchangeFgColor;
                }
                textLabel.setForeground(fgColor);
            } else {
                iconLabel.setIcon(null);
            }

            iconLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            textLabel.setText(text);
            textLabel.setFont(font);

            return imageLabel;
        } else if (column == 7) {
            fgColor = bidColor;
        } else if (column == 8) {
            fgColor = askColor;
        }

        this.setForeground(fgColor);
        this.setFont(font);
        this.setText(text);
        this.setIcon(null);
        this.setColumnAlignment(column);
        return this;
    }

    public Component getTableCellRendererComponent4Warrant(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column){

        column = table.convertColumnIndexToModel(column);
        boolean isHighlightRow = false;
        String text = "";
        if (value != null) {
            text = value.toString();
        }

// Totlly, there were 22 cols.
        
//        int addedColumn = 8;


        if ((column == 1) || (column == 28) || (column == 29) || (column == 20)) {
            font = tableNameFont;
        } else {
            font = tableValueFont;
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
                font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }

        /* set background */
        bgColor = (row % 2 == 0) ? evenRowBgColor : oddRowBgColor;
        if (dataAccess != null) {
            Info info = dataAccess.getData(row);
            if ((info != null) && (info.getCode().equalsIgnoreCase(dataAccess.getCbbcWarCode()))) {
                bgColor = highlightBgColor;
                isHighlightRow = true;
            }
        }

        if ((column == 0) || (column == 2)) {
            imageLabel.setBackground(bgColor);
        } else {
            this.setBackground(bgColor);
        }

        /* set foreground */
        fgColor = isHighlightRow ? highlightFgColor : unchangeFgColor;

        if (column == 0) {
            Info info = dataAccess.getData(row);
            if (info != null) {
                int width = (int) Math.rint(table.getRowHeight() * 12d / 19d);
                if (width == 0)
                    width = 1;

                int type = dataAccess.isWarrant() ? DataLoadScreen.SEC_TYPE_WARR : DataLoadScreen.SEC_TYPE_CBBC;
                boolean isStar = Session.getFocusSecCode(type).contains(Util.codeTrim(text));

                if (isStar) {
                    tempImageIcon.setImage(starOnIcon.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
                } else {
                    tempImageIcon.setImage(starOffIcon.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
                }

                iconLabel.setIcon(tempImageIcon);
            } else {
                iconLabel.setIcon(null);
            }

            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
            textLabel.setHorizontalAlignment(SwingConstants.LEFT);

            if (info != null) {
                int type = DataLoadScreen.SEC_TYPE_NONE;

                    type = Util.getWarrantType(Util.codeTrim(text));
                    if (type == DataLoadScreen.SEC_TYPE_CALL) {
                        fgColor = callBullCodeFgColor;
                    } else if (type == DataLoadScreen.SEC_TYPE_PUT) {
                        fgColor = putBearCodeFgColor;
                    } else if (type == DataLoadScreen.SEC_TYPE_WAR_INL) {
                        fgColor = this.inlineCodeFgColor;
                    }
            }

            textLabel.setForeground(fgColor);
            textLabel.setText(text);
            textLabel.setFont(font);

            return imageLabel;
        } else if (column == 1) {
            fgColor = secNameFgColor;
        } else if (column == 2) {
            int width;
            int height;
            width = (int) Math.rint(table.getRowHeight() * 10d / 19d);
            height = (int) Math.rint(table.getRowHeight() * 13d / 19d);

            Info wi = dataAccess.getData(row);
            if (wi != null) {
                if (Util.todouble(wi.getChg()) > 0) {
                	double autoResizeRatio = IQController.embedIQRatio;
                	tempImageIcon.setImage(upIcon.getImage()
                	                          .getScaledInstance(Math.max(width, 1),
                	                                             Math.max(height, 1),
                	                                             Image.SCALE_DEFAULT));

                    iconLabel.setIcon(tempImageIcon);
                    fgColor = upFgColor;
                } else if (Util.todouble(wi.getChg()) < 0) {
                	double autoResizeRatio = IQController.embedIQRatio;
                	tempImageIcon.setImage(downIcon.getImage()
                	                       .getScaledInstance(Math.max(width, 1),
                                                              Math.max(height, 1),
                                                              Image.SCALE_DEFAULT));
                	
                    iconLabel.setIcon(tempImageIcon);
                    fgColor = downFgColor;
                } else {
                    iconLabel.setIcon(null);
                    fgColor = isHighlightRow ? highlightFgColor : unchangeFgColor;
                }
                textLabel.setForeground(fgColor);
            } else {
                iconLabel.setIcon(null);
            }

            iconLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            textLabel.setText(text);
            textLabel.setFont(font);

            return imageLabel;
        } else if (column == 7) {
            fgColor = bidColor;
        } else if (column == 8) {
            fgColor = askColor;
        }

        this.setForeground(fgColor);
        this.setFont(font);
        this.setText(text);
        this.setIcon(null);
        this.setColumnAlignment(column);
        return this;
    }
    
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
    	Component componet = null;
    	if (dataAccess.isWarrant()) {
    		componet = this.getTableCellRendererComponent4Warrant(table, value, isSelected, hasFocus, row, column);
    	}else{
    		componet = this.getTableCellRendererComponent4CBBC(table, value, isSelected, hasFocus, row, column);
    	}
    	return componet;
    }

    private void setColumnAlignment(int column) {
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
        case 3:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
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
        case 8:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 9:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 10:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 11:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 12:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 13:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 14:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 15:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 16:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 17:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 18:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 19:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        default :
        	this.setHorizontalAlignment(SwingConstants.RIGHT);
        	break;
        }
    }

    public DataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void setColor() {
        oddRowBgColor = ResManager.getColor("MonitorListScreen.RowBGColor_1");
        evenRowBgColor = ResManager.getColor("MonitorListScreen.RowBGColor_2");
        upFgColor = ResManager.getColor(StaticConst.COLOR_UP);
        unchangeFgColor = ResManager.getColor("MonitorListScreen.textFgColor");
        downFgColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        bidColor = ResManager.getColor("MonitorListScreen.BidFgColor");
        askColor = ResManager.getColor("MonitorListScreen.AskFgColor");

        highlightBgColor = ResManager.getColor("MonitorListScreen.HighlightBgColor");
        highlightFgColor = ResManager.getColor("MonitorListScreen.HighlightFgColor");
        callBullCodeFgColor = ResManager.getColor("MonitorListScreen.CallBullCodeFgColor");
        putBearCodeFgColor = ResManager.getColor("MonitorListScreen.PutBearCodeFgColor");
        this.inlineCodeFgColor = ResManager.getColor("MonitorListScreen.InlineFgColor");
        
        calledCBBCCodeFgColor = ResManager.getColor("MonitorListScreen.CalledCBBCCodeFgColor");
        secNameFgColor = ResManager.getColor("MonitorListScreen.SecNameFgColor");

        upIcon = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        downIcon = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    }

    public void setFonts(Font tableNameFont, Font tableValueFont) {
        this.tableNameFont = tableNameFont;
        this.tableValueFont = tableValueFont;
    }
}