package com.etnet.newsscreen.mutinews;

import java.awt.BorderLayout; 
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.newsscreen.NewsScrollPane;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.ResizeTable;
import com.etnet.ui.mutiquote.temp.NewsScreenBuilder;
import com.etnet.ui.translog.Util;

/**
 * @classname : QuarterCenterPanel.java
 * @author : chris
 * @version :
 * @data : 2010-12-16
 */
public class QuarterCenterPanel extends IQPanel {

    NewsScrollPane hlJsp;
    //JTable hlTable;
    IQTable hlTable;
    //ResizeTable hlTable;
    MutiTableModel hlModel;
    TableCellRenderer hlRenderer;
    QuarterNewsScreen parent;
    double autoResizeRatio = IQController.embedIQRatio;  //IQController.ratio;
    double previousResizeRatio = 0;

    public QuarterCenterPanel(QuarterNewsScreen parent) {
        this.parent = parent;
        hlJsp = new NewsScrollPane();
        //hlTable = new JTable();
        hlTable = new IQTable();
        hlRenderer = new HLTableCellRender();
        hlModel = parent.getModel();
        hlTable.setModel(hlModel);
        hlTable.setDefaultRenderer(Object.class, hlRenderer);
        hlTable.setTableHeader(null);
        hlTable.setShowHorizontalLines(false);
        hlTable.setShowVerticalLines(false);
//        hlTable.getColumnModel().getColumn(0).setPreferredWidth((int)(550*autoResizeRatio));
//        hlTable.getColumnModel().getColumn(0).setMinWidth((int)(550*autoResizeRatio));
//        hlTable.getColumnModel().getColumn(0).setMaxWidth((int)(550*autoResizeRatio));
        int[] colWidth={(int)(650*autoResizeRatio)};
        //int[] colWidth={550};  //for autoResize, this value is not correct, render set headline length is final take effect one. 
        setColumnWidth(colWidth);
        
        hlTable.setRatio(autoResizeRatio);
        //hlTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);  //hide it, cause no scroll bar
        hlTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        hlTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        //hlTable.setRowHeight((int)(20*autoResizeRatio));
        hlTable.setRowHeight(20);
        
        hlTable.setIntercellSpacing(new Dimension(0, 0));
        hlTable.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                jtHeadlines_mousePressed(e);
            }
        });

//        this.setLayout(new BorderLayout());
//        this.add(hlJsp, BorderLayout.CENTER);
        
        double[][] layoutSize = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(layoutSize));
        this.add(hlJsp, "0, 0");
        
        hlJsp.getViewport().add(hlTable);
        hlJsp.setBorder(BorderFactory.createEmptyBorder());

        
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
			
                if (IQController.embedIQRatio != previousResizeRatio) {
                	hlTable.getColumnModel().getColumn(0).setPreferredWidth((int)(650*IQController.embedIQRatio));
                    previousResizeRatio = IQController.embedIQRatio;
                }
			
            }
        });
        
    }
    
    public void setColumnWidth(int[] columnWidths) {
        Util.setColumnWidth(hlTable, columnWidths);
        hlModel.fireTableDataChanged();
        hlTable.revalidate();
        hlTable.repaint();
    }

    public void setParent(QuarterNewsScreen parent) {
        this.parent = parent;
    }

    void jtHeadlines_mousePressed(MouseEvent e) {
        // if (isWaitCursor) {
        // return;
        // }
        if (e.getClickCount() >= 2) {
            hlModel.userChangedHeadlineSelection(hlTable.getSelectionModel().getLeadSelectionIndex(), hlTable
                    .getSelectedColumn(), true);
        } else {
            hlModel.userChangedHeadlineSelection(hlTable.getSelectionModel().getLeadSelectionIndex(), hlTable
                    .getSelectedColumn(), false);

        }

        // }

        // jlEtnet.requestFocusInWindow();
    }

    public void setText() {

    }

    public void setFont() {

    }

    public void setColor() {
        hlJsp.getViewport().setBackground(Color.WHITE);
    }

    public void setZoomFont() {
        hlTable.repaint();

    }

    @Override
    public void clearData() {
        // TODO Auto-generated method stub

    }

    class HLTableCellRender extends JLabel implements TableCellRenderer {
        int[] eng = { 12, 13, 14, 16, 18 };
        int[] chi = { 12, 13, 15, 16, 18 };
        Font engFont = new Font("Arial", Font.PLAIN, 14);
        Font chiFont = new Font("PMingLiU", Font.PLAIN, 15);
        //String strNewsHLDefine = ResManager.getText("MutiNews.NewsWindowHLDefine");

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.LEFT);
            if (value instanceof String) {
                String vaulueString = (String) value;
                if (vaulueString.startsWith("-")) {
                    this.setForeground(ResManager.getColor("NewsScreen.TextColor"));
                    vaulueString = vaulueString.substring(1);
                } else {
                    this.setForeground(ResManager.getColor("ContentNReadyColor"));
                }
                this.setText("  " + vaulueString);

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
                font = new Font(engFont.getFontName(), engFont.getStyle(), (int)(eng[parent.fontIndex]*IQController.embedIQRatio));
                break;
            case NewsScreenBuilder.CHI_NEWS:
                font = new Font(chiFont.getFontName(), chiFont.getStyle(), (int)(chi[parent.fontIndex]*IQController.embedIQRatio));
                break;
            default:
                if (ResManager.getLanguage() == ResManager.ENG) {
                    font = new Font(engFont.getFontName(), engFont.getStyle(), (int)(eng[parent.fontIndex]*IQController.embedIQRatio));
                } else {
                    font = new Font(chiFont.getFontName(), chiFont.getStyle(), (int)(chi[parent.fontIndex]*IQController.embedIQRatio));
                }
                break;
            }

            if (font != null) {
                this.setFont(font);
            }
            
            //use to fix row height, width can not auto resize
            table.setRowHeight(row, getPreferredSize().height);
            
//            if (ResManager.getLanguage() == ResManager.ENG || parent.state == NewsScreenBuilder.ENG_NEWS) {
//                if (IQController.embedIQRatio < 0.95 || IQController.embedIQRatio > 1.05) {
//                    if(IQClient.PARENT_FRAME.getGraphics() != null){
//                        FontMetrics metrics = IQClient.PARENT_FRAME.getGraphics().getFontMetrics(font);
//                        //hgt = metrics(font).getWidths()[0];
//                        int txtWidth = (int) (metrics.stringWidth(strNewsHLDefine) * 2.6);
//                        table.getColumnModel().getColumn(0).setPreferredWidth(txtWidth);
//                    }
//                }
//            } else {
//                if (IQController.embedIQRatio < 0.95 || IQController.embedIQRatio > 1.05) {
//                    if(IQClient.PARENT_FRAME.getGraphics() != null){
//                        FontMetrics metrics = IQClient.PARENT_FRAME.getGraphics().getFontMetrics(font);
//                        //hgt = metrics(font).getWidths()[0];
//                        int txtWidth = metrics.stringWidth(strNewsHLDefine) * 2;
//                        table.getColumnModel().getColumn(0).setPreferredWidth(txtWidth);
//                    }
//                }
//            }

            
            return this;
        }

        public void setFont() {

        }

    }

}
