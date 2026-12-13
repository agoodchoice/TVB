package com.etnet.newsscreen;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.InputMap;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

import com.etnet.client.IQController;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.ui.ResManager;

/**
 * @classname : CenterHLPanel.java
 * @author : chris
 * @version :
 * @data : 2010-5-19
 */
public class CenterHLPanel extends JTable {

    NewsScreen parent;
    private final static int ROW_HEIGHT = 20;
    private final static int BLANK_WIDTH = 25;  //30;
    private final static int MYNEWS_WIDTH = 25;  //30;
    private final static int YEAR_WIDTH = 88;  //120;
    private final static int TIME_WIDTH = 45;  //60;
    private final static int HL_WIDTH = 470;   //720;

    HLTableModel hlModel;
    HLTableCellRender hlRenderer;
    List<String> newsIDs;
    List<NewsInfo> newsInfos;
    int state = 0;
    double[] adjustFactor = { 0.8, 0.86, 1, 1.12, 1.2 };
    double autoResizeRatio = IQController.monitorRatio;
    
	// Added by Rocky to avoid to left scroll in JTable when the column of news head is clicked
    public void changeSelection(int rowIndex, int columnIndex, boolean toggle, boolean extend) {
    	// col = 3, means time;  
    	// col = 4,  means new header; avoid to click this column and then to make headline left scroll. 
//    	if(columnIndex > 2) {
//    		columnIndex =0;
//    	}
    	
    	super.changeSelection(rowIndex, columnIndex, toggle, extend);
    	
    	Rectangle cellRect = getCellRect(rowIndex, 0, false);
    	scrollRectToVisible(cellRect);
    	
    }
    
    public CenterHLPanel(final NewsScreen parent) {
        super();
        this.parent = parent;
        hlRenderer = new HLTableCellRender();
        this.setDefaultRenderer(Object.class, hlRenderer);
        this.setTableHeader(null);
        this.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        this.setGridColor(UIManager.getColor("Table.background"));
        this.setIntercellSpacing(new Dimension(0, 0));
        this.setRowHeight((int)(20*autoResizeRatio));
   
        this.setRowMargin(0);
        this.setShowHorizontalLines(false);
        this.setShowVerticalLines(false);
        this.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // this.setAutoscrolls(false);

        InputMap inputMap = this.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        // System.out.println("1 : " + inputMap.get(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0 )));
        // inputMap.remove(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0 ));
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "enter");

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, 0), "selectPreviousRowCell");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, 0), "selectNextRowCell");

        this.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                jtHeadlines_mousePressed(e);
            }
        });
        this.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    // NewsInfo info = hlModel.getMCurrentInfo();
                    int row = CenterHLPanel.this.getSelectedRow();
                    NewsInfo info = hlModel.getSelectedInfo(row);
                    if (info != null && info.isMyNews()) {
                        info.changeMyNews();
                        String newsID = info.getNewsID();
                        CenterHLPanel.this.parent.removeMyNews(newsID);
                        CenterHLPanel.this.parent.repaint();
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    parent.scrollContent(SwingConstants.HORIZONTAL, 1);

                } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    parent.scrollContent(SwingConstants.HORIZONTAL, -1);
                }
            }

            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    int row = CenterHLPanel.this.getSelectedRow();
                    NewsInfo info = hlModel.getSelectedInfo(row);
                    if (info != null) {
                        String newsID = info.getNewsID();
                        CenterHLPanel.this.parent.setSelectedNews(newsID);
                    }
                }
            }

        });
        setFont();
        setColor();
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
        // }

        // jlEtnet.requestFocusInWindow();
    }

    public void setRowSelectionInterval(int row) {

        this.setRowSelectionInterval(row, row);
        this.scrollRectToVisible(getCellRect(row, 0, true));
    }

    private void setColumeWeight(int state) {
    	
        switch (state) {
        case NewsScreen.STATE_NEWS_SEARCH:
            this.getColumnModel().getColumn(0).setPreferredWidth((int)(BLANK_WIDTH*autoResizeRatio));
            this.getColumnModel().getColumn(1).setPreferredWidth((int)(YEAR_WIDTH*autoResizeRatio));
            this.getColumnModel().getColumn(2).setPreferredWidth((int)(TIME_WIDTH*autoResizeRatio));
            this.getColumnModel().getColumn(3).setPreferredWidth((int)(HL_WIDTH*autoResizeRatio));
            break;

        default:
            this.getColumnModel().getColumn(0).setPreferredWidth((int)(BLANK_WIDTH*autoResizeRatio));
            this.getColumnModel().getColumn(1).setPreferredWidth((int)(MYNEWS_WIDTH*autoResizeRatio));
            this.getColumnModel().getColumn(2).setPreferredWidth((int)(YEAR_WIDTH*autoResizeRatio));
            this.getColumnModel().getColumn(3).setPreferredWidth((int)(TIME_WIDTH*autoResizeRatio));
            this.getColumnModel().getColumn(4).setPreferredWidth((int)(HL_WIDTH*autoResizeRatio));
            break;
        }
        //this.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        
        this.state = state;
    }

    // public void resetHeadlineColumnWidth() {
    // TableColumn column = null;
    // TableColumnModel colModel = hlTable.getColumnModel();
    // for (int i = 0; i < colModel.getColumnCount(); ++i) {
    // column = colModel.getColumn(i);
    // int columnWidth = 0;
    //
    // switch (i) {
    // case 0:
    // columnWidth = CONTENDREADY_WIDTH;
    // column.setPreferredWidth(columnWidth);
    // column.setMaxWidth(columnWidth);
    // column.setMinWidth(columnWidth);
    //
    // case 1:
    // columnWidth = MYNEWS_WIDTH;
    // column.setPreferredWidth(columnWidth);
    // column.setMinWidth(columnWidth);
    // case 2:
    // columnWidth = TIME_WIDTH;
    // column.setPreferredWidth(columnWidth);
    // column.setMinWidth(columnWidth);
    // case 3:
    // columnWidth = HL_WIDTH;
    // column.setPreferredWidth(columnWidth);
    // column.setMinWidth(columnWidth);
    //
    // default: {
    // }
    // }
    // }
    // hlTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    // }

    public void setTableModel(HLTableModel tabelModel, int state) {
        this.hlModel = tabelModel;
        this.setModel(hlModel);
        setColumeWeight(state);
        this.setRowHeight((int)(ROW_HEIGHT*autoResizeRatio));
        // resetHeadlineColumnWidth();
    }

    public void setFont() {
//         this.setFont(ResManager.getFont("NewsHeadlineFont"));
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("HeadLineBGColor"));
    }
    
    public void setZoomFont(Font font) {
        // this.setFont(font);
        repaint();
    }
    
    public void setZoomFont(Font font, int index) {
        // this.setFont(font);
        switch (state) {
            case NewsScreen.STATE_NEWS_SEARCH:
                this.getColumnModel().getColumn(0).setPreferredWidth((int)(BLANK_WIDTH*autoResizeRatio*adjustFactor[index]));
                this.getColumnModel().getColumn(1).setPreferredWidth((int)(YEAR_WIDTH*autoResizeRatio*adjustFactor[index]));
                this.getColumnModel().getColumn(2).setPreferredWidth((int)(TIME_WIDTH*autoResizeRatio*adjustFactor[index]));
                this.getColumnModel().getColumn(3).setPreferredWidth((int)(HL_WIDTH*autoResizeRatio*adjustFactor[index]));
                break;
    
            default:
                this.getColumnModel().getColumn(0).setPreferredWidth((int)(BLANK_WIDTH*autoResizeRatio*adjustFactor[index]));
                this.getColumnModel().getColumn(1).setPreferredWidth((int)(MYNEWS_WIDTH*autoResizeRatio*adjustFactor[index]));
                this.getColumnModel().getColumn(2).setPreferredWidth((int)(YEAR_WIDTH*autoResizeRatio*adjustFactor[index]));
                this.getColumnModel().getColumn(3).setPreferredWidth((int)(TIME_WIDTH*autoResizeRatio*adjustFactor[index]));
                this.getColumnModel().getColumn(4).setPreferredWidth((int)(HL_WIDTH*autoResizeRatio*adjustFactor[index]));
                break;
        }
        invalidate();
        repaint();
    }    
}
