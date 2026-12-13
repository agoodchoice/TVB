package com.etnet.ui.monitorlist;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.monitorlist.bean.DataAccess;

public class TableHeaderRenderer extends DefaultTableCellRenderer {
    Font headerFont = null;
    Font font;
    Color colNameBgColor = null;
    Color cellBorderColor = null;
    Color colNameFgColor = null;

    DataAccess dataAccess;
    ImageIcon ascImage = ResManager.getIcon(StaticConst.ICON_ASC_01);
    ImageIcon descImage = ResManager.getIcon(StaticConst.ICON_DESC_01);
    ImageIcon image = new ImageIcon();
    //double autoResizeRatio=IQController.ratio;
 

    private int sortColumnIdx = 0;
    private String sortType = SortFieldInfo.SORT_DES;

    public String getSortType() {
        return sortType;
    }

    public void setSortType(String sortType) {
        this.sortType = sortType;
    }

    public int getSortColumnIdx() {
        return sortColumnIdx;
    }

    public void setSortColumnIdx(int sortColumnIdx) {
        this.sortColumnIdx = sortColumnIdx;
    }

    public DataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public TableHeaderRenderer() {
        super();
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        column = table.convertColumnIndexToModel(column);
        font = headerFont;
        
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
                font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));

        }
//      if (table instanceof IQTable) {
//        	IQTable t = (IQTable) table;
////            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() ));
//        	if(autoResizeRatio!=1){
//            	font = new Font(font.getName(), font.getStyle(),  (int) ((font.getSize()-4) * t.getRatio())); 	
//            }else{
//                font = new Font(font.getName(), font.getStyle(),  (int) (font.getSize()));    	
//            }
//            font = new Font(font.getName(), font.getStyle(), fontSize);
//        }
        this.setFont(font);
        this.setHorizontalAlignment(SwingConstants.CENTER);

        if (column == sortColumnIdx) {
//        	IQTable t = (IQTable) table;
//          int width = (int) Math.rint(table.getRowHeight() * 12d / t.getBaseRowHeight());
        	IQTable t = (IQTable) table;
            int width = (int) Math.rint(table.getRowHeight() * 12d / 19);
            if (width == 0)
                width = 1;
            if (sortType.equalsIgnoreCase(SortFieldInfo.SORT_ASC)) {
                image.setImage(ascImage.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
            } else {
                image.setImage(descImage.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
            }
            this.setIcon(image);
            this.setIconTextGap(0);
            this.setHorizontalTextPosition(SwingConstants.LEFT);
        } else {
            this.setIcon(null);
        }

        this.setBackground(colNameBgColor);
        this.setForeground(colNameFgColor);
        this.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, cellBorderColor));
        this.setValue(value);
        return this;
    }

    public void setColor() {
        colNameBgColor = ResManager.getColor("MonitorListScreen.ColumeTitleBgColor");
        colNameFgColor = ResManager.getColor("MonitorListScreen.ColumnTitleFgColor");
        cellBorderColor = ResManager.getColor("MonitorListScreen.CellBorderColor");

        ascImage = ResManager.getIcon(StaticConst.ICON_ASC_01);
        descImage = ResManager.getIcon(StaticConst.ICON_DESC_01);
    }

    public void setFonts(Font headerFont) {
        this.headerFont = headerFont;
      
    }
}