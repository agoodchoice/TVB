package com.etnet.ui.futures.futurespricedepth;

import info.clearthought.layout.TableLayout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.futures.futurespricedepth.bean.DepthDataAccess;
import com.etnet.ui.futures.futuresquotation.bean.QuotationInfo;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.translog.Util;

public class DepthTableCellRenderer extends DefaultTableCellRenderer {
    DepthDataAccess dataAccess;
    public static ResManager rm = ResManager.getInstance();
    public DepthDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DepthDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    protected Font font;
    protected Color depthMonthColor;
    protected Color purpleColor;
    protected Color whiteColor;
    protected Font wordFont;
    protected Font numberFont;
    protected Border borderA;
    protected Border borderB;
    protected Border borderC;
    protected Border borderD;
    protected Border borderE;
    protected Border borderA1;
    protected Border borderB1;
    protected Border borderC1;
    protected Border borderD1;
    protected Border borderE1;
    // protected URL raiseImageURL = this.getClass().getClassLoader().getResource("resource/images/arrow_red.gif");
    // protected URL lowImageURL = this.getClass().getClassLoader().getResource("resource/images/arrow_green.gif");
    // protected URL raiseImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowUp.gif");
    // protected URL lowImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowDn.gif");
    // protected URL expImageURL = this.getClass().getClassLoader().getResource("resource/images/More.gif");
    //
    // protected ImageIcon raiseImage = new ImageIcon(raiseImageURL);
    // protected ImageIcon lowImage = new ImageIcon(lowImageURL);
    protected ImageIcon raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    protected ImageIcon lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    protected ImageIcon image = new ImageIcon();
    // protected ImageIcon expImage = new ImageIcon(expImageURL);
    protected ImageIcon expImage = ResManager.getIcon(StaticConst.ICON_MORE_DOWN);

    protected Color redColor;
    protected Color greenColor;
    protected Color blackColor;

    protected JLabel expimageLabel = new JLabel();
    protected JLabel expleftLabel = new JLabel();
    protected JLabel exprightLabel = new JLabel();

    protected JLabel expimageLabel_4FirstRow = new JLabel();
    protected JLabel expleftLabel_4FirstRow = new JLabel();
    //protected JLabel exprightLabel_4FristRow = new JLabel();
    
    protected JLabel imageLabel = new JLabel();
    protected JLabel arrowLabel = new JLabel();
    protected JLabel centerLabel = new JLabel();
    protected JLabel textLabel = new JLabel();
    protected JLabel charLabel = new JLabel();
    protected JLabel leftLabel = new JLabel();
    protected JLabel rightLabel = new JLabel();
  //  static ResManager rm = ResManager.getInstance();

    public DepthTableCellRenderer() {
        super();
        imageLabel.setLayout(new TableLayout(new double[][] { { 0.24, 0.59, 2, 0.17, 2 },
                { 0.1, TableLayout.FILL, 0.2 } }));
        imageLabel.add(arrowLabel, "0,0,0,2");
        imageLabel.add(centerLabel, "3,1");
        imageLabel.add(textLabel, "1,0,1,2");
        centerLabel.setOpaque(true);
        arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        centerLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);

        charLabel.setLayout(new BorderLayout());
        charLabel.setBorder(null);
        charLabel.add(leftLabel, BorderLayout.WEST);
        charLabel.add(rightLabel, BorderLayout.CENTER);
        leftLabel.setHorizontalAlignment(SwingConstants.LEFT);
        rightLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        charLabel.setOpaque(true);
        charLabel.setBorder(null);
        charLabel.setBackground(whiteColor);
        leftLabel.setBackground(whiteColor);
        rightLabel.setBackground(whiteColor);
        charLabel.setForeground(blackColor);
        leftLabel.setForeground(blackColor);
        rightLabel.setForeground(blackColor);

        expimageLabel.setLayout(new TableLayout(new double[][] { { 0.7, 0.3 }, { TableLayout.FILL } }));
        expimageLabel.add(expleftLabel, "0,0");
        expimageLabel.add(exprightLabel, "1,0");
        expleftLabel.setHorizontalAlignment(SwingConstants.CENTER);
        exprightLabel.setHorizontalAlignment(SwingConstants.LEFT);
        expimageLabel.setOpaque(true);
        expleftLabel.setBackground(whiteColor);
        exprightLabel.setBackground(whiteColor);
        expimageLabel.setBackground(whiteColor);
        expleftLabel.setForeground(blackColor);
        exprightLabel.setForeground(blackColor);
        expimageLabel.setForeground(blackColor);

        
        expimageLabel_4FirstRow.setLayout(new TableLayout(new double[][] { { 0.8, 0.2 }, { TableLayout.FILL } }));
        expimageLabel_4FirstRow.add(expleftLabel_4FirstRow, "0,0");
        //expimageLabel.add(exprightLabel, "1,0");
        expleftLabel_4FirstRow.setHorizontalAlignment(SwingConstants.CENTER);
        
        expimageLabel_4FirstRow.setOpaque(true);
        
        this.setFont();
        this.setColor();
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        // Edited By Kenneth, For AHFT v6.9
        setColor();

        // End Edited
        this.setForeground(blackColor);
        arrowLabel.setText("");
        leftLabel.setText("");
        rightLabel.setText("");
        centerLabel.setText("");
        charLabel.setBorder(null);
        //triggerVCM(false);
        centerLabel.setBackground(whiteColor);
        centerLabel.setForeground(blackColor);
        

        if ((is6th_10thRow(row)) && ((column == 1) || (column == 4))) {
            charLabel.setBackground(ResManager.getColor("BackgroundColour_ext"));
        } else {
            charLabel.setBackground(whiteColor);
        }
        leftLabel.setBackground(whiteColor);
        rightLabel.setBackground(whiteColor);
        charLabel.setForeground(blackColor);
        leftLabel.setForeground(blackColor);
        rightLabel.setForeground(blackColor);

        expleftLabel.setBackground(whiteColor);
        exprightLabel.setBackground(whiteColor);
        expimageLabel.setBackground(whiteColor);
        expleftLabel.setForeground(blackColor);
        exprightLabel.setForeground(blackColor);
        expimageLabel.setForeground(blackColor);
        
       // this.handleWhenVCM(table, row);
        // Edited By Kenneth, For AHFT v6.9
        boolean bShowAhftTable = false;
        if (getDataAccess() != null) {
            if (getDataAccess().getShowAHFT()) {
                purpleColor = ResManager.getColor("Futures_Panel_AHFT");
                bShowAhftTable = true;
            } else {
                purpleColor = ResManager.getColor("FururesScreen.Header_BG");
                bShowAhftTable = false;
            }
            borderA = new RectBorder(purpleColor, 1, false, true, false, false);
            borderB = new RectBorder(purpleColor, 1, false, false, false, true);
            borderC = new RectBorder(purpleColor, 1, false, true, false, true);
        }
        // End Edited

        boolean needUnderBorder = dataAccess.getNeedUnderBorder();
        // font set
        if (row == 0) {
            font = wordFont;
            if (column == 5) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
        } else if (row == (table.getRowCount() - 1) && column == 9) {
            font = wordFont;
            this.setHorizontalAlignment(SwingConstants.RIGHT);
        } else if (row == (table.getRowCount() - 1) && column == 6) {
            font = wordFont;
            this.setHorizontalAlignment(SwingConstants.RIGHT);
        } else {
            font = numberFont;
            if (column == 0)
                this.setHorizontalAlignment(SwingConstants.LEFT);
            else
                this.setHorizontalAlignment(SwingConstants.RIGHT);
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }

        // background color set
        if ((is6th_10thRow(row)) && ((column >= 1) && (column <= 4))) {
            this.setBackground(ResManager.getColor("BackgroundColour_ext"));
        } else if (row == 0 || row == (table.getRowCount() - 1)) {
            this.setBackground(purpleColor);
        } else {
            this.setBackground(whiteColor);
        }

        // border set
        if (!needUnderBorder) {
            if (column == 0 || column == 4 || column == 9 || column == 12) {
                this.setBorder(borderA);
            }
            if (row == 1) {
                this.setBorder(borderB);
            }
            if ((column == 0 || column == 4 || column == 9 || column == 12) && row == 1) {
                this.setBorder(borderC);
            }
            if (!(column == 0 || column == 4 || column == 9 || column == 12) && row != 1) {
                this.setBorder(null);
            }
        } else {
            if (column == 0 || column == 4 || column == 9 || column == 12) {
                this.setBorder(borderA1);
            }
            if (row == 1) {
                this.setBorder(borderB1);
            }
            if ((column == 0 || column == 4 || column == 9 || column == 12) && row == 1) {
                this.setBorder(borderC1);
            }
            if (!(column == 0 || column == 4 || column == 9 || column == 12) && row != 1) {
                this.setBorder(borderD1);
            }
        }

        // // border set
        // if (column == 0) {
        // this.setBorder(borderA);
        // }
        // if (row == 1) {
        // this.setBorder(borderB);
        // }
        // if (column == 0 && row == 1) {
        // this.setBorder(borderC);
        // }
        // if (column != 0 && row != 1) {
        // this.setBorder(null);
        // }

        leftLabel.setFont(font);
        rightLabel.setFont(font);

        boolean bEmptyFristRow = !AHFTStatusScreen.isAhftStatus() && bShowAhftTable;
        if (bEmptyFristRow) { // Added by Rocky, in oder not to show Underlying data of T+1,
            if (row == 1 && column > 0) {
                this.setValue(" ");
                return this;
            }
        }

        if (row == 1 && column == 5) {
            if (!needUnderBorder) {
                imageLabel.setBorder(borderB);
            } else {
                imageLabel.setBorder(borderB1);
            }
            imageLabel.setBackground(whiteColor);
            QuotationInfo info = dataAccess.getUnderlyingInfo();
            if (info != null) {
                int width = (int) Math.rint(table.getRowHeight() * raiseImage.getIconWidth() / 23d);
                int height = (int) Math.rint(table.getRowHeight() * raiseImage.getIconHeight() / 23d);
                // int width = (int) Math.rint(table.getRowHeight() * 12d / 19d);
                if (width == 0)
                    width = 1;
                if (Util.todouble((Double) info.getValue(ResManager.getFieldID("change"))) > 0) {
                    image.setImage(raiseImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                    textLabel.setForeground(redColor);
                    arrowLabel.setIcon(image);
                } else if (Util.todouble((Double) info.getValue(ResManager.getFieldID("change"))) < 0) {
                    image.setImage(lowImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                    textLabel.setForeground(greenColor);
                    arrowLabel.setIcon(image);
                } else {
                    arrowLabel.setIcon(null);
                    textLabel.setForeground(blackColor);
                }

                textLabel.setText(Util.toString(value));
                textLabel.setFont(font);
                return imageLabel;
            } else {
                arrowLabel.setIcon(null);
                textLabel.setText("");
                return imageLabel;
            }
        }
        
        if (row > 1 && row < (table.getRowCount() - 1) && column == 5 && getRowPos(row) != 0) {
            if (!needUnderBorder) {
                imageLabel.setBorder(null);
            } else {
                imageLabel.setBorder(borderD1);
            }
            imageLabel.setBackground(whiteColor);
            QuotationInfo info = dataAccess.getData(getDataIndex(row));
            if (info != null) {
                // int width = (int) Math.rint(table.getRowHeight() * 12d / 19d);
                int width = (int) Math.rint(table.getRowHeight() * raiseImage.getIconWidth() / 23d);
                int height = (int) Math.rint(table.getRowHeight() * raiseImage.getIconHeight() / 23d);

                // for handle -1 clear AHFT screen
                if (info.getValue(ResManager.getFieldID("nominal")) == null
                        || "".equals(info.getValue(ResManager.getFieldID("nominal")))) {
                    arrowLabel.setIcon(null);
                    centerLabel.setText("");
                    textLabel.setText("");
                    return imageLabel;
                }

                if (info.getValue(ResManager.getFieldID("change")) == null || "".equals(info.getValue(ResManager.getFieldID("change")))
                        || "".equals(info.getValue(ResManager.getFieldID("change")))) {

                } else {
                    if (Util.todouble((Double) info.getValue(ResManager.getFieldID("change"))) > 0) {
                        image.setImage(raiseImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                        textLabel.setForeground(redColor);
                        arrowLabel.setIcon(image);
                    } else if (Util.todouble((Double) info.getValue(ResManager.getFieldID("change"))) < 0) {
                        image.setImage(lowImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                        textLabel.setForeground(greenColor);
                        arrowLabel.setIcon(image);
                    } else {
                        arrowLabel.setIcon(null);
                        textLabel.setForeground(blackColor);
                    }
                }
                
                if (value != null && !value.toString().equals("") && value.toString().charAt(0) == 'C') {
                    centerLabel.setForeground(new Color(220, 20, 60));
                    centerLabel.setText(value.toString().charAt(0) + "");
                    textLabel.setText(Util.toString(value).substring(1));
                } else if (value != null && !value.toString().equals("") && value.toString().charAt(0) == 'S') {
                    centerLabel.setForeground(new Color(153, 50, 204));
                    centerLabel.setText(value.toString().charAt(0) + "");
                    textLabel.setText(Util.toString(value).substring(1));
                // VCM trigger case    
                } else if (value != null && !value.toString().equals("") && value.toString().charAt(0) == 'V') {
                    //triggerVCM(true);
                    centerLabel.setBackground(new Color(251, 135, 93));
                    centerLabel.setForeground(Color.white);
                    centerLabel.setText(value.toString().charAt(0) + "");
                    centerLabel.setHorizontalAlignment(SwingConstants.CENTER);
                    textLabel.setText(Util.toString(value).substring(1));
                } else {
                    textLabel.setText(Util.toString(value));
                    
                    //For VCM off
                    centerLabel.setHorizontalAlignment(SwingConstants.LEFT);
                    centerLabel.setBackground(whiteColor);
                    centerLabel.setForeground(blackColor);
                    centerLabel.setText("");
                }
                
                centerLabel.setFont(font);
                textLabel.setFont(font);
                return imageLabel;
            } else {
                arrowLabel.setIcon(null);
                textLabel.setText("");
                return imageLabel;
            }

        }

        if (column == 0 && value != null && value.toString().length() > 0) {
            String currentMonth = getDataAccess().getCurrentMonth();

            String monthStr = Util.getMonthAbbWithYear(currentMonth.substring(currentMonth.indexOf(".") + 1));

            // if (monthStr != value.toString() && row > 1) {
            if (monthStr != null && !monthStr.equalsIgnoreCase(value.toString()) && row > 1) {
                
                exprightLabel.setIcon(expImage);
                expleftLabel.setForeground(depthMonthColor);
                expleftLabel.setFont(font);
                expleftLabel.setText(value.toString());
                if (!needUnderBorder) {
                    expleftLabel.setBorder(null);
                    if (row == 2) {
                        expimageLabel.setBorder(borderD);
                    } else {
                        expimageLabel.setBorder(borderA);
                    }
                } else {
                    expleftLabel.setBorder(borderD1);
                    if (row == 2) {
                        expimageLabel.setBorder(borderD);
                    } else {
                        expimageLabel.setBorder(borderA1);
                    }
                }

                return expimageLabel;
            } else {
                // Fix same month share underline and express icon issue
                // int currentMonthIndex = getDataAccess().getCurrentMonthIndex();
                // System.err.println("cur month index="+currentMonthIndex);
                if (row > 1) {
                    if (getRowPos(row) != 0) {
                        int index = getDataIndex(row);
                        if (index != getDataAccess().getCurrentMonthIndex()) {
                            exprightLabel.setIcon(expImage);
                            expleftLabel.setForeground(depthMonthColor);
                            expleftLabel.setFont(font);
                            expleftLabel.setText(value.toString());

                            if (!needUnderBorder) {
                                expleftLabel.setBorder(null);
                                if (row == 2) {
                                    expimageLabel.setBorder(borderD);
                                } else {
                                    expimageLabel.setBorder(borderA);
                                }
                            } else {
                                expleftLabel.setBorder(borderD1);
                                if (row == 2) {
                                    expimageLabel.setBorder(borderD);
                                } else {
                                    expimageLabel.setBorder(borderA1);
                                }
                            }

                            return expimageLabel;
                        }
                    }
                } // end of fix

                expleftLabel.setForeground(blackColor);
                exprightLabel.setIcon(null);
                expleftLabel.setFont(font);
                expleftLabel.setText(value.toString());
                if (!needUnderBorder) {
                    expleftLabel.setBorder(null);
                    if (row == 1) {
                        //expimageLabel.setBorder(borderC);
                        expimageLabel_4FirstRow.setBorder(borderC);
                    } else {
                        expimageLabel.setBorder(borderA);
                    }
                } else {
                    expleftLabel.setBorder(borderD1);
                    
                    if(row == 1){
                    	expleftLabel_4FirstRow.setBorder(borderD1);
                    	expimageLabel_4FirstRow.setBorder(borderA1);
                    } else if (row == 2) {
                        expimageLabel.setBorder(borderD);
                    } else {
                        expimageLabel.setBorder(borderA1);
                    }
                }
                
                if(row ==1){
                    expleftLabel_4FirstRow.setBackground(whiteColor);
                    expimageLabel_4FirstRow.setBackground(whiteColor);
                    expleftLabel_4FirstRow.setForeground(blackColor);
                    expimageLabel_4FirstRow.setForeground(blackColor);
                    
                	expleftLabel_4FirstRow.setText(value.toString());
                	
                	expleftLabel_4FirstRow.setFont(font);
                    return expimageLabel_4FirstRow;
                }
                
                return expimageLabel;
            }
        } else if ((column == 12 || column == 9) && value != null) {
            this.setValue(value + " ");
        } else {
            this.setValue(value);
        }

        if (row > 1 && row < table.getRowCount() - 1 && value != null && !value.toString().equals("")) {
            if (column == 1 || column == 4 || column == 6) {
                if (column == 4) {
                    if (!needUnderBorder) {
                        charLabel.setBorder(borderA);
                    } else {
                        charLabel.setBorder(borderA1);
                    }
                } else {
                    if (!needUnderBorder) {
                        charLabel.setBorder(borderE);
                    } else {
                        charLabel.setBorder(borderE1);
                    }
                }
                if (Double.parseDouble(value.toString().trim()) == 0) {
                    this.setValue("");
                } else {
                    if(column == 6){
                        leftLabel.setText("(");
                    }else{
                        leftLabel.setText("   (");
                    }
                    rightLabel.setText(Util.toString(value) + ") ");
                    return charLabel;
                }

            }
            if (column == 2 || column == 3) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString().trim())) {
                    if (Double.parseDouble(value.toString().trim()) == 0) {
                        this.setValue("");
                    }
                }
            }

        }

        if (row == table.getRowCount() - 1) {
            if (column == 0 || column == 1 || column == 2 || column == 3 || column == 4 || column == 5 || column == 6
                    || column == 7 || column == 8 || column == 12) {
                this.setValue("");
            }
            if (column == 9) {
                this.setValue(ResManager.getText("FuturesScreen.totalText"));
            }
            if (column == 10) {
                this.setValue(Util.toString(getDataAccess().getVolumeCount()));
            }
            if (column == 11) {
                this.setValue(Util.toString(getDataAccess().getNoOfTransactionCount()));
            }
        }
        this.setFont(font);

        return this;
    }


    private void triggerVCM_2(boolean isTrigger) {
        if (isTrigger) {
            centerLabel.setBackground(new Color(251, 135, 93));
            centerLabel.setForeground(Color.white);
            centerLabel.setText("V");
            centerLabel.setHorizontalAlignment(SwingConstants.CENTER);
            //centerLabel.setVisible(true);
        } else {
            centerLabel.setHorizontalAlignment(SwingConstants.LEFT);
            centerLabel.setBackground(whiteColor);
            centerLabel.setForeground(blackColor);
            centerLabel.setText("");
            //centerLabel.setVisible(false);
        }
    }
    
    public int getRowPos(int row) {
        int currentMonthIndex = dataAccess.getCurrentMonthIndex();
        if (row < (currentMonthIndex + 3)) {
            return -1;
        } else if (row > (currentMonthIndex + 11))
            return 1;
        return 0;
    }

    public boolean is6th_10thRow(int row) {
        int currentMonthIndex = dataAccess.getCurrentMonthIndex();
        int theSixRow = currentMonthIndex + 7;
        int theTenRow = currentMonthIndex + 11;
        if ((row >= theSixRow) && (row <= theTenRow)) {
            return true;
        } else {
            return false;
        }
    }

    public int getDataIndex(int row) {
        int state = getRowPos(row);
        int currentMonthIndex = dataAccess.getCurrentMonthIndex();
        if (state == -1) {
            return row - 2;
        } else if (state == 1) {
            return row - 11;
        } else {
            return row - 3 - currentMonthIndex;
        }
    }

    public void setColor() {
        
        purpleColor = ResManager.getColor("FururesScreen.Header_BG");
        whiteColor = ResManager.getColor("FuturesScreen.Title_Text");
        
        // Edited By Kenneth, For AHFT v6.9
        if (getDataAccess() != null) {
            if (getDataAccess().getShowAHFT()) {
                purpleColor = ResManager.getColor("Futures_Panel_AHFT");
            }
        }

        // End Edited
        borderA = new RectBorder(purpleColor, 1, false, true, false, false);
        borderB = new RectBorder(purpleColor, 1, false, false, false, true);
        borderC = new RectBorder(purpleColor, 1, false, true, false, true);
        borderD = new RectBorder(purpleColor, 1, false, true, true, false);
        borderE = new RectBorder(purpleColor, 1, false, false, false, false);

        borderA1 = new RectBorder(purpleColor, 1, false, true, true, false);
        borderB1 = new RectBorder(purpleColor, 1, false, false, true, true);
        borderC1 = new RectBorder(purpleColor, 1, false, true, true, true);
        borderD1 = new RectBorder(purpleColor, 1, false, false, true, false);
        borderE1 = new RectBorder(purpleColor, 1, false, false, true, false);

        redColor = ResManager.getColor(StaticConst.COLOR_UP);
        greenColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        blackColor = ResManager.getColor("FuturesScreen.BidAskForceBar_TextColor");
        depthMonthColor = ResManager.getColor("FururesScreen.DepthMonthColor");

        raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
        expImage = ResManager.getIcon(StaticConst.ICON_MORE_DOWN);
    }

    public void setFont() {
        wordFont = ResManager.getFont("FuturesScreen.wordFontBig");
        numberFont = ResManager.getFont("FuturesScreen.numberFontBig");
    }
}
