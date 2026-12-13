package com.etnet.ui.singlequote.casvcm;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.storage.struct.fieldstruct.VcmTriggeStruct;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.RectBorder;

//public class DepthTableCellRenderer extends DefaultTableCellRenderer {
public class VCM_TableHeadRenderer extends DefaultTableCellRenderer {
    
    Font headerFont = null;
    Font font;
    
    Color colNameBgColor = null;
    Color colNameFgColor = null;
    
    private boolean isMiq = false;
    
    public VCM_TableHeadRenderer() {
    	this(false);
    }
    
	public VCM_TableHeadRenderer(boolean isMiq) {
		// TODO Auto-generated constructor stub
        super();
        this.isMiq = isMiq;
        this.setFont();
        this.setColor();

	}
	
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        
        font = headerFont;
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
                font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));

        }
        
        this.setFont(font);
        this.setHorizontalAlignment(SwingConstants.CENTER);
        
        this.setBackground(colNameBgColor);
        this.setForeground(colNameFgColor);
        
        this.setValue(value);
        return this;
        

    }
    
    public void setColor() {

        colNameBgColor = ResManager.getColor("MonitorListScreen.ColumeTitleBgColor");
        colNameFgColor = ResManager.getColor("MonitorListScreen.ColumnTitleFgColor");
    }

    public void setFont() {

    	
        headerFont = ResManager.getFont("SectorScreen.TableHeaderFont");
        if (isMiq) {

            Font nameFont = ResManager.getFont("MedSingleQuoteScreen.FieldNameFont");


        	headerFont = nameFont;
        }
    }
}
