package com.etnet.ui.sector.dtdc;

import info.clearthought.layout.UnResizableTableLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.TableColumnModelEvent;
import javax.swing.event.TableColumnModelListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.DTDCDataAccess;

public class DTDCTableHeadRender extends DefaultTableCellRenderer {
    private Font textFont = null;
    private Color headerBgColor;
    private ImageIcon ascImage = ResManager.getIcon(StaticConst.ICON_ASC_02);
    private ImageIcon descImage = ResManager.getIcon(StaticConst.ICON_DESC_02);
    private DTDCDataAccess dataAccess;
    private Icon icon;
    private Border border;
    private Color textColor;
    private Color shadowColor;
    private Color fgColor = null;
    private Color linkColor = null;
    private IQLabel doubleLayerLabel;
    private IQLabel doubleLayerLabel2 = new IQLabel();
    private JLabel topLabel = new JLabel();
    private JLabel bottomLabel = new JLabel();
    private String[] topNames = new String[11];
    private String[] bottomNames = new String[11];
    private IQTable table;
    public IQComboBox combo = new IQComboBox();
    public IQComboBox combo1 = new IQComboBox();
    private Vector<String> comboList = new Vector<String>();

    private Font tableHeaderFont = null;
    private Font font;
    double autoResizeRatio = IQController.monitorRatio;
    private ImageIcon image = new ImageIcon();

    public DTDCTableHeadRender(DTDCDataAccess dataAccess, IQTable table) {
        this.table = table;
        this.dataAccess = dataAccess;
        double[][] size = { { 2*autoResizeRatio, UnResizableTableLayout.FILL, 2*autoResizeRatio }, { 0.5, 0.5 } };
        addMouseListenerToHeaderInTable();
        doubleLayerLabel = new IQLabel();
        doubleLayerLabel.setLayout(new UnResizableTableLayout(size));
        doubleLayerLabel.setOpaque(true);
        doubleLayerLabel.add(topLabel, "1,0");
        topLabel.setHorizontalAlignment(SwingConstants.CENTER);
        doubleLayerLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor));

        doubleLayerLabel2.setLayout(new UnResizableTableLayout(size));
        doubleLayerLabel2.setOpaque(true);
        doubleLayerLabel2.add(combo1, "1,0,1,1");

        comboList = new Vector<String>();
        comboList.add(ResManager.getText("DTDCScreen.AToH"));
        comboList.add(ResManager.getText("DTDCScreen.HToA"));
        combo.setModel(new DefaultComboBoxModel(comboList));
        combo1.setModel(new DefaultComboBoxModel(comboList));
        combo1.addActionListener(new ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                combo.setSelectedItem(combo1.getSelectedItem());
                setAToH();
                closePopComboBox();
                DTDCTableHeadRender.this.dataAccess.sort();
                TableModel model = DTDCTableHeadRender.this.table.getModel();
                AbstractTableModel temp = (AbstractTableModel) model;
                temp.fireTableDataChanged();
            }
        });
        combo1.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                closePopComboBox();
            }
        });
        doubleLayerLabel2.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                closePopComboBox();
                doubleLayerLabel2.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                doubleLayerLabel2.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
        });
        setText();
        this.table.getTableHeader().addMouseListener(new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                closePopComboBox();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                closePopComboBox();
            }
        });
        this.table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                closePopComboBox();
            }
        });
        this.table.getColumnModel().addColumnModelListener(new TableColumnModelListener() {

            public void columnAdded(TableColumnModelEvent e) {
            }

            public void columnMarginChanged(ChangeEvent e) {
            }

            public void columnMoved(TableColumnModelEvent e) {
                closePopComboBox();
            }

            public void columnRemoved(TableColumnModelEvent e) {
            }

            public void columnSelectionChanged(ListSelectionEvent e) {
            }
        });
    }

    private void closePopComboBox() {
        if (doubleLayerLabel2.isVisible())
            doubleLayerLabel2.setVisible(false);
    }

    private void setAToH() {
        dataAccess.setIsAToH(combo1.getSelectedIndex() == 0 ? true : false);
        dataAccess.fireTableDataChanged();
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean hasFocus,
            int row, int col) {
        font = tableHeaderFont;
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }

        col = table.convertColumnIndexToModel(col);
//        icon = null;
//        image=null;
    
        if (dataAccess.getSortCol() == col) {
            if (dataAccess.isAsc()) {
//                icon = ascImage;
                image.setImage(ascImage.getImage()
                               .getScaledInstance(Math.max((int) (ascImage.getIconWidth() * autoResizeRatio), 1),
                                                  Math.max((int) (ascImage.getIconHeight() * autoResizeRatio), 1),
                                                  Image.SCALE_DEFAULT));
            } else {
//                icon = descImage;
                image.setImage(descImage.getImage()
                               .getScaledInstance(Math.max((int) (descImage.getIconWidth() * autoResizeRatio), 1),
                                                  Math.max((int) (descImage.getIconHeight() * autoResizeRatio), 1),
                                                  Image.SCALE_DEFAULT));
            }
        }

        topLabel.setText(topNames[col]);
        bottomLabel.setText(bottomNames[col]);

        topLabel.setIcon(null);
        bottomLabel.setIcon(null);        
        
        
        
        
        if (dataAccess.getSortCol() == col) {
            IQTable t = (IQTable) table;
            int width = (int) Math.rint(table.getRowHeight() * 12d / t.getBaseRowHeight());
            if (width == 0)
                width = 1;
            if (col == 6) {
                topLabel.setIcon(image);
            }else {
                bottomLabel.setIcon(image);
            }
            bottomLabel.setIconTextGap(0);
            bottomLabel.setHorizontalTextPosition(SwingConstants.LEFT);
            bottomLabel.setForeground(linkColor);
        } else {
            bottomLabel.setForeground(fgColor);
        }

        if (col == 6) {
            doubleLayerLabel.remove(bottomLabel);
            doubleLayerLabel.add(combo, "1,1");
            //topLabel.setIcon(image);
        } else {
            doubleLayerLabel.remove(combo);
            doubleLayerLabel.add(bottomLabel, "1,1");
            //bottomLabel.setIcon(image);
        }

        topLabel.setHorizontalTextPosition(SwingConstants.LEFT);
        bottomLabel.setHorizontalTextPosition(SwingConstants.LEFT);
        bottomLabel.setHorizontalAlignment(SwingConstants.CENTER);

        topLabel.setForeground(textColor);
        topLabel.setFont(font);

        bottomLabel.setForeground(textColor);
        bottomLabel.setFont(font);

        doubleLayerLabel.setBorder(border);
        doubleLayerLabel.setBackground(headerBgColor);

        doubleLayerLabel2.setBorder(border);
        doubleLayerLabel2.setBackground(headerBgColor);

        return doubleLayerLabel;
    }

    public void addMouseListenerToHeaderInTable() {
        table.setColumnSelectionAllowed(false);
        final JTableHeader th = table.getTableHeader();
        th.add(doubleLayerLabel2);
        th.addMouseMotionListener(new MouseMotionListener() {

            public void mouseDragged(MouseEvent e) {
            }

            public void mouseMoved(MouseEvent e) {
                TableColumnModel columnModel = table.getColumnModel();
                int viewColumn = columnModel.getColumnIndexAtX(e.getX());
                int column = table.convertColumnIndexToModel(viewColumn);
                int row = table.rowAtPoint(e.getPoint());
                if (column == 6 && row == 1) {
                    int height = th.getHeaderRect(viewColumn).getSize().height;
                    doubleLayerLabel2.setSize(th.getHeaderRect(viewColumn).getSize().width, height / 2);
                    doubleLayerLabel2.setLocation(th.getHeaderRect(viewColumn).getLocation().x, th
                            .getHeaderRect(viewColumn).getLocation().y
                            + height / 2);
                    if (!doubleLayerLabel2.isVisible()) {
                        doubleLayerLabel2.setVisible(true);
                    }
                    doubleLayerLabel2.dispatchEvent(SwingUtilities.convertMouseEvent(e.getComponent(), e,
                                                                                     doubleLayerLabel2));
                }
            }

        });
    }

    public void setColor() {
        textColor = ResManager.getColor("TextColor");
        headerBgColor = ResManager.getColor("RowBGColor_1");
        // combo.setBackground(headerBgColor);
        // combo1.setBackground(headerBgColor);

        // combo.setForeground(textColor);
        // combo1.setForeground(textColor);

        fgColor = ResManager.getColor("ColumeTitleText");
        linkColor = ResManager.getColor("topFiftyHeaderFGColor");

        shadowColor = new Color(121, 139, 155);
        doubleLayerLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor));

        border = BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor);
    }

    public void setFont() {
        textFont = ResManager.getFont("DTDCPanel.TextFont",autoResizeRatio);
//        combo1.setBaseFont(textFont);
//        combo.setBaseFont(textFont);
        combo.setFont(textFont);
        combo1.setFont(textFont);

        tableHeaderFont = ResManager.getFont("SectorScreen.TableHeaderFont",autoResizeRatio);
        // this.setFont(tableHeaderFont);
    }

    public void setText() {
        int i = 0;
        topNames[i++] = "";
        topNames[i++] = "";
        topNames[i++] = ResManager.getText("DTDCScreen.CNYCodeTop");
        
        topNames[i++] = ResManager.getText("DTDCScreen.HKDNominalTop");
        topNames[i++] = ResManager.getText("DTDCScreen.CNYNominalTop");// column 5
        topNames[i++] = ResManager.getText("DTDCScreen.HKD_PriceTop");// column 6
        
        topNames[i++] = ResManager.getText("DTDCScreen.Prem");          
        topNames[i++] = ResManager.getText("DTDCScreen.TurnoverSumTop");//Column 8
        topNames[i++] = ResManager.getText("DTDCScreen.VolTop");
        
        topNames[i++] = "";

        i = 0;
        bottomNames[i++] = ResManager.getText("DTDCScreen.Name");
        bottomNames[i++] = ResManager.getText("DTDCScreen.Code");
        bottomNames[i++] = ResManager.getText("DTDCScreen.CNYCodeBottom");
        
        bottomNames[i++] = ResManager.getText("DTDCScreen.HKDNominalBottom");
        bottomNames[i++] = ResManager.getText("DTDCScreen.CNYNominalBottom"); // Column 5 
        bottomNames[i++] = ResManager.getText("DTDCScreen.HKD_PriceBottom"); // Column 6
        
        bottomNames[i++] = "";
        bottomNames[i++] = ResManager.getText("DTDCScreen.TurnoverSumBottom");//Column 8 
        bottomNames[i++] = ResManager.getText("DTDCScreen.VolBottom");
        
        bottomNames[i++] = ResManager.getText("DTDCScreen.Related");
    }
}
