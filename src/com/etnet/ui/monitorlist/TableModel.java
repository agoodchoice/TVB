package com.etnet.ui.monitorlist;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.etnet.ui.ResManager;
import com.etnet.ui.monitorlist.bean.DataAccess;
import com.etnet.ui.monitorlist.bean.Info;
import com.etnet.ui.translog.Util;

public class TableModel extends AbstractTableModel {
    private List<String> columnNameList = new ArrayList<String>();
    private DataAccess dataAccess;
    private int allstork = 0;
    private static final String BLANK_STRING = "  ";
    private String hasCalledText = "";
    private SimpleDateFormat srcExpiryDateFormat = new SimpleDateFormat("yyyy/MM/dd");
    private SimpleDateFormat desDateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public TableModel() {
        this.setText();
    }

    public int getAllStork() {
        return allstork;
    }

    public void setAllStork(int all_stork) {
        this.allstork = all_stork;
    }

    public DataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public String getColumnName(int i) {
        return columnNameList.get(i);
    }

    public int getColumnCount() {
        return columnNameList.size();
    }

    public int getRowCount() {
        return allstork;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0) {
            Info info = dataAccess.getData(rowIndex);

            if (info != null) {
                if ((dataAccess != null) && (!dataAccess.isWarrant())) {
                    return getCBBCValue(columnIndex, info);
                } else {
                    return getWarValue(columnIndex, info);
                }
            } else
                return "";
        } else
            return "";
    }

    
    private Object getWarValue(int columnIndex, Info info) {
        switch (columnIndex) {
        case 0:
            return Util.formatCode(info.getCode());
        case 1:
            return info.getName();
        case 2:
            return Util.priceFormat(info.getNominal(), 3, Util.NORMALNEGATIVESIGN, true);
        case 3:
            return Util.priceFormat(info.getChg(), 3, Util.WITHNEGATIVESIGN, true);
        case 4:
            return Util.percentFormat(info.getPercentChg(), 3, true, false);
        case 5:
            return Util.bigNumVolumeFormat(info.getTurnover());
        case 6:
            return Util.bigNumVolumeFormat(info.getNoOfTran());
        case 7:
            return Util.priceFormat(info.getBid(), 3, Util.NORMALNEGATIVESIGN, true);
        case 8:
            return Util.priceFormat(info.getAsk(), 3, Util.NORMALNEGATIVESIGN, true);
        case 9:
            return Util.priceFormat(info.getStrikePrice(), 3, Util.NORMALNEGATIVESIGN, true);
        case 10:
            return Util.percentFormat(info.getIV(), 3, false, false);
        case 11:
            return Util.percentFormat(info.getPerMoneyness(), 3, true, false);
        case 12:
            return Util.percentFormat(info.getPercentPrem(), 3, true, false);
        case 13:
            return Util.priceFormat(info.getEGratio(), 3, Util.NORMALNEGATIVESIGN, true);
        case 14:
            return Util.percentFormat(info.getDelta(), 3, true, false);
        case 15:
            return Util.priceFormat(info.getEntitlementRatio(), 3, Util.NORMALNEGATIVESIGN, true);
        case 16:
            return Util.bigNumVolumeFormat(info.getAvailableTrDay());
        case 17:
            return Util.percentFormat(info.getPerOutQty(), 3, false, false);
        case 18:
            return Util.bigNumVolumeFormatEx(info.getOutQty());
        case 19:
            return formatExpiryDate(info.getExpiryDate()) + BLANK_STRING;
            
        case 20:
        	String val = "";
        	if(info.getInoutofRange() != null){
        		val = info.getInoutofRange() + "-";
        	}

        	if("Y".equalsIgnoreCase(info.getInoutofRange())) {
        		val = ResManager.getText("SingleQuoteScreen.InRangeFlag");
        	} else if("N".equalsIgnoreCase(info.getInoutofRange())) {
        		val = ResManager.getText("SingleQuoteScreen.OutRangeFlag");
        	}
            return  val+ BLANK_STRING;
            
        case 21:
            return Util.priceFormat(info.getPotentialReturn(), 3, Util.NORMALNEGATIVESIGN, true);
            
        case 22:
            return Util.priceFormat(info.getDistanceToStrikeRate(), 3, Util.NORMALNEGATIVESIGN, true); 
        case 23:
        	return Util.priceFormat(info.getUpperStrike(), 3, Util.NORMALNEGATIVESIGN, true);
        case 24:
             return Util.priceFormat(info.getLowerStrike(), 3, Util.NORMALNEGATIVESIGN, true);
        case 25:
        	return  Util.getCombinedPrecent(info.getDistanceToUpper() , info.getDistanceToUpperRate());
        case 26:
        	return  Util.getCombinedPrecent(info.getDistanceToLower() , info.getDistanceToLowerRate());
        	
        case 27:
            return Util.priceFormat(info.getRangeWidth(), 3, Util.NORMALNEGATIVESIGN, true);
            
            
        case 28:
            return info.getIssuerName();
        case 29:
            return Util.getWarCBBCTypeValue(info.getType());
        default:
            return "";
        }
    }

    private Object getCBBCValue(int columnIndex, Info info) {
        switch (columnIndex) {
        case 0:
            return Util.formatCode(info.getCode());
        case 1:
            return info.getName();
        case 2:
            return Util.priceFormat(info.getNominal(), 3, Util.NORMALNEGATIVESIGN, true);
        case 3:
            return Util.priceFormat(info.getChg(), 3, Util.WITHNEGATIVESIGN, true);
        case 4:
            return Util.percentFormat(info.getPercentChg(), 3, true, false);
        case 5:
            return Util.bigNumVolumeFormat(info.getTurnover());
        case 6:
            return Util.bigNumVolumeFormat(info.getNoOfTran());
        case 7:
            return Util.priceFormat(info.getBid(), 3, Util.NORMALNEGATIVESIGN, true);
        case 8:
            return Util.priceFormat(info.getAsk(), 3, Util.NORMALNEGATIVESIGN, true);
        case 9:
            return Util.priceFormat(info.getStrikePrice(), 3, Util.NORMALNEGATIVESIGN, true);
        case 10:
            return Util.priceFormat(info.getCallPrice(), 3, Util.NORMALNEGATIVESIGN, true);
        case 11: {
            List<String> codeList = dataAccess.getCalledCBBCCodelist();
            if ((codeList != null) && (info != null) && (codeList.contains(info.getCode()))) {
                return this.hasCalledText;
            }
            return Util.percentFormat(info.getPerChgToCallPrice(), 3, true, false);
        }
        case 12:
            return Util.percentFormat(info.getPercentPrem(), 3, true, false);
        case 13:
            return Util.priceFormat(info.getGRatio(), 3);
        case 14:
            return Util.bigNumVolumeFormat(info.getAvailableTrDay());
        case 15:
            return Util.percentFormat(info.getPerOutQty(), 3, false, false);
        case 16:
            return Util.bigNumVolumeFormatEx(info.getOutQty());
        case 17:
            return formatExpiryDate(info.getExpiryDate()) + BLANK_STRING;
        case 18:
            return info.getIssuerName();
        case 19:
            return Util.getWarCBBCTypeValue(info.getType());
        default:
            return "";
        }
    }

    private String formatExpiryDate(String value) {
        String expiryDate = "";
        if ((value != null) && (!value.trim().equalsIgnoreCase(""))) {
            try {
                expiryDate = desDateFormat.format(srcExpiryDateFormat.parse(value));
            } catch (ParseException e) {
                System.out.println("ExpiryDate format err ! ");
            }
        }
        return expiryDate;
    }

    /**
     * Accord to current language getting column name.
     */
    public void setText() {
        columnNameList.clear();
        columnNameList.add(ResManager.getText("MonitorListScreen.Code"));
        columnNameList.add(ResManager.getText("MonitorListScreen.Name"));

        columnNameList.add(ResManager.getText("MonitorListScreen.Nominal"));
        columnNameList.add(ResManager.getText("MonitorListScreen.Chg"));
        columnNameList.add(ResManager.getText("MonitorListScreen.PercentChg"));
        columnNameList.add(ResManager.getText("MonitorListScreen.Turnover"));
        columnNameList.add(ResManager.getText("MonitorListScreen.NoOfTran"));

        columnNameList.add(ResManager.getText("MonitorListScreen.Bid"));
        columnNameList.add(ResManager.getText("MonitorListScreen.Ask"));
        columnNameList.add(ResManager.getText("MonitorListScreen.StrikePrice"));

        if ((dataAccess != null) && (!dataAccess.isWarrant())) {
            columnNameList.add(ResManager.getText("MonitorListScreen.CallPrice"));
            columnNameList.add(ResManager.getText("MonitorListScreen.PerChgToCallPrice"));
        } else {
            columnNameList.add(ResManager.getText("MonitorListScreen.PercentIV"));
            columnNameList.add(ResManager.getText("MonitorListScreen.PercentMoneyness"));
        }

        columnNameList.add(ResManager.getText("MonitorListScreen.PercentPremium"));
        if ((dataAccess != null) && (!dataAccess.isWarrant())) {
            columnNameList.add(ResManager.getText("MonitorListScreen.GRatio"));
        } else {
            columnNameList.add(ResManager.getText("MonitorListScreen.EGRatio"));
            columnNameList.add(ResManager.getText("MonitorListScreen.Delta"));
            columnNameList.add(ResManager.getText("MonitorListScreen.EntitlementRatio"));
        }
        columnNameList.add(ResManager.getText("MonitorListScreen.AvailableTrDay"));
        columnNameList.add(ResManager.getText("MonitorListScreen.PercentOutQty"));
        columnNameList.add(ResManager.getText("MonitorListScreen.OutQty"));
        columnNameList.add(ResManager.getText("MonitorListScreen.ExpiryDate"));
        if ((dataAccess != null) && (dataAccess.isWarrant())) {
			columnNameList.add(ResManager.getText("SingleQuoteScreen.InoutofRange"));
			columnNameList.add(ResManager.getText("SingleQuoteScreen.PotentialReturn"));			
			columnNameList.add(ResManager.getText("SingleQuoteScreen.DistanceToStrike"));
			columnNameList.add(ResManager.getText("SingleQuoteScreen.UpperStrike"));
			
			columnNameList.add(ResManager.getText("SingleQuoteScreen.LowerStrike"));
			columnNameList.add(ResManager.getText("SingleQuoteScreen.DistanceToUpperPercent2"));
			columnNameList.add(ResManager.getText("SingleQuoteScreen.DistanceToLowerPercent2"));
			columnNameList.add(ResManager.getText("SingleQuoteScreen.RangeWidth"));   	

        }
        
        columnNameList.add(ResManager.getText("MonitorListScreen.Issuer"));
        columnNameList.add(ResManager.getText("MonitorListScreen.Type"));
        hasCalledText = ResManager.getText("MonitorListScreen.HasCalled");

        this.fireTableRowsUpdated(-1, -1);
    }
}