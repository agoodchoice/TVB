package com.etnet.newsscreen.mutinews;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;

import info.clearthought.layout.TableLayout;

import com.etnet.ui.mutiquote.temp.NewsScreenBuilder;
import com.etnet.ui.translog.Util;

/**
 * @classname : HoriHlPanel.java
 * @author : chris
 * @version :
 * @data : 2010-12-21
 */
public class HoriHlPanel extends JTable {

    HoriNewsScreen parent;
    MutiTableModel hlModel;
    TableCellRenderer hlRenderer;
    private final static int ROW_HEIGHT = 20;
    private final static int BLANK_WIDTH = 2;  //30;
//    private final static int MYNEWS_WIDTH = 1; //30;
    private final static int YEAR_WIDTH = 90;  //120;
    private final static int TIME_WIDTH = 50;  //60;
    private final static int HL_WIDTH = 565;   //690
    //double autoResizeRatio = IQController.ratio;
    double autoResizeRatio = IQController.embedIQRatio;
    
    double[] adjustFactor = { 0.8, 0.86, 1, 1.12, 1.2 };

    public HoriHlPanel(HoriNewsScreen parent) {
        super();
        this.parent = parent;
        hlModel = parent.getModel();
        this.setModel(hlModel);
        this.setTableHeader(null);
        this.setShowHorizontalLines(false);
        this.setShowVerticalLines(false);
        this.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        this.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        //this.setRowHeight((int)(ROW_HEIGHT*autoResizeRatio));
        this.setRowHeight((int)(ROW_HEIGHT));
        setColumeWidth();

        this.setIntercellSpacing(new Dimension(0, 0));
        
        hlRenderer = new HLTableCellRender();
        this.setDefaultRenderer(Object.class, hlRenderer);
        this.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                jtHeadlines_mousePressed(e);
            }
        });
        
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                setColumeWidth();
                //hlModel.reSelectionRefresh();  //fix no relate news, clear content body
            }
        });
    }

    void jtHeadlines_mousePressed(MouseEvent e) {
        // if (isWaitCursor) {
        // return;
        // }
        if (e.getClickCount() >= 2) {
            hlModel.userChangedHeadlineSelection(this.getSelectionModel().getLeadSelectionIndex(), this
                    .getSelectedColumn(), true);
        } else {
            hlModel.userChangedHeadlineSelection(this.getSelectionModel().getLeadSelectionIndex(), this
                    .getSelectedColumn(), false);

        }
    }

    public void setColumeWidth() {
        autoResizeRatio = IQController.embedIQRatio;
//        this.getColumnModel().getColumn(0).setPreferredWidth(BLANK_WIDTH);
//        this.getColumnModel().getColumn(1).setPreferredWidth(MYNEWS_WIDTH);
//        this.getColumnModel().getColumn(2).setPreferredWidth((int)(YEAR_WIDTH*autoResizeRatio));
//        this.getColumnModel().getColumn(3).setPreferredWidth((int)(TIME_WIDTH*autoResizeRatio));
//        this.getColumnModel().getColumn(4).setPreferredWidth((int)(HL_WIDTH*autoResizeRatio));

        Util.setColumnWidth(this, new int[] { (int)(BLANK_WIDTH*autoResizeRatio*adjustFactor[parent.fontIndex]), (int)(YEAR_WIDTH*autoResizeRatio*adjustFactor[parent.fontIndex]), (int)(TIME_WIDTH*autoResizeRatio*adjustFactor[parent.fontIndex]), (int)(HL_WIDTH*autoResizeRatio*adjustFactor[parent.fontIndex])});
        repaint();

        // this.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    }

    class HLTableCellRender extends JLabel implements TableCellRenderer {
//    	int[] chi = { (int)(12*autoResizeRatio), (int)(13*autoResizeRatio), (int)(15*autoResizeRatio), (int)(16*autoResizeRatio), (int)(18*autoResizeRatio) };
//    	int[] eng = { (int)(12*autoResizeRatio), (int)(13*autoResizeRatio), (int)(14*autoResizeRatio), (int)(16*autoResizeRatio), (int)(18*autoResizeRatio) };
    	int[] chi = { 12, 13, 15, 16, 18 };
        int[] eng = { 12, 13, 14, 16, 18 };
        
        Font engFont = new Font("Arial", Font.PLAIN, (int)(14*autoResizeRatio));
        Font chiFont = new Font("PMingLiU", Font.PLAIN, (int)(15*autoResizeRatio));
        
        //String strNewsHLDefine = ResManager.getText("MutiNews.NewsWindowHLDefine");

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.LEFT);
            if (value instanceof String) {
                String vaulueString = (String) value;
                if (vaulueString.split("---").length == 1) {
                    // System.err.println("news headline table : " + vaulueString);
                }
                if (vaulueString.split("---").length <= 1)
                    return null;
                String isContentReady = vaulueString.split("---")[0];
                String headLine = vaulueString.split("---")[1];
                this.setText(headLine);
                if (isContentReady.equals("true")) {
                    this.setForeground(ResManager.getColor("NewsScreen.TextColor"));
                } else {
                    this.setForeground(ResManager.getColor("ContentNReadyColor"));
                }
                this.setIcon(null);

            } // Not supposed to happen
            else if (value instanceof Icon) {
                this.setText(null);
                this.setIcon((Icon) value);
            } else if (value == null) {
                this.setText(null);
                this.setIcon(null);
            }
            if (isSelected) {
                this.setBackground(ResManager.getColor("ContentBGColor"));
                // this.setForeground(selectedColor);
            } else {
                this.setBackground(Color.WHITE);
            }
            Font font = null;
            this.setFont(ResManager.getFont("NewsHeadLineFont"));
            switch (parent.state) {
            case NewsScreenBuilder.ENG_NEWS:
                //font = new Font(engFont.getFontName(), Font.PLAIN, eng[parent.fontIndex]);
                font = new Font(engFont.getFontName(), Font.PLAIN, (int)(eng[parent.fontIndex]*IQController.embedIQRatio));
                break;
            case NewsScreenBuilder.CHI_NEWS:
                //if (column < 4) {
                if (column < 3) {
                    //font = new Font(engFont.getFontName(), engFont.getStyle(), eng[parent.fontIndex]);
                    font = new Font(engFont.getFontName(), engFont.getStyle(), (int)(eng[parent.fontIndex]*IQController.embedIQRatio));
                } else {
                    //font = new Font(chiFont.getFontName(), chiFont.getStyle(), chi[parent.fontIndex]);
                    font = new Font(chiFont.getFontName(), chiFont.getStyle(), (int)(chi[parent.fontIndex]*IQController.embedIQRatio));
                }
                break;
            default:
                if (ResManager.getLanguage() == ResManager.ENG) {
                    font = new Font(engFont.getFontName(), Font.PLAIN, (int)(eng[parent.fontIndex]*IQController.embedIQRatio));
                } else {
                    if (column < 3) {
                        font = new Font(engFont.getFontName(), engFont.getStyle(), (int)(eng[parent.fontIndex]*IQController.embedIQRatio));
                    } else {
                        font = new Font(chiFont.getFontName(), chiFont.getStyle(), (int)(chi[parent.fontIndex]*IQController.embedIQRatio));
                    }
                }
                break;
            }

            if (font != null) {
                this.setFont(font);
            }
            
            if (column == 1) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else if (column == 2) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else if (column == 3) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            }

            //use to fix row height, width can not auto resize
            if (this.getPreferredSize().height > 1) {
                setRowHeight(row, this.getPreferredSize().height);
            }

            return this;
        }

        public void setFont() {

        }

    }
}
