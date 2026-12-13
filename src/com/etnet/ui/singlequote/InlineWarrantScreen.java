package com.etnet.ui.singlequote;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;


public class InlineWarrantScreen extends com.etnet.ui.comm.Screen {

    //String code = "47060";
    String underlyingCode  = "HSIS.HSI";
    String inlineCode  = "47060";
    
    public Double underlyingCodeNominal;
    public Double upperStrike;
    public Double lowerStrike;
    public Double strikeDistanceToRangeRate;
    public String isInTheRange;

    //private static int Ahfttatus = 0; // 0 ---> T maket; 1 ---> T+1 market
    // private static CommandController commandController = null;
    InlineWarrantPopup popup = null;
    
    List<String> inlineFields;
    {
    	inlineFields = new ArrayList<String>(1);
    	inlineFields.add(ResManager.getFieldID("S_Code"));
    	inlineFields.add(ResManager.getFieldID("D_UpperStrikePrice"));
    	inlineFields.add(ResManager.getFieldID("D_LowerStrikePrice"));
    	
    	inlineFields.add(ResManager.getFieldID("D_StrikeDistanceRate"));
    	inlineFields.add(ResManager.getFieldID("D_isInTheRange"));
    }

    List<String> underlyingFields =new ArrayList<String>(1);
    {
    	underlyingFields.add(ResManager.getFieldID("S_Code"));
    	underlyingFields.add(ResManager.getFieldID("QOD_Nominal"));
    }
    
    public void active(InlineWarrantPopup popup) {
    	this.popup = popup;
        requestData();
    }

    public void inactive() {
    	// System.err.println("------- InlineWarrantScreen.inactive() is called....");
        this.clearRequest();
        this.clearData();
        underlyingCode = null;
        inlineCode = null;
        
    }

    public void clearData() {
        underlyingCodeNominal = null;
        upperStrike = null;
        lowerStrike = null;
        strikeDistanceToRangeRate = null;
        isInTheRange = null;
    }

    
    public void setCode(String underlyingCode, String inlineCode) {
    	// System.err.println("------- InlineWarrantScreen.setCode() is called....");
    	this.clearRequest();
    	this.clearData();
    	this.underlyingCode = underlyingCode;
    	this.inlineCode = inlineCode;
    	// this.active(this.popup);
    }
    
    public void clearRequest() {
        if ((commandController == null) || (this.inlineCode == null) || (this.inlineCode.trim().length() == 0)) {
            return;
        }
        
        if(underlyingCode != null){
        	commandController.unSubscribeCode(this.underlyingCode, underlyingFields, this);
        }
        
        if(inlineCode != null){
        	commandController.unSubscribeCode(this.inlineCode, inlineFields, this);
        }                
    }

    public void requestData() {
        // CommandController commandController = IndexBarScreen.this.getCommandController();
    	if(commandController == null) {
    		commandController = CommandController.getInstance();
    	}
    	
        if ((commandController == null) || (this.underlyingCode == null) || (this.inlineCode == null)) {
            return;
        }

        //String commandType = Sender.COMMAND_ADD_BOTH;
        String commandType = Sender.COMMAND_ADD_SNAPSHOT;
        //commandController.subscribeCode(this.code, fields, this);
        if(underlyingCode != null) {
        	//  Sender.COMMAND_ADD_SNAPSHOT;
        	commandController.subscribeCode(this.underlyingCode, underlyingFields, this,commandType);
        }
        
        if(inlineCode != null) {
        	commandController.subscribeCode(this.inlineCode, inlineFields, this,commandType);
        }   
        
    }

    private Object getValue(Map<String, Object> resultMap, String key){
    	Object value = resultMap.get(ResManager.getFieldID(key));
    	return value;
    }
    
    public synchronized void update(DataStruct dataStruct) {
        try {
            QuoteQueue queue = (QuoteQueue) dataStruct;
            QuoteStruct struct = queue.getStruct(0);
            String code = struct.getCode();
            boolean isSnapshot = queue.isSnapShot();
            // System.out.println("CODE:"+ struct.getCode());
            Map<String, Object> resultMap = struct.getFieldValueMap();
            
            for(Map.Entry<String, Object> entry : resultMap.entrySet()) {
                String mapKey = entry.getKey();
                //String mapValue = entry.getValue();
                if(code.equals(this.inlineCode)) {
	                if(ResManager.getFieldID("D_UpperStrikePrice").equals(mapKey)) {
	                	upperStrike = (Double)entry.getValue();
	                } else if(ResManager.getFieldID("D_LowerStrikePrice").equals(mapKey)) {
	                	lowerStrike = (Double)entry.getValue();
	                } else if(ResManager.getFieldID("D_StrikeDistanceRate").equals(mapKey)) {
	                	strikeDistanceToRangeRate = (Double)entry.getValue();
	                } else if(ResManager.getFieldID("D_isInTheRange").equals(mapKey)) {
	                	isInTheRange = (String)entry.getValue();
	                }
                }else if(code.equals(this.underlyingCode)) {
	                if(ResManager.getFieldID("QOD_Nominal").equals(mapKey)) {
	                		underlyingCodeNominal = (Double)entry.getValue();
	                } 
            	}
                
             //   System.err.println( "mapKey=" + mapKey + "\t value=" + entry.getValue());
            }
            
//            System.err.println("underlyingCodeNominal=" + underlyingCodeNominal 
//            		+"\t upperStrike=" + upperStrike 
//            		+"\t isSnapshot=" + isSnapshot);
            
            //if((underlyingCodeNominal != null && upperStrike!= null) && isSnapshot)
            {
            	this.popup.setParameters(underlyingCodeNominal, upperStrike, lowerStrike, strikeDistanceToRangeRate, isInTheRange);
            }
            
            
        } catch (Exception e) {
            System.out.println("IndexBarScreen - AHFTStatusScreenProvider update - e: " + e.getMessage());
        }
        
        
    }
    

}