package com.etnet.ui.util;

import java.text.DecimalFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.etnet.ui.ResManager;

public class Formatter {
    public static String getFixedLenStr(String oldStr, String fixedStr, int lenght) {
        String result = oldStr;
        if (oldStr == null) {
            return "";
        }

        int originalLen = oldStr.length();
        for (int i = originalLen; i < lenght; i++) {
            result = fixedStr + result;
        }
        return result;
    }

    public static String formatLongWithBMK(Long value) {
        if ((value == null) || (value == Long.MIN_VALUE)) {
            return "";
        }

        String intNewFormat = null;
        if (value > 999999999)
            intNewFormat = formatDecimal((double) value / 1000000000, 1) + "B";
        else if (value > 999999) {
            double newint = (double) value / 1000000;
            intNewFormat = formatDecimal(newint, 3);
            if (intNewFormat.length() > 3) {
                intNewFormat = formatDecimal(newint, 2);
                if (intNewFormat.length() > 3)
                    intNewFormat = formatDecimal(newint, 1);
            }
            intNewFormat += "M";
        } else if (value > 9999)
            intNewFormat = formatDecimal((double) value / 1000, 0) + "K";
        else
            intNewFormat = formatDecimal(value, 0);
        return intNewFormat;
    }

    private static String formatPrice(String price, int decimalNumber){

        if(price != null && price.length() > 0){
            int dotIndex = price.lastIndexOf('.');
            if(dotIndex < 0){
                price += ".";
                dotIndex = price.lastIndexOf('.');
            }
            
            int length  = price.length();
            int howManyZenoShouldAdd = length-dotIndex - 1;
            for(int i = 0; i < decimalNumber - howManyZenoShouldAdd; i++){
                price += "0"; 
            }
        }
        
        return price;
   }
    
    public static void main(String[] argv){
    	formatLongWithUnit4CutZero(0, 10000000000l);
    	formatLongWithUnit4CutZero(0, 12000000000l);
    	formatLongWithUnit4CutZero(0, 12300000000l);
    }
    
    public static String[] formatLongWithUnit4CutZero(int language, Long value) {
    	String[] result = formatLongWithUnit(language, value);
    	
    	// System.err.println("Step01: result[0]=" + result[0] +"\t result[1]=" + result[1]);
    	
    	int dotIndex = result[0].lastIndexOf('.');
    	if(dotIndex>0){
	    	int length = result[0].length();
	    	int i;
	    	for(i = length-1; i > 0; i--){
	    	//	 System.err.println("result[0].charAt(i)=" + result[0].charAt(i)  + "\t i=" + i);
	    		
	    		
	    		if(result[0].charAt(i) == '.'){
	    			// i--;
	    			break;
	    		}
	    		
	    		if(result[0].charAt(i) != '0'){
	    			i++;
	    			break;
	    		}

	    	}
	    	result[0] = result[0].substring(0, i);
    	}
    	
    	
//    	if(result[0].indexOf(".")>=0){
//    		result[0] = result[0].split("\\.")[0];
//    	}
    	
    	// System.err.println("Step02:  result[0]=" + result[0] +"\t result[1]=" + result[1]);
    	
    	return result;
    }

    
    public static String[] formatLongWithUnit(int language, Long value) {
        // String[] str = new String[2];
        String[] str = new String[] { "", "" };

        if ((value == null) || (value == Long.MIN_VALUE)) {
            return str;
        }

        String unitWan[] = { "M", "\u4E07", "\u842C" };
        String unitYi[] = { "B", "\u4EBF", "\u5104" };
        int unitInd;

        if (language == ResManager.ENG) {
            unitInd = 0;
        } else if (language == ResManager.SC) {
            unitInd = 1;
        } else if (language == ResManager.TC) {
            unitInd = 2;
        } else {
            str[0] = formatDecimal(value, 0);
            return str;
        }

        String unitValue = "";
        String unit = "";

        if (language == ResManager.ENG) {
            if (value > 999999999) {
                double newint = (double) value / 1000000000;
                unitValue = formatDecimal(newint, 3);

                if (unitValue.length() > 7)
                    unitValue = formatDecimal(newint, 2);

                unit = unitYi[unitInd];
            } else if (value > 999999) {
                double newint = (double) value / 1000000;
                unitValue = formatDecimal(newint, 3);

                if (unitValue.length() > 7)
                    unitValue = formatDecimal(newint, 2);

                unit = unitWan[unitInd];
            } else {
                unitValue = formatDecimal(value, 0);
                // unitValue = formatDecimalWithComma(value);
                unit = "";
            }
            str[0] = unitValue;
            str[1] = unit;
            return str;
        }

        if (value > 99999999) {
            double newint = (double) value / 100000000;
            unitValue = formatDecimal(newint, 2);
            unit = unitYi[unitInd];
        } else if (value > 9999) {
            double newint = (double) value / 10000;
            unitValue = formatDecimal(newint, 2);
            unit = unitWan[unitInd];
        } else {
            unitValue = formatDecimal(value, 0);
            // unitValue = formatDecimalWithComma(value);
            unit = "";
        }
        str[0] = unitValue;
        str[1] = unit;

        // System.err.println("unitWan=" + Arrays.asList(unitWan));
        // System.err.println("unitYi=" + Arrays.asList(unitYi));

        return str;
    }

    public static String[] formatMIQLongWithUnit(int language, Long value) {
        // String[] str = new String[2];
        String[] str = new String[] { "", "" };

        if ((value == null) || (value == Long.MIN_VALUE)) {
            return str;
        }

        String unitWan[] = { "M", "\u4E07", "\u842C" };
        String unitYi[] = { "B", "\u4EBF", "\u5104" };
        int unitInd;

        if (language == ResManager.ENG) {
            unitInd = 0;
        } else if (language == ResManager.SC) {
            unitInd = 1;
        } else if (language == ResManager.TC) {
            unitInd = 2;
        } else {
            str[0] = formatDecimal(value, 0);
            return str;
        }

        String unitValue = "";
        String unit = "";

        if (language == ResManager.ENG) {
            if (value > 999999999) {
                double newint = (double) value / 1000000000;
                unitValue = formatDecimal(newint, 2);

                if (unitValue.length() > 7)
                    unitValue = formatDecimal(newint, 1);

                unit = unitYi[unitInd];
            } else if (value > 999999) {
                double newint = (double) value / 1000000;
                unitValue = formatDecimal(newint, 2);

                if (unitValue.length() > 7)
                    unitValue = formatDecimal(newint, 1);

                unit = unitWan[unitInd];
            } else {
                unitValue = formatDecimal(value, 0);
                // unitValue = formatDecimalWithComma(value);
                unit = "";
            }
            str[0] = unitValue;
            str[1] = unit;
            return str;
        }

        if (value > 99999999) {
            double newint = (double) value / 100000000;
            unitValue = formatDecimal(newint, 2);
            unit = unitYi[unitInd];
        } else if (value > 9999) {
            double newint = (double) value / 10000;
            unitValue = formatDecimal(newint, 2);
            unit = unitWan[unitInd];
        } else {
            unitValue = formatDecimal(value, 0);
            // unitValue = formatDecimalWithComma(value);
            unit = "";
        }
        str[0] = unitValue;
        str[1] = unit;

        return str;
    }

    // public static String formatDoubleWithUnit(int language, Double largeint)

    public static String formatDoubleWithUnit(int language, Double largeint) {

        if (largeint == Double.NaN)
            return "";

        String unitWan[] = { "M", "\u4E07", "\u842C" };
        String unitYi[] = { "B", "\u4EBF", "\u5104" };
        int unitInd;

        if (language == ResManager.ENG) {
            unitInd = 0;
        } else if (language == ResManager.SC) {
            unitInd = 1;
        } else if (language == ResManager.TC) {
            unitInd = 2;
        } else {
            return formatDecimal(largeint, 0);
        }

        String intNewFormat = null;

        if (language == ResManager.ENG) {
            if (largeint > 999999999) {
                double newint = (double) largeint / 1000000000;
                intNewFormat = formatDecimal(newint, 3);
                if (intNewFormat.length() > 7)
                    intNewFormat = formatDecimal(newint, 2);
                intNewFormat += unitYi[unitInd];
            } else if (largeint > 999999) {
                double newint = (double) largeint / 1000000;
                intNewFormat = formatDecimal(newint, 3);
                if (intNewFormat.length() > 7)
                    intNewFormat = formatDecimal(newint, 2);
                intNewFormat += unitWan[unitInd];
                ;
            } else
                intNewFormat = formatDecimal(largeint, 0);
            return intNewFormat;
        }

        if (largeint > 99999999) {
            double newint = (double) largeint / 100000000;
            intNewFormat = formatDecimal(newint, 3);
            intNewFormat += unitYi[unitInd];
        } else if (largeint > 9999) {
            double newint = (double) largeint / 10000;
            intNewFormat = formatDecimal(newint, 3);
            intNewFormat += unitWan[unitInd];
        } else
            intNewFormat = formatDecimal(largeint, 0);
        return intNewFormat;
    }

    public static String formatDecimal(String str, int noOfDecimal) {
        if ((str == null) || (str.trim().equals(""))) {
            return "";
        } else {
            double d = Converter.stringToDouble(str);
            return Formatter.formatDecimal(d, noOfDecimal);
        }
    }

    public static String formatDecimal(Double value, int noOfDecimal) {
        if ((value == null) || (value == Double.NaN)) {
            return "";
        } else {
            return Formatter.formatDecimal(value.doubleValue(), noOfDecimal);
        }
    }

    // public static String formatDecimalWithComma(long l) {
    // String pattern = ",###";
    // DecimalFormat decimalformat = new DecimalFormat(pattern);
    //
    // return decimalformat.format(l);
    // }

    public static String formatDecimal(double d, int noOfDecimal) {
        String pattern = null;
        DecimalFormat decimalformat = null;

        if (Double.isNaN(d) || Double.isInfinite(d) || noOfDecimal < 0)
            return null;
        else if (noOfDecimal == 0)
            return String.valueOf(Math.round(d));
        else {
            switch (noOfDecimal) {
            case 1:
                pattern = "###0.0";
                break;
            case 2:
                pattern = "###0.00";
                break;
            case 3:
                pattern = "###0.000";
                break;
            case 4:
                pattern = "###0.0000";
                break;
            case 8:
                pattern = "###0.00000000";
                break;
            default:
                pattern = null;
                break;
            }

            if (pattern != null) {
                decimalformat = new DecimalFormat(pattern);
                return decimalformat.format(d);
            }
            return null;
        }
    }

    public static String formatLong(Long value) {
        if (value == null)
            return "";
        else
            return value.toString();
    }

    public static String formatBrokerCode(String code) {
        if (code.length() < 4) {
            int size = 4 - code.length();
            for (int i = 0; i < size; i++) {
                code = "0" + code;
            }
        }
        return code;
    }

    public static String format5DigitCode(String code) {
        if (code.length() < 5) {
            int size = 5 - code.length();
            for (int i = 0; i < size; i++) {
                code = "0" + code;
            }
        }
        return code;
    }

    public static String getNumberOfShareDisplay(String numofShares) {
        String result = numofShares;

        if (!"".equals(numofShares.trim()) && (isNumeric(numofShares))) {
            try {
                long l = Long.parseLong(numofShares);
                // System.out.println("long l = " + l);
                result = getNumberOfShareDisplay(l);
            } catch (NumberFormatException nfe) {
                System.out.println("NumberFormatException: " + nfe.getMessage());
                result = "";
            }
        } else {
            result = "";
        }

        return result;

    }

    public static String getNumberOfShareDisplay(final long numofShares) {
        double tempint64;
        long temp, temp2, temp3;
        String buf;
        if (numofShares > 9949999999D) {
            tempint64 = numofShares / 1000000000;
            temp = (long) tempint64; // 10 ~ 999
            tempint64 = numofShares / 100000000;
            temp2 = (long) tempint64; // 100 ~ 9999
            temp3 = temp2 - temp * 10; // 0 ~ 9
            if (temp3 >= 5)
                temp++;
            buf = String.format("%3dB", temp);
        } else if (numofShares > 999499999) {
            tempint64 = numofShares / 100000000;
            temp = (long) tempint64; // 0 ~ 99
            tempint64 = numofShares / 10000000;
            temp2 = (long) tempint64; // 10 ~ 999
            temp3 = temp2 - temp * 10; // 0 ~ 9
            if (temp3 >= 5)
                temp++;
            temp2 = temp / 10;
            temp3 = temp % 10;
            buf = String.format("%1d.%01dB", temp2, temp3);
        } else if (numofShares > 9949999) {
            tempint64 = numofShares / 1000000;
            temp = (long) tempint64; // 10 ~ 999
            tempint64 = numofShares / 100000;
            temp2 = (long) tempint64; // 100 ~ 9999
            temp3 = temp2 - temp * 10; // 0 ~ 9
            if (temp3 >= 5)
                temp++;
            buf = String.format("%3dM", temp);
        } else if (numofShares > 999499) {
            tempint64 = numofShares / 100000;
            temp = (long) tempint64; // 0 ~ 99
            tempint64 = numofShares / 10000;
            temp2 = (long) tempint64; // 10 ~ 999
            temp3 = temp2 - temp * 10; // 0 ~ 9
            if (temp3 >= 5)
                temp++;
            temp2 = temp / 10;
            temp3 = temp % 10;
            buf = String.format("%1d.%01dM", temp2, temp3);
        } else if (numofShares > 9999) {
            tempint64 = numofShares / 1000;
            temp = (long) tempint64; // 0 ~ 99
            tempint64 = numofShares / 100;
            temp2 = (long) tempint64; // 10 ~ 999
            temp3 = temp2 - temp * 10; // 0 ~ 9
            if (temp3 >= 5)
                temp++;
            buf = String.format("%3dK", temp);
        } else if (numofShares > 0) {
            buf = String.format("%4d", (short) numofShares);
        } else {
            buf = "    ";
        }

        return buf;
    }

    public static String formatLongWithBMK(String value) {
        String result = "";

        try {
            Long l = Long.parseLong(value);
            // System.out.println("long l = " + l);
            result = formatLongWithBMK(l);
        } catch (NumberFormatException nfe) {
            System.out.println("NumberFormatException: " + nfe.getMessage());
        }

        return result;
    }

    public static boolean isNumeric(String str) {
        // Pattern pattern = Pattern.compile("([0-9]|,)*[.]?[0-9]*");
        Pattern p = Pattern.compile("[-]?[0-9]+");
        Matcher isNum = p.matcher(str);
        if (isNum.matches()) {
            return true;
        }
        return false;
    }

    public static String getNumberOfOrderDisplay(String numOfOrder) {
        String result = numOfOrder;
        if (!"".equals(numOfOrder.trim()) && (isNumeric(numOfOrder))) {
            // if (!"".equals(numOfOrder.trim()) && (isNumeric(numOfOrder) || numOfOrder.indexOf("-")==0)) {
            // // has improved by using isNumberic() to check negative numeric case
            try {
                long l = Long.parseLong(numOfOrder);
                // System.out.println("long l = " + l);
                result = getNumberOfOrderDisplay(l);
            } catch (NumberFormatException nfe) {
                System.out.println("NumberFormatException: " + nfe.getMessage());
                result = "";
            }
        } else {
            result = "";
        }

        return result;

    }

    public static String getNumberOfOrderDisplay(final long numOfOrder) {
        String buf;
        if (numOfOrder > 0) {
            if (numOfOrder <= 999) {
                buf = String.format("%3d", (long) numOfOrder); // 0 to 999 -> 0 to 999
            } else if (numOfOrder <= 9949) {
                if ((numOfOrder % 100) > 49)
                    buf = String.format("%2dH", (long) numOfOrder / 100 + 1); // 1000 to 9949 -> 10H to 99H
                else
                    buf = String.format("%2dH", (long) numOfOrder / 100);
            } else if (numOfOrder <= 99499) {
                if ((numOfOrder % 1000) > 499)
                    // if ((numOfOrder % 100) > 49)
                    buf = String.format("%2dK", (long) numOfOrder / 1000 + 1); // 9950 to 99499 -> 10K to 99K
                else
                    buf = String.format("%2dK", (long) numOfOrder / 1000);
            } else {
                buf = ">9K";
            }
        } else {
            buf = "   ";
        }

        return buf;
    }

}
