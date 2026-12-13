package com.etnet.ui.miq.news;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

import com.etnet.newsscreen.NewsScrollPane;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.mutiquote.temp.NewsScreenBuilder;

/**
 * @classname : QuarterCenterPanel.java
 * @author : chris
 * @version :
 * @data : 2010-12-16
 */
public class MiqQuarterCenterPanel extends IQPanel {

    NewsScrollPane hlJsp;
    JTable hlTable;
    MiqMutiTableModel hlModel;
    TableCellRenderer hlRenderer;
    MiqQuarterNewsScreen parent;
    private final static int ROW_HEIGHT = 15;
    private final static int BLANK_WIDTH = 1;
    private final static int YEAR_WIDTH = 80;
    private final static int TIME_WIDTH = 50;
    private final static int HL_WIDTH = 380;

    public MiqQuarterCenterPanel(MiqQuarterNewsScreen parent) {
        this.parent = parent;
        hlJsp = new NewsScrollPane();
        // hlJsp.setPreferredSize(new Dimension());
        hlTable = new JTable();
        hlRenderer = new HLTableCellRender();
        hlModel = parent.getModel();
        hlTable.setModel(hlModel);
        hlTable.setDefaultRenderer(Object.class, hlRenderer);
        hlTable.setLayout(new FlowLayout(FlowLayout.LEADING, 0, 0));
        hlTable.setTableHeader(null);
        hlTable.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        hlTable.setShowHorizontalLines(false);
        hlTable.setShowVerticalLines(false);
        // hlTable.getColumnModel().getColumn(0).setPreferredWidth(550);
        // hlTable.getColumnModel().getColumn(0).setMinWidth(550);
        // hlTable.getColumnModel().getColumn(0).setMaxWidth(550);
        hlTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hlTable.setRowHeight(ROW_HEIGHT);
        setColumeWeight();
        hlTable.setIntercellSpacing(new Dimension(0, 0));
        hlTable.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                jtHeadlines_mousePressed(e);
            }
        });

        this.setLayout(new BorderLayout());
        this.add(hlJsp);
        hlJsp.getViewport().add(hlTable, null);
        hlJsp.setBorder(BorderFactory.createEmptyBorder());
        hlJsp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);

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

    private void setColumeWeight() {
        hlTable.getColumnModel().getColumn(0).setPreferredWidth(BLANK_WIDTH);
        hlTable.getColumnModel().getColumn(1).setPreferredWidth(YEAR_WIDTH);
        hlTable.getColumnModel().getColumn(2).setPreferredWidth(TIME_WIDTH);
        hlTable.getColumnModel().getColumn(3).setPreferredWidth(HL_WIDTH);
    }

    class HLTableCellRender extends JLabel implements TableCellRenderer {

        // int[] eng = { 12, 13, 14, 16, 18 };
        // int[] chi = { 12, 13, 15, 16, 18 };
        Font engFont = new Font("Arial", Font.PLAIN, 11);
        Font chiFont = new Font("PMingLiU", Font.PLAIN, 12);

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
                font = engFont;
                break;
            case NewsScreenBuilder.CHI_NEWS:
                if (column < 2) {
                    font = engFont;
                } else {
                    font = chiFont;
                }
                break;
            default:
                if (ResManager.getLanguage() == ResManager.ENG) {
                    font = engFont;
                } else {
                    if (column < 2) {
                        font = engFont;
                    } else {
                        font = chiFont;
                    }
                }
                break;
            }

            if (font != null) {
                this.setFont(font);
            }
            repaint();
            return this;
        }

        public void setFont() {

        }

    }

}
