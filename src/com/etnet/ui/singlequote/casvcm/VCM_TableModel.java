package com.etnet.ui.singlequote.casvcm;

import java.awt.Color;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.etnet.storage.struct.fieldstruct.VcmTriggePeriodStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.translog.Util;

public class VCM_TableModel extends AbstractTableModel {
	List<VcmTriggePeriodStruct> vcmList = null;
	
    static String[] columnNames = new String[3];
    private Color symbolColor;
    private String FOUR_BLANKSTR = "    ";
    // FuturesQuotationDataAccess dataAccess;
    private boolean isMiq = false;
    
    public VCM_TableModel() {
    	this(false);
    }
    
    public VCM_TableModel(boolean isMiq ) {
        super();
        this.setText();
        this.isMiq = isMiq;
    }
    
    public List<VcmTriggePeriodStruct> getDataAccess() {
        return this.vcmList;
    }

    public void setDataAccess(List<VcmTriggePeriodStruct> vcmList) {
    	this.vcmList = vcmList;

    }
    
	public int getRowCount() {
		if(vcmList != null) {
			return vcmList.size();
		}
		return 0;
	}

	public int getColumnCount() {
		// TODO Auto-generated method stub
		 return columnNames.length;
	}

    public String getColumnName(int i) {
    	// System.err.println(columnNames[i]);
        return columnNames[i];
        
    }
    
	public Object getValueAt(int rowIndex, int columnIndex) {
		// TODO Auto-generated method stub
		if (rowIndex >= 0 && rowIndex < vcmList.size()) {
			if(vcmList != null) {
				VcmTriggePeriodStruct record = vcmList.get(rowIndex);
				String seperate =  " - " ;
				if(this.isMiq) {
					seperate = "-";
				}
				
				Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
				
				if(columnIndex == 0) {
					String retVal = record.getStartTime() + seperate + record.getEndTime();
					return retVal;
				} else if(columnIndex == 1) {
					// Formatter formatter = Util.getDynamicFormat(value);
					String retVal = record.getRefPrice();
					if(this.isMiq) {
						retVal = Util.getDynamicDP4Price_1K_1H( record.getRefPrice());
					}
					
					return retVal;
				} else if(columnIndex == 2) {
					String upLimit = record.getUpperPrice();
					String downLimit = record.getLowPrice();
					String retVal = downLimit + seperate + upLimit + " ";

					if(this.isMiq) {
						upLimit = Util.getDynamicDP4Price_1K_1H(record.getUpperPrice());
						downLimit = Util.getDynamicDP4Price_1K_1H(record.getLowPrice());
						retVal = downLimit + seperate + upLimit;
					}
					return retVal;
				} 
			}
		}
		
		return "";
	}

    public void setText() {
    	columnNames[0] = ResManager.getText("SingleQuoteScreen.VCM0");
    	columnNames[1] = ResManager.getText("SingleQuoteScreen.VCM1");
    	columnNames[2] = ResManager.getText("SingleQuoteScreen.VCM2");
    	
    	if(!this.isMiq) {
    		columnNames[1] = ResManager.getText("SectorScreen.vcm.ReferencePrice");
    	}
    }
    
    public void setColor() {
        //symbolColor = ResManager.getColor("FutureScreen.TitleSymbolFgColor");
    }
}
