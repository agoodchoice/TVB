package com.etnet.ui.singlequote.casvcm;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.storage.struct.fieldstruct.VcmTriggePeriodStruct;
import com.etnet.storage.struct.fieldstruct.VcmTriggeStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;


public class VCM_TableRowRenderer extends DefaultTableCellRenderer {

    private List<VcmTriggePeriodStruct> vcmList = null;
    private IQLabel smoothFontLabel;
    //Font font;
    Color bgColor;
    private Color evenRowBgColor = null;
    protected Font valueFont = null;

//    protected Font nameFontEN = null;
//    protected Font nameFont = null;

    
    //protected Font titleFont = null;
    protected Color textColor = null;
    private boolean isMiq = false;
    
    public VCM_TableRowRenderer() {
    	this(false);
    }
	public VCM_TableRowRenderer(boolean isMiq) {
		// TODO Auto-generated constructor stub
        super();
        this.isMiq =isMiq;
        setFont();
        setColor();
        smoothFontLabel = new IQLabel();
        smoothFontLabel.setHorizontalAlignment(IQLabel.CENTER);
	}

    public List<VcmTriggePeriodStruct> getDataAccess() {
        return this.vcmList;
    }

    public void setDataAccess(List<VcmTriggePeriodStruct> vcmList) {
        this.vcmList = vcmList;

    }
    
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        Font numberFont = null;
//       Font wordFont = null;
        if (table instanceof IQTable) {
        	IQTable t = (IQTable) table;
            numberFont = new Font(this.valueFont.getName(), this.valueFont.getStyle(),
                    (int) (this.valueFont.getSize() * t.getRatio()));
//            wordFont = new Font(this.nameFont.getName(), this.nameFont.getStyle(), (int) (this.nameFont.getSize() * t
//                    .getRatio()));
        }
        
        
        
        smoothFontLabel.setFont(numberFont);
        
        // System.err.println("----numberFont=" + numberFont);
        
        this.setHorizontalAlignment(JLabel.CENTER);
        // setBorder(row, column);
        this.setBackground(bgColor);
        this.setForeground(textColor);
        this.setValue(value);
        this.setFont(numberFont);
        return this;
    }
    



    
    public void setColor() {
        // super.setColor();
    	evenRowBgColor = ResManager.getColor("RowBGColor_2");
        bgColor = ResManager.getColor("RowBGColor_2");
        textColor = ResManager.getColor("TextColor");
    }

    public void setFont() {
        // super.setFont();
       // titleFont = ResManager.getFont("CommonChTextFont1");
        
   
//        titleFont = ResManager.getFont("Common.tableTitleFont");
      //  nameFont = ResManager.getFont("CASNameSmallFont");
       // valueFont = ResManager.getFont("CASValueSmallFont");
        //titleFont = ResManager.getFont("CommonChTextFont1");
        // nameFont = ResManager.getFont("CommonChTextFont1");
        valueFont = ResManager.getFont("SectorScreen.TableValueFont");
        // ResManager.getFont("SectorScreen.TableValueFont"
        
        if(this.isMiq) {
//            nameFont = ResManager.getFont("MiqTopRankingScreen.TableWordFont");
//            valueFont = ResManager.getFont("MiqTopRankingScreen.TableNumberFont");
            // Font plainNumberFont = ResManager.getFont("MiqTopRankingScreen.TableOrderFont");
            Font plainNumberFont = ResManager.getFont("MiqTopRankingScreen.TableNumberFont");
        	valueFont = plainNumberFont;
        }
        

    }
    
}
