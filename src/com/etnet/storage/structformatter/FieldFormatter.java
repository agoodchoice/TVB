package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.fieldstruct.FieldInfoList;
import com.etnet.storage.struct.fieldstruct.FieldInfoStruct;

/**
 * @classname : FieldFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-5-17
 */
public abstract class FieldFormatter implements Formatter {
    protected String field;
    protected String dataField;
    protected String code;

    public synchronized Object formatData(String code, String field, Object value) {
        Object struct = null;
        this.field = field;
        this.code = code;
        if (value == null)
            return null;
        if (value instanceof List) {
            // format the data from HS
            // struct = formatList((List) value);
            try {
                struct = formatList((List) value);
            } catch (java.lang.NumberFormatException e) {
                // TODO: handle exception which don't display
            }

        } else {
            // format the data from SS
            FieldInfoList valueList = (FieldInfoList) value;
            List<FieldInfoStruct> list = valueList.getList();
            for (int i = 0; i < list.size(); i++) {
                FieldInfoStruct valueStruct = list.get(i);
                String string = valueStruct.getValue();
                
                this.dataField = valueStruct.getField();
                if (!string.trim().equals("")) {
                    try {
                        // System.err.println("FieldFormatter,pt2 string=" + string + "\t dataField=" + dataField);
                        struct = formatString(string);
                    } catch (java.lang.Exception e) {
                        Parameters.printException(e.toString() + "\t code=" + code + "\t fieldID=" + field
                                + "\t value=" + string);
                        // e.printStackTrace();
                        // TODO: handle exception
                    }
                } else {
                    // Handle "Clear Screen" for Future AHFT screens/panels
                    // struct = new String("-1");
                    // struct = formatString(-9999);
                    try {
                        String clearText = "";
                        String[] checkAHFTcode = code.split("\\.");
                        if (checkAHFTcode.length == 2 && DataLoadScreen.isAHFTIndex(checkAHFTcode[0])) {
                            // System.err.println("FieldFormatter,pt6 code=" + code);
                            if (StaticConst.FIELDID_OPEN.equals(field) // Open (54) (DoubleFormatter)
                                    || StaticConst.FIELDID_HIGH.equals(field) // High(41)
                                    || StaticConst.FIELDID_LOW.equals(field) // Low(42)
                                    || StaticConst.FIELDID_CLOSE.equals(field) // Prev Close(49) (DoubleFormatter)
                                    || StaticConst.FIELDID_NOMINAL.equals(field) // Nonimal(34) (DoubleFormatter)
                                    || StaticConst.FIELDID_PERCHANGE.equals(field) // %Change(36) (DoubleFormatter)
                                    || StaticConst.FIELDID_CHANGE.equals(field) // Change(40) (DoubleFormatter)
                                    || StaticConst.FIELDID_PREFIXGBNAME.equals(field) // PrefixGBName(315)
                                    || StaticConst.FIELDID_IEP.equals(field) // IEP(50)
                                    || StaticConst.FIELDID_IEV.equals(field) // IEV(51)
                            ) {
                                struct = formatString(clearText);
                            }
                        } else if (StaticConst.FIELDID_PREFIXGBNAME.equals(field)
                                || StaticConst.FIELDID_IEP.equals(field) || StaticConst.FIELDID_IEV.equals(field)) {
                            struct = formatString(clearText);
                        } else if (StaticConst.FIELDID_CAS_DIRECTION.equals(field)
                        		|| StaticConst.FIELDID_CAS_REF_PRCIE.equals(field)
                        		|| StaticConst.FIELDID_CAS_BALANCE_QTY.equals(field)){
                        	struct = formatString(string);
                        	
//                        	System.err.println( "string=" +  string +"\t string.length=" +  string.length() 
//                        	+"\t struct=" + struct +"\t struct.length=" + struct.toString().length());
                        } else if (StaticConst.FIELDID_POS_Status.equals(field)
                        		|| StaticConst.FIELDID_CAS_Status.equals(field)
                        		|| StaticConst.FIELDID_POS_RefPrc.equals(field)
                        		|| StaticConst.FIELDID_POS_BidPriceUpperLimit.equals(field)
                        		|| StaticConst.FIELDID_POS_BidPriceLowerLimit.equals(field) 
                				|| StaticConst.FIELDID_POS_AskPriceUpperLimit.equals(field)
								|| StaticConst.FIELDID_POS_AskPriceLowerLimit.equals(field)) {
                        	struct = formatString(string);
                        	
//                        	System.err.println( "string=" +  string +"\t string.length=" +  string.length() 
//                        	+"\t struct=" + struct +"\t struct.length=" + struct.toString().length());
                        }
                        
                        
                    } catch (java.lang.StringIndexOutOfBoundsException e) {
                        // TODO: handle exception
                    }
                }
            }
        }
        return struct;
    }

    /** Format the data from SS */
    public abstract Object formatString(String value);

    /** Format the data from HS */
    public abstract Object formatList(List<String> value);

}
