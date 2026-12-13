package com.etnet.ui.sector;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.VcmDataAccess;

public class VcmHeaderTableRenderer extends DefaultTableCellRenderer{
    private Font tableHeaderFont = null;
    private Font font;
    private Color bgColor = null;
    private ImageIcon ascImage = ResManager.getIcon(StaticConst.ICON_ASC_02);
    private ImageIcon descImage = ResManager.getIcon(StaticConst.ICON_DESC_02);
    private ImageIcon image = new ImageIcon();
    private Color fgColor = null;
    private Color sectorHeaderFGColor;
    private Color topFiftyHeaderColumeTitleText;

    private VcmDataAccess dataAccess;
    double autoResizeRatio = IQController.monitorRatio;

    public void setDataAccess(VcmDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    VcmHeaderTableRenderer(){
        super();
        this.setFont();
        this.setColor();
    }
    
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        font = tableHeaderFont;
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));//it should be 1.0
        }
        this.setFont(font);
        this.setHorizontalAlignment(SwingConstants.CENTER);

      //  if (column == getSortColumn()) {
        //Step XX: set the icon
        if (column == 0) {
            IQTable t = (IQTable) table;
            int width = (int) Math.rint(table.getRowHeight() * 12d / t.getBaseRowHeight());
            if (width == 0){
                width = 1;
            }
            if (dataAccess.isAsc()) {
//                image.setImage(ascImage.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
                image.setImage(ascImage.getImage()
                               .getScaledInstance(Math.max((int) (ascImage.getIconWidth() * autoResizeRatio), 1),
                                                  Math.max((int) (ascImage.getIconHeight() * autoResizeRatio), 1),
                                                  Image.SCALE_DEFAULT));
            } else {
//                image.setImage(descImage.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
                image.setImage(descImage.getImage()
                               .getScaledInstance(Math.max((int) (descImage.getIconWidth() * autoResizeRatio), 1),
                                                  Math.max((int) (descImage.getIconHeight() * autoResizeRatio), 1),
                                                  Image.SCALE_DEFAULT));
            }
            
            this.setIcon(image);
            this.setIconTextGap(0);
            this.setHorizontalTextPosition(SwingConstants.LEFT);
            this.setForeground(sectorHeaderFGColor);
        } else {
            this.setIcon(null);
            //this.setForeground(fgColor); //move the below line.     
        }
        
        this.setForeground(fgColor);
        this.setBackground(bgColor);
        setForeground(topFiftyHeaderColumeTitleText);
        this.setValue(value);
        
        
        return this;
    }

    
    public void setColor() {
        bgColor = ResManager.getColor("RowBGColor_1");
        fgColor = ResManager.getColor("ColumeTitleText");
        sectorHeaderFGColor = ResManager.getColor("sectorHeaderFGColor");
        topFiftyHeaderColumeTitleText = ResManager.getColor("topFiftyHeaderColumeTitleText");
    }

    public void setFont() {
        tableHeaderFont = ResManager.getFont("SectorScreen.TableHeaderFont", autoResizeRatio);
    }
}
