package com.etnet.ui.translog;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.Border;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.storage.staticdata.BrokerSrchStruct;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.IndexBaseInfo;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.StockInfo;
import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQOptionPane;
import com.etnet.ui.componets.ScalePanel;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.futures.futuresquotation.bean.SingleFutureListInfo;
import com.etnet.ui.futures.options.bean.SingleOptionListInfo;
import com.etnet.ui.singlequote.casvcm.CASVCMTabPanel.CASVCMType;
import com.etnet.ui.formatter.Formatter;


/**
 * this class define some common data and methods
 * 
 * @author larry
 */
public class Util {
    public static final String SPACE = " ";
    public static boolean DEBUGMODE = false;
    public static final String COMMANDTYPE_SNAPSHOT = "1";
    
    public static long BLOCKTRADENUM = 1000000000;
    public static long BLOCKTRADENUM_EX = 1000000000;

    public static final double SPLIT_PRICE_1K = 999.999d;
    public static final double SPLIT_PRICE_1H = 99.999d;
    
    public static final String ASHARE_SH = "SH.";
    public static final String ASHARE_SZ = "SZ.";

    public static double FILLSIZE[][] = { { TableLayout.FILL }, { TableLayout.FILL } };

    public static String getDynamicDP4Price_1K_1H(Object value) {
    	String retVal = "";
    	
    	if (value != null && value instanceof String){
    		String string = (String) value;
    		retVal = string;
    		string = string.replaceAll(",", "");
    		string = string.replaceAll(" ", "");
    		
    		try {
    			value = Double.valueOf(string);
    		} catch(Exception e) {
    			e.printStackTrace();
    		}
    	}
    	
        if (value != null && value instanceof Double) {
        	Formatter format = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
            double data = (Double) value;
            if (data > Util.SPLIT_PRICE_1K) {
            	format = FormatterFactory.getFormatter(FormatterFactory.PRICE_1_DECIMAL);
            }else if (data > Util.SPLIT_PRICE_1H) {
            	format = FormatterFactory.getFormatter(FormatterFactory.PRICE_2_DECIMAL);
            }
            
            retVal = format.format(value);
        }
        return retVal;
    }
    
    public static int getFontHeight(Font font){
    	int  hgt = font.getSize();
    	if(IQClient.PARENT_FRAME.getGraphics() != null){
	        FontMetrics metrics = IQClient.PARENT_FRAME.getGraphics().getFontMetrics(font);
	        hgt = metrics.getHeight();
    	}
        return hgt;
    }
    
    public static int getFontWidth(Font font){
        int  hgt = font.getSize();
        if(IQClient.PARENT_FRAME.getGraphics() != null){
            FontMetrics metrics = IQClient.PARENT_FRAME.getGraphics().getFontMetrics(font);
            hgt = metrics.getWidths()[0];
        }
        return hgt;
    }
    
    
    /**
     * @return
     */
    public static Double parseRate_Chris(String text) {
        if ((text != null) && (!text.trim().equals(""))) {
            int pos = text.indexOf("|");
            if (pos >= 0) {
                String rateStr = text.substring(0, pos);
                String rateWeightStr = text.substring(pos + 1);
                Double rate = Double.parseDouble(rateStr);
                Double rateWeight = Double.parseDouble(rateWeightStr);
                return rate / rateWeight;
            }
        }
        return null;
    }

    public static Long parseFormatedNumber(String numStr) {
        if (numStr == null || numStr.equals("")) {
            return null;
        }

        numStr = numStr.toUpperCase();
        Long retLong = null;
        try {
            if (numStr.endsWith("K")) {
                retLong = (long) (Double.parseDouble(numStr.substring(0, numStr.length() - 1)) * 1000);
            } else if (numStr.endsWith("M")) {
                retLong = (long) (Double.parseDouble(numStr.substring(0, numStr.length() - 1)) * 1000000);
            } else if (numStr.endsWith("B")) {
                retLong = (long) (Double.parseDouble(numStr.substring(0, numStr.length() - 1)) * 1000000000);
            } else {
                retLong = Long.parseLong(numStr);
            }
        } catch (NumberFormatException e) {
            System.err.println("wrong number:" + numStr);
        }
        return retLong;
    }

    public static void changeBlockTradeNum(long newNum) {
        BLOCKTRADENUM = newNum * 1000;
        BLOCKTRADENUM_EX = newNum;
    }

    public static int showYesNoOptionDialog(Component parentComponent, String message) {
        String[] options = { ResManager.getText("ConfirmDialog.Yes"), ResManager.getText("ConfirmDialog.No") };
        String title = ResManager.getText("ConfirmDialog.Option");
        return IQOptionPane.showOptionDialog(parentComponent, message, title, JOptionPane.YES_NO_OPTION,
                                             JOptionPane.QUESTION_MESSAGE, null, options, JOptionPane.YES_OPTION);
    }

    public static int showOkCancelOptionDialog(Component parentComponent, String message) {
        String[] options = { ResManager.getText("ConfirmDialog.Ok"), ResManager.getText("ConfirmDialog.Cancel") };
        String title = ResManager.getText("ConfirmDialog.Option");
        return IQOptionPane.showOptionDialog(parentComponent, message, title, JOptionPane.OK_CANCEL_OPTION,
                                             JOptionPane.QUESTION_MESSAGE, null, options, JOptionPane.OK_OPTION);
    }

    public static int showYesNoCancelOptionDialog(Component parentComponent, String message) {
        String[] options = { ResManager.getText("ConfirmDialog.Yes"), ResManager.getText("ConfirmDialog.No"),
                ResManager.getText("ConfirmDialog.Cancel") };
        String title = ResManager.getText("ConfirmDialog.Option");
        return IQOptionPane.showOptionDialog(parentComponent, message, title, JOptionPane.YES_NO_CANCEL_OPTION,
                                             JOptionPane.QUESTION_MESSAGE, null, options, JOptionPane.YES_OPTION);
    }

    public static void showMessageDialog(Component parentComponent, String message) {
        String[] options = { ResManager.getText("ConfirmDialog.Ok") };
        String title = ResManager.getText("ConfirmDialog.Message");
        IQOptionPane.showOptionDialog(parentComponent, message, title, JOptionPane.INFORMATION_MESSAGE,
                                      JOptionPane.INFORMATION_MESSAGE, null, options, JOptionPane.OK_OPTION);
    }
    
    // Setting column width with integer array
    public static void setColumnWidth(JTable table, int[] width) {
    	
//    	System.err.println("setColumnWidth is called!-----55555");
    	
        for (int i = 0; i < width.length; i++) {
            TableColumnModel colModel = table.getColumnModel();
            if (colModel.getColumnCount() > i){
                colModel.getColumn(i).setPreferredWidth(width[i]);
//            	System.err.println("  aaaaaaaaaaaaaa--------" +"=== " + width[i]);
            }
            else {
                return;
            }
        }
    }

    // Setting column width with integer array
    public static void setColumnWidthbyRatio(JTable table, int[] width, double ratio) {
        for (int i = 0; i < width.length; i++) {
            TableColumnModel colModel = table.getColumnModel();
            if (colModel.getColumnCount() > i) {
                if (ratio > 1)
                    colModel.getColumn(i).setPreferredWidth((int) (width[i] * ratio));
                else
                    colModel.getColumn(i).setPreferredWidth(width[i]);
            } else {
                return;
            }
        }
    }

    public static int[] getColumnWidth(JTable table) {
        int[] retArray = new int[table.getColumnCount()];
        TableColumnModel model = table.getColumnModel();
        for (int i = 0; i < retArray.length; i++) {
            TableColumn tc = model.getColumn(i);
            retArray[i] = tc.getWidth();
        }
        return retArray;
    }

    public static Border createTitleBarBorder() {
        Border border_01 = BorderFactory.createMatteBorder(0, 0, 1, 0, Color.WHITE);
        Border border_02 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(163, 163, 163));
        Border border_03 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(213, 211, 215));
        Border compoundBorder = BorderFactory.createCompoundBorder(border_02, border_01);
        return BorderFactory.createCompoundBorder(border_03, compoundBorder);
    }

    public static int countArray(int[] array) {
        int count = 0;
        if (array != null) {
            for (int i : array)
                count += i;
        }
        return count;
    }

    public static String joinString(String strA, String strB) {
        String retStr = "";
        if (strA != null)
            retStr += strA;
        if (strB != null)
            retStr += strB;
        return retStr;
    }

    // set font of component group
    public static void setFont(JComponent[] coms, Font font) {
        for (int i = 0; i < coms.length; i++) {
            if (coms[i] != null)
                coms[i].setFont(font);
        }
    }

    public static void setFont(JComponent[] coms, Font[] fontArray) {
        for (int i = 0; i < coms.length; i++) {
            if (coms[i] != null)
                coms[i].setFont(fontArray[i]);
        }
    }

    public static void setHorizontalAlignment(JLabel[] coms, int alignment) {
        for (int i = 0; i < coms.length; i++) {
            if (coms[i] != null)
                coms[i].setHorizontalAlignment(alignment);
        }
    }

    public static final DecimalFormat priceFormater = new DecimalFormat("###,###");
    public static final DecimalFormat priceFormater1 = new DecimalFormat("###,###.000");

    public static long priceParse(String priceStr) {
        try {
            double price = priceFormater1.parse(priceStr).doubleValue();
            return Math.round(price * 1000);
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * only used by transaction summary screen
     * 
     * @param price
     * @return
     */
    public static String priceFormatSpe(Integer price) {
        if (price != null) {
            String str = priceFormater.format(price);
            String frontstr = "";
            String endstr = "";
            if (str.length() > 3) {
                endstr = str.substring(str.length() - 3);
                frontstr = str.substring(0, str.length() - 4);
            } else {
                frontstr = "0";
                if (str.length() == 2)
                    str = "0" + str;
                if (str.length() == 1)
                    str = "00" + str;
                if (str.length() == 0)
                    str = "000";
                endstr = str;
            }
            return frontstr + "." + endstr;
        } else
            return "";
    }

    public static String priceFormatSpe(Long price) {
        if (price != null) {
            String str = priceFormater.format(price);
            String frontstr = "";
            String endstr = "";
            if (str.length() > 3) {
                endstr = str.substring(str.length() - 3);
                frontstr = str.substring(0, str.length() - 4);
            } else {
                frontstr = "0";
                if (str.length() == 2)
                    str = "0" + str;
                if (str.length() == 1)
                    str = "00" + str;
                if (str.length() == 0)
                    str = "000";
                endstr = str;
            }
            return frontstr + "." + endstr;
        } else
            return "";
    }

    private static DecimalFormat bigNumFormater = new DecimalFormat("####0.000");

    public static String bigNumVolumeFormat(Long volume) {
        if (volume != null) {
            if (volume >= 0) {
                if (volume >= 1000000000l) {
                    long num1 = (volume + 500000) / 1000000;
                    double d1 = num1 / 1000d;
                    return bigNumFormater.format(d1) + "B";
                } else if (volume >= 1000000) {
                    long num1 = (volume + 500) / 1000;
                    double d1 = num1 / 1000d;
                    return bigNumFormater.format(d1) + "M";
                } else {
                    return priceFormater.format(volume);
                }
            } else {
                volume = -volume;
                return "-" + bigNumVolumeFormat(volume);
            }
        } else
            return "";
    }

    public static String plusBigNumVolumeFormat(Long volume) {
        if (volume != null) {
            if (volume > 0) {
                if (volume >= 1000000000l) {
                    long num1 = (volume + 500000) / 1000000;
                    double d1 = num1 / 1000d;
                    return "+" + bigNumFormater.format(d1) + "B";
                } else if (volume >= 1000000) {
                    long num1 = (volume + 500) / 1000;
                    double d1 = num1 / 1000d;
                    return "+" + bigNumFormater.format(d1) + "M";
                } else {
                    return "+" + priceFormater.format(volume);
                }
            } else if (volume < 0) {
                volume = -volume;
                return "-" + bigNumVolumeFormat(volume);
            } else {
                return "0";
            }
        } else
            return "";
    }

    public static String bigNumVolumeFormatEx(Long volume) {
        if (volume != null) {
            if (volume >= 0) {
                if (volume >= 1000000000l) {
                    long num1 = (volume + 500000) / 1000000;
                    double d1 = num1 / 1000d;
                    return bigNumFormater.format(d1) + "B";
                } else if (volume >= 1000000) {
                    long num1 = (volume + 500) / 1000;
                    double d1 = num1 / 1000d;
                    return bigNumFormater.format(d1) + "M";
                } else if (volume >= 1000) {
                    double d1 = volume / 1000d;
                    return bigNumFormater.format(d1) + "K";
                } else {
                    return priceFormater.format(volume);
                }
            } else {
                volume = -volume;
                return "-" + bigNumVolumeFormat(volume);
            }
        } else
            return "";
    }

    public static String bigNumVolumeFormatToM(Long volume) {
        if (volume != null) {
            if (volume >= 0) {
                double d1 = volume / 1000000d;
                return bigNumFormater.format(d1) + "M";
            } else {
                volume = -volume;
                return "-" + bigNumVolumeFormat(volume);
            }
        } else
            return "";
    }

    // public static String bigNumVolumeFormat(Long volume, int n) {
    // if (volume != null) {
    // if (n < 3 || n > 7)
    // throw new RuntimeException("");
    // else {
    // if (volume >= 1000000000l) {
    // long num1 = (volume + 500000) / 1000000;
    // double d1 = num1 / 1000d;
    // return bigNumFormater.format(d1) + "B";
    // }
    // if (n < 6) {
    // ;// TODO
    // } else {
    // ;
    // }
    // }
    // }
    // return "";
    // }

    public static String volumeFormat(int volume) {
        return priceFormater.format(volume);
    }

    public static String volumeFormat(Long volume) {
        if (volume != null)
            return priceFormater.format(volume);
        return "";
    }

    private static final DecimalFormat decimalFormater = new DecimalFormat("0.000");

    public static String percentFormatSpe(Double percent) {
        if (percent != null) {
            Double d1 = new Double(percent);
            if (d1.equals(Double.NaN))
                return "0.000";
            return decimalFormater.format(percent * 100);
        } else
            return "";
    }

    private static final DecimalFormat timeFormater = new DecimalFormat("0000");

    public static String timeFormat(Integer time) {
        if (time != null) {
            String timestr = timeFormater.format(time);
            timestr = timestr.substring(0, 2) + ":" + timestr.substring(2, 4);
            return timestr;
        } else
            return "";
    }

    public static double[] getDoubleArray(BuySellBarStruct struct) {
        if (struct != null) {
            if (struct.getBidPer() != null && struct.getAskPer() != null) {
                double bidPercent = struct.getBidPer();
                double askPercent = struct.getAskPer();
                double askAMPercent = askPercent * struct.getAskAMPer();
                double askPMPercent = askPercent * struct.getAskPMPer();
                double bidAMpercent = bidPercent * struct.getBidAMPer();
                double bidPMPercent = bidPercent * struct.getBidPMPer();
                return new double[] { askAMPercent, askPMPercent, bidPMPercent, bidAMpercent };
            }
        }
        return new double[] { 0, 0, 0, 0 };
    }

    private static final DecimalFormat deFormater0 = new DecimalFormat("###,##0");
    private static final DecimalFormat deFormater1 = new DecimalFormat("###,##0.0");
    private static final DecimalFormat deFormater2 = new DecimalFormat("###,##0.00");
    private static final DecimalFormat deFormater3 = new DecimalFormat("###,##0.000");

    private static final DecimalFormat deFormater0Ex = new DecimalFormat("#####0");
    private static final DecimalFormat deFormater1Ex = new DecimalFormat("#####0.0");
    private static final DecimalFormat deFormater2Ex = new DecimalFormat("#####0.00");
    private static final DecimalFormat deFormater3Ex = new DecimalFormat("#####0.000");

    public static final int NONEGATIVESIGN = 0;
    public static final int WITHNEGATIVESIGN = 1;
    public static final int NORMALNEGATIVESIGN = 2;

    public static String priceFormat(Double price, int decimalnum) {
        return priceFormat(price, decimalnum, NORMALNEGATIVESIGN, true);
    }

    // add by stephen
    public static String priceFormatForMarketView(Double price, int decimalnum) {
        return priceFormatForMarketView(price, decimalnum, WITHNEGATIVESIGN, true);
    }

    public static String percentFormat(Double price, int decimalnum) {
        return percentFormat(price, decimalnum, false, true);
    }

    public static String priceFormat(Double price, int decimalnum, int negativeSign, boolean commaFormat) {
        String retStr = "";
        if (price != null) {
            if (negativeSign == NONEGATIVESIGN) {
                if (price < 0)
                    price = -price;
            }

            // the aim is to half-up round
            // if (price > 0) {
            // price = price + StaticConst.ZERO;
            // } else if (price < 0) {
            // price = price - StaticConst.ZERO;
            // }

            if (commaFormat) {
                switch (decimalnum) {
                case 0:
                    retStr = deFormater0.format(price);
                    break;
                case 1:
                    retStr = deFormater1.format(price);
                    break;
                case 2:
                    retStr = deFormater2.format(price);
                    break;
                case 3:
                    retStr = deFormater3.format(price);
                    break;
                default:
                    String str = ("###,##0.");
                    for (int i = 0; i < decimalnum; i++) {
                        str = str + "0";
                    }
                    DecimalFormat priceFormater = new DecimalFormat(str);
                    retStr = priceFormater.format(price);
                }
            } else {
                switch (decimalnum) {
                case 0:
                    retStr = deFormater0Ex.format(price);
                    break;
                case 1:
                    retStr = deFormater1Ex.format(price);
                    break;
                case 2:
                    retStr = deFormater2Ex.format(price);
                    break;
                case 3:
                    retStr = deFormater3Ex.format(price);
                    break;
                default:
                    String str = ("#####0.");
                    for (int i = 0; i < decimalnum; i++) {
                        str = str + "0";
                    }
                    DecimalFormat priceFormater = new DecimalFormat(str);
                    retStr = priceFormater.format(price);
                }
            }
            if (negativeSign == WITHNEGATIVESIGN) {
                if (price > 0)
                    return "+" + retStr;
            } else {
                return retStr;
            }
        }
        return retStr;
    }

    public static double highAccuracyMultiply(double value, double value2) {
        return BigDecimal.valueOf(value).multiply(BigDecimal.valueOf(value2)).doubleValue();
    }

    public static double highAccuracyDivide(double value, double value2) {
        return BigDecimal.valueOf(value).divide(BigDecimal.valueOf(value2)).doubleValue();
    }

    public static String highAccuracyScale(double value, int decimalnum) {
        return BigDecimal.valueOf(value).setScale(decimalnum, BigDecimal.ROUND_HALF_UP).toString();
    }

    public static String highAccuracyFormat(Double price, int decimalnum) {
        return highAccuracyFormat(price, decimalnum, -1, false);
    }

    public static String highAccuracyFormat(Double price, int decimalnum, int negativeSign, boolean commaFormat) {
        if (price == null) {
            return "";
        }
        if (negativeSign == NONEGATIVESIGN) {
            if (price < 0)
                price = -price;
        }
        String highAccuracyValue = highAccuracyScale(price, decimalnum);
        if (commaFormat) {
            int decimaIndex = highAccuracyValue.indexOf(".");
            if (decimaIndex > 0) {
                if (Math.abs(Double.valueOf(highAccuracyValue)) >= 1000) {
                    String intValue = highAccuracyValue.substring(0, decimaIndex);
                    String dotValue = highAccuracyValue.substring(decimaIndex);
                    highAccuracyValue = deFormater0.format(Long.valueOf(intValue)) + dotValue;
                }
            } else if (decimaIndex < 0) {
                highAccuracyValue = deFormater0.format(Long.valueOf(highAccuracyValue));
            }
        }
        if (negativeSign == WITHNEGATIVESIGN) {
            if (price > 0)
                highAccuracyValue = "+" + highAccuracyValue;
        }
        return highAccuracyValue;
    }

    // created by Stephen
    public static String priceFormatForMarketView(Double price, int decimalnum, int negativeSign, boolean commaFormat) {
        String retStr = "";

        if (price != null) {
            if (negativeSign == NONEGATIVESIGN) {
                if (price < 0)
                    price = -price;
            }
            if (commaFormat) {
                switch (decimalnum) {
                case 0:
                    retStr = deFormater0.format(price);
                    break;
                case 1:
                    retStr = deFormater1.format(price);
                    break;
                case 2:
                    retStr = deFormater2.format(price);
                    break;
                case 3:
                    retStr = deFormater3.format(price);
                    break;
                default:
                    String str = ("###,##0.");
                    for (int i = 0; i < decimalnum; i++) {
                        str = str + "0";
                    }
                    DecimalFormat priceFormater = new DecimalFormat(str);
                    retStr = priceFormater.format(price);
                }
            } else {
                switch (decimalnum) {
                case 0:
                    retStr = deFormater0Ex.format(price);
                    break;
                case 1:
                    retStr = deFormater1Ex.format(price);
                    break;
                case 2:
                    retStr = deFormater2Ex.format(price);
                    break;
                case 3:
                    retStr = deFormater3Ex.format(price);
                    break;
                default:
                    String str = ("#####0.");
                    for (int i = 0; i < decimalnum; i++) {
                        str = str + "0";
                    }
                    DecimalFormat priceFormater = new DecimalFormat(str);
                    retStr = priceFormater.format(price);
                }
            }
            if (negativeSign == WITHNEGATIVESIGN) {
                if (price > 0)
                    return "+" + retStr;

                if (price < 0) {
                    return "- " + retStr.substring(1);
                }
            } else {
                return retStr;
            }
        }
        return retStr;
    }

    public static String percentFormat(Double percent, int decimalnum, boolean negativeSign, boolean percentSign) {
        String retStr = "";
        if (percent != null) {
            percent = percent * 100;
            if (negativeSign) {
                retStr = priceFormat(percent, decimalnum, WITHNEGATIVESIGN, false);
            } else {
                retStr = priceFormat(percent, decimalnum, NORMALNEGATIVESIGN, false);
            }

            if (percentSign) {
                retStr = retStr + "%";
            }
        }
        return retStr;
    }

    public static String highAccuracyPercentFormat(Double price, int decimalnum) {
        return highAccuracyFormat(price, decimalnum, NORMALNEGATIVESIGN, true);
    }

    public static String highAccuracyPercentFormat(Double percent, int decimalnum, boolean negativeSign,
            boolean percentSign) {
        String retStr = "";
        if (percent != null) {
            percent = percent * 100;
            if (negativeSign) {
                retStr = highAccuracyFormat(percent, decimalnum, Util.WITHNEGATIVESIGN, false);
            } else {
                retStr = highAccuracyFormat(percent, decimalnum, Util.NORMALNEGATIVESIGN, false);
            }
            if (percentSign) {
                retStr = retStr + "%";
            }
        }
        return retStr;
    }

    // created by Stephen
    public static String percentFormatForMarketView(Double percent, int decimalnum, boolean negativeSign,
            boolean percentSign) {
        String retStr = "";
        if (percent != null) {
            // percent = percent * 100;
            if (negativeSign) {
                retStr = priceFormatForMarketView(percent, decimalnum, WITHNEGATIVESIGN, false);
            } else {
                retStr = priceFormatForMarketView(percent, decimalnum, NORMALNEGATIVESIGN, false);
            }

            if (percentSign) {
                retStr = retStr + "%";
            }
        }
        return retStr;
    }

    // private static String priceFormat(Double price, int decimalnum) {
    // if (price != null) {
    // switch (decimalnum) {
    // case 0:
    // return deFormater0.format(price);
    // case 1:
    // return deFormater1.format(price);
    // case 2:
    // return deFormater2.format(price);
    // case 3:
    // return deFormater3.format(price);
    // }
    // String str = ("###,##0.");
    // for (int i = 0; i < decimalnum; i++) {
    // str = str + "0";
    // }
    // DecimalFormat priceFormater = new DecimalFormat(str);
    // return priceFormater.format(price);
    // } else
    // return "";
    // }
    //
    // private static String priceFormatEx(Double price, int decimalnum, int negativeSign) {
    // if (price != null) {
    // if (negativeSign == NONEGATIVESIGN) {
    // if (price < 0)
    // price = -price;
    // }
    // switch (decimalnum) {
    // case 0:
    // return deFormater0Ex.format(price);
    // case 1:
    // return deFormater1Ex.format(price);
    // case 2:
    // return deFormater2Ex.format(price);
    // case 3:
    // return deFormater3Ex.format(price);
    // }
    // String str = ("#####0.");
    // for (int i = 0; i < decimalnum; i++) {
    // str = str + "0";
    // }
    // DecimalFormat priceFormater = new DecimalFormat(str);
    // return priceFormater.format(price);
    // } else
    // return "";
    // }
    //
    // private static String priceFormatWithOutSign(Double price, int decimalnum) {
    // if (price != null) {
    // if (price < 0)
    // price = -price;
    // switch (decimalnum) {
    // case 0:
    // return deFormater0.format(price);
    // case 1:
    // return deFormater1.format(price);
    // case 2:
    // return deFormater2.format(price);
    // case 3:
    // return deFormater3.format(price);
    // }
    // String str = ("###,##0.");
    // for (int i = 0; i < decimalnum; i++) {
    // str = str + "0";
    // }
    // DecimalFormat priceFormater = new DecimalFormat(str);
    // return priceFormater.format(price);
    // } else
    // return "";
    // }
    //
    // private static String priceFormatWithSign(Double price, int decimalnum) {
    // if (price != null) {
    // if (price > 0)
    // return "+" + priceFormat(price, decimalnum);
    // else
    // return priceFormat(price, decimalnum);
    // } else
    // return "";
    // }
    //
    // private static String percentFormat(Double percent, int decimalnum) {
    // if (percent != null) {
    // percent = percent * 100;
    // if (percent > 0) {
    // return priceFormat(percent, decimalnum) + "%";
    // } else {
    // return priceFormat(percent, decimalnum) + "%";
    // }
    // } else
    // return "";
    // }
    //
    // private static String percentFormatWithoutSign(Double percent, int decimalnum) {
    // if (percent != null) {
    // percent = percent * 100;
    // return priceFormat(percent, decimalnum);
    // } else
    // return "";
    // }
    public static String getCombinedPrecent(Double value, Double percent) {
    	String returnVal = "";
    	if(value != null && percent != null) {
	    	String stringValue = Util.priceFormat(value, 2, Util.NORMALNEGATIVESIGN, true);
	    	String stringPercent = Util.priceFormat(percent, 2, Util.NORMALNEGATIVESIGN, true);
	    	
	    	if(stringValue!= null && stringValue.length() > 0 && stringPercent!= null && stringPercent.length() >0 ){
	    		returnVal = stringValue +" (" + stringPercent +"%)";
	    	}  
    	}
    	
    	return returnVal;
    }

    public static String formatCode(String code) {
        if (code.length() < 5) {
            int size = 5 - code.length();
            for (int i = 0; i < size; i++) {
                code = "0" + code;
            }
        }
        return code;
    }

    public static String formatQuantity(Long quantity, int spacenum) {
        String retStr = "(";
        if (quantity != null) {
            String numberStr = quantity.toString();
            if (numberStr.length() < spacenum) {
                int tempnum = spacenum - numberStr.length();
                for (int i = 0; i < tempnum; i++) {
                    retStr = retStr + " ";
                }
            }
            retStr = retStr + numberStr + ")";
        } else {
            for (int i = 0; i < spacenum; i++) {
                retStr = retStr + " ";
            }
            retStr = retStr + ")";
        }
        return retStr;
    }

    public static String formatQuantity(String bidVolume, int spacenum) {
        String retStr = "(";
        if (bidVolume != null && !bidVolume.equals("")) {
            if (bidVolume.length() < spacenum) {
                int tempnum = spacenum - bidVolume.length();
                for (int i = 0; i < tempnum; i++) {
                    retStr = retStr + " ";
                }
            }
            retStr = retStr + bidVolume + ")";
        } else {
            // for (int i = 0; i < spacenum; i++) {
            // retStr = retStr + " ";
            // }
            // retStr = retStr + ")";
            return "";
        }
        return retStr;
    }

    public static String formatSign(String numberStr) {
        if (numberStr != null)
            try {
                long l = Long.parseLong(numberStr);
                if (l > 0)
                    return "+" + l;
                return numberStr;
            } catch (Exception e) {
                return numberStr;
            }
        return "";
    }

    public static String formatSign(Long value) {
        if (value != null)
            if (value > 0)
                return "+" + value;
            else
                return value.toString();
        return "";
    }

    public static String formatNominal(Double nominal) {
        if (nominal != null) {
            if (nominal < 100)
                return priceFormat(nominal, 3, NORMALNEGATIVESIGN, false);
            else if (nominal >= 100 && nominal < 1000)
                return priceFormat(nominal, 2, NORMALNEGATIVESIGN, false);
            else if (nominal >= 1000 && nominal < 10000)
                return priceFormat(nominal, 1, NORMALNEGATIVESIGN, false);
            else if (nominal >= 10000)
                return priceFormat(nominal, 0, NORMALNEGATIVESIGN, false);
        }
        return "";
    }

    public static String formatNominal1(Double nominal) {
        if (nominal != null) {
            if (nominal.intValue() == nominal)
                return Integer.toString(nominal.intValue());
            else
                return nominal.toString();
        }
        return "";
    }

    public static String formatLong(Long l) {
        if (l != null)
            return l.toString();
        else
            return "";
    }

    // private static String priceFormat1(Double price, int decimalnum) {
    // if (price != null) {
    // switch (decimalnum) {
    // case 1:
    // return deFormater1Ex.format(price);
    // case 2:
    // return deFormater2Ex.format(price);
    // case 3:
    // return deFormater3Ex.format(price);
    // }
    // String str = ("#####0.");
    // for (int i = 0; i < decimalnum; i++) {
    // str = str + "0";
    // }
    // DecimalFormat priceFormater = new DecimalFormat(str);
    // return priceFormater.format(price);
    // } else
    // return "";
    // }

    public static int toint(Integer i) {
        if (i == null)
            return 0;
        else
            return i;
    }

    public static Integer toInt(Double d) {
        if (d == null)
            return null;
        else
            return d.intValue();
    }

    public static long tolong(Long l) {
        if (l == null)
            return 0l;
        else
            return l;
    }

    public static Long toLong(Double d) {
        if (d == null)
            return null;
        else
            return d.longValue();
    }

    public static double todouble(Double d) {
        if (d == null)
            return 0d;
        else
            return d;
    }

    public static double todouble(Object d) {
        if (d == null)
            return 0d;
        else {
            Double tempD = Double.parseDouble(d.toString());
            return tempD;
        }
    }

    public static String getIndustryName(String industryCode, int languageCode) {
        if (languageCode >= 0 && languageCode < 3)
            if (industryCode != null) {
                // String[] names = IQClient.industryMap.get(industryCode);
                return StaticDataController.getIndustryName(industryCode, languageCode);
                // if (names != null) {
                // return names[languageCode];
                // }
            }
        return "";
    }

    public static String getIndustryName(String industryCode) {
        return getIndustryName(industryCode, ResManager.getLanguage());
    }

    public static List<String> getIndustryCodeList() {
        List<String> industryCodeList = StaticDataController.getIndustryCodes();
        // Map<String, String[]> map = IQClient.industryMap;
        // if (map != null)
        // for (Iterator i = map.entrySet().iterator(); i.hasNext();) {
        // Map.Entry entry = (Map.Entry) i.next();
        // industryCodeList.add((String) entry.getKey());
        // }
        if (industryCodeList != null)
            return industryCodeList;
        else
            return new ArrayList();
    }

    public static List<String> getIndustryStockCodeList(String industryCode) {
        // Map<String, List<String>> map = IQClient.industryCodeMap;
        // return map.get(industryCode);
        String[] strArray = StaticDataController.getIndustryStockCodeList(industryCode);
        List<String> codeList = new ArrayList<String>();
        if (strArray != null)
            for (String str : strArray)
                codeList.add(str);
        return codeList;
    }

    public static int getIndustryStockNum(String industryCode) {
        // Map<String, List<String>> map = IQClient.industryCodeMap;
        // List<String> codeList = map.get(industryCode);
        // if (codeList != null)
        // return codeList.size();
        // else
        // return 0;
        String[] strArray = StaticDataController.getIndustryStockCodeList(industryCode);
        if (strArray != null)
            return strArray.length;
        return 0;
    }

    public static String getCodeIndustry(String stockCode) {
        // Map<String, String> map = IQClient.codeIndustryMap;
        // return map.get(stockCode);
        return StaticDataController.getIndustryCode(stockCode);
    }

    public static String getAShareCode(String code) {
        // Map<String, String[]> map = IQClient.aHShareMap;
        // return map.get(code);
        return StaticDataController.getAShareCode(code);
    }

    public static String getHShareCode(String code) {
        return StaticDataController.getHShareCode(code);
    }

    
    public static Vector<String> getChartFutureAndIndexFullNameList() {
        List<IndexBaseInfo> underlyCodeList = StaticDataController.getIndexInfoList();
        Vector<String> dataList = new Vector<String>();
        if (underlyCodeList != null) {
            for (int i = 0; i < underlyCodeList.size(); i++) {
                dataList.add(underlyCodeList.get(i).getFullName());
            }
        }
        return dataList;
    }

    public static Vector<String>  getFullNameList(String screenName) {
		 List<IndexBaseInfo> screencodeList = DataLoadScreen.getBaseInfoList(screenName);
         Vector<String> dataList = new Vector<String>();
         if (screencodeList != null) {
            for (int i = 0; i < screencodeList.size(); i++) {
                dataList.add(screencodeList.get(i).getFullName());
            }
         }
        return dataList;
	}
	
    public static String formatCodeWidthTypePostfix(String name) {
        if (StaticDataController.isSHShareCode(name)) {
            name = "SH " + Util.getDisCode(name);
        } else if (StaticDataController.isSZShareCode(name)) {
            name = "SZ " + Util.getDisCode(name);
        } else if (Util.validateCode(name)) {
            name = Util.formatCode(name);
        }
        return name;
    }

    public static String[] days = new String[] { "Sun", "Mon", "Tues", "Wed", "Thu", "Fri", "Sat" };

    public static String getWeekStr(int index) {
        if (index >= 0 && index < 7) {
            return days[index];
        }
        return "";
    }

    public static List<String> getAHShareCode() {
        // Map<String, String[]> map = IQClient.aHShareMap;
        // List<String> codeList = new ArrayList<String>();
        // for (Iterator i = map.entrySet().iterator(); i.hasNext();) {
        // Map.Entry entry = (Map.Entry) i.next();
        // codeList.add((String) entry.getKey());
        // }
        // Collections.sort(codeList, new CodeComparator());
        // return codeList;
        return StaticDataController.getAHShareCodes();
    }

    public static List<String> getADRCode() {
        String[] array = StaticDataController.getADRList();
        List<String> codeList = new ArrayList<String>();
        if (array != null)
            for (String str : array) {
                codeList.add(str);
            }
        Collections.sort(codeList, new CodeComparator());
        return codeList;
    }

    public static List<String> getBrokerCodes() {
        List<String> codeList = new ArrayList<String>();
        List<BrokerSrchStruct> structList = StaticDataController.getGroBrokerList(null);
        if (structList != null) {
            for (int i = 0; i < structList.size(); i++) {
                BrokerSrchStruct struct = structList.get(i);
                codeList.add(struct.getCode());
            }
        }
        // codeList.add("1141");
        return codeList;
    }

    public static String getBrokerName(String brokerCode) {
        String name = StaticDataController.getBrokerName(brokerCode, ResManager.getLanguage(), true);
        if (name == null || name.trim().equals("")) {
            name = StaticDataController.getBrokerName(brokerCode, 0, true);
        }
        if (name == null)
            name = "";
        return name;
    }

    public static String getGroupedRegion(String groupedCode) {
        return StaticDataController.getGroupedRegion(groupedCode);
    }

    public static List<String> getBrokerUnderFirm(String brokerCode) {
        return StaticDataController.getFirmList(brokerCode);
    }

    private final static String[] monthsAbb = { "JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT",
            "NOV", "DEC" };

    public static String getMonthAbb(String date) {
        if (date != null)
            if (date.length() == 2) {
                int month = Integer.parseInt(date);
                if (month > 0 && month < 13)
                    return monthsAbb[month - 1];
            } else if (date.length() == 6) {
                int month = Integer.parseInt(date.substring(4));
                if (month > 0 && month < 13){
                    return  monthsAbb[month - 1];
                }
            }
        return "";
    }

    public static String getMonthAbbWithYear(String date) {
        
        if (date != null)
            if (date.length() == 2) {
                int month = Integer.parseInt(date);
                if (month > 0 && month < 13)
                    return monthsAbb[month - 1];
            } else if (date.length() == 6) {
                int month = Integer.parseInt(date.substring(4));
                if (month > 0 && month < 13){
                    return  monthsAbb[month - 1] + " " + date.substring(2,4) ;
                }
            }
        return "";
    }

    public static void testPanel(JComponent com, int width, int height) {
        JFrame f = new JFrame();
        Container c = f.getContentPane();
        double size[][] = { { TableLayout.FILL }, { TableLayout.FILL } };
        c.setLayout(new TableLayout(size));
        JPanel j1 = new ScalePanel();
        c.add(j1, "0,0");

        j1.setLayout(new TableLayout(size));
        j1.add(com, "0,0");

        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(new Dimension(width + 8, height + 30));
        f.setVisible(true);
    }

    public static String getFirmCode(String brokerCode) {
        return StaticDataController.getFirmCode(brokerCode);
    }

    public static String getSecName(String code) {
        String name = StaticDataController.getSecName(code, ResManager.getLanguage());
        if (name == null)
            return "";
        return name;
    }

    public static String getSecChiName(String code) {
        String name;
        if (ResManager.getLanguage() == ResManager.ENG) {
            name = StaticDataController.getSecName(code, ResManager.TC);
        } else {
            name = StaticDataController.getSecName(code, ResManager.getLanguage());
        }
        if (name == null)
            return "";
        return name;
    }

    public static String getSecName(String code, boolean useEnglishName) {
        if (!useEnglishName)
            return getSecName(code);
        else {
            String name = StaticDataController.getSecName(code, ResManager.getLanguage());
            if (name == null || name.equals(""))
                name = StaticDataController.getSecName(code, ResManager.ENG);
            return name;
        }
    }

    public static String getSecName(String code, int language) {
        String name = StaticDataController.getSecName(code, language);
        if (language == ResManager.TC && (name == null || name.equals(""))) {
            name = StaticDataController.getSecName(code, ResManager.ENG);
        } else if (language == ResManager.SC && (name == null || name.equals(""))) {
            name = StaticDataController.getSecName(code, ResManager.ENG);
        }

        if (name == null)
            return "";
        return name;
    }

    public static int getSecType(String code) {
        int secType = DataLoadScreen.SEC_TYPE_NONE;
        secType = StaticDataController.getSecType(code);
        return secType;
    }

    public static String toString(Object obj) {
        if (obj != null)
            return obj.toString();
        return "";
    }

    public static List<String> getFutureMonth(String futureCode) {
        List<String> monthList = StaticDataController.getFutureMonth(futureCode);
        if (monthList != null) {
            Collections.sort(monthList);
            return monthList;
        } else
            return new Vector<String>();
    }

    public static List<String> getOptionMonth(String optionCode) {
        List<String> monthList = StaticDataController.getOptionMonth(optionCode);
        if (monthList != null) {
            Collections.sort(monthList);
            return monthList;
        } else
            return new Vector<String>();
    }

    // public static List<IndexBaseInfo> getFutureIndexList() {
    // return StaticDataController.getFutureIndexList();
    // }

    // public static List<String> getFutureList() {
    // List<String> futureList = StaticDataController.getFutureList();
    // Vector<String> tempList1 = new Vector<String>();
    // Vector<String> tempList2 = new Vector<String>();
    // if (futureList != null) {
    // for (String code : futureList) {
    // String underlyingCode = StaticDataController.getFutureUnderlying(code);
    // if (underlyingCode != null || "GLD".equals(code) || "VHS".equals(code) || "CUS".equals(code)) {
    // // TODO
    // tempList1.add(code);
    // } else
    // tempList2.add(code);
    // }
    // Collections.sort(tempList1);
    // Collections.sort(tempList2);
    // tempList1.addAll(tempList2);
    // return tempList1;
    // } else
    // return new Vector<String>();
    // }

    public static String getFutureUnderlying(String futureCode) {
        return StaticDataController.getFutureUnderlying(futureCode);
    }

    public static void makeScreenList(List nameList, List codeList, String screenID, boolean indexRight,
            boolean stockRight) {
        makeScreenList(nameList, codeList, screenID, indexRight, stockRight, null);
    }

    public static void makeScreenList(List nameList, List codeList, String screenID, boolean indexRight,
            boolean stockRight, List<SingleFutureListInfo> sflInfoList) {
        nameList.clear();
        codeList.clear();
        if (sflInfoList != null) {
            sflInfoList.clear();
        }

        // use Price depth screen list as dual future quote
        List<IndexBaseInfo> list = DataLoadScreen.getScreenList(screenID);
        if (list != null) {
            for (IndexBaseInfo info : list) {
                String code = info.getCode();
                String name = info.getName();
                boolean isNubmer = com.etnet.ui.formatter.Util.isNumeric(code);
                if ((isNubmer && stockRight) || (!isNubmer && indexRight)) {
                    codeList.add(info.getCode());
                    nameList.add(info.getName());

                    if (sflInfoList != null) {
                        SingleFutureListInfo PySearchInfo = new SingleFutureListInfo();
                        PySearchInfo.setEngName(info.getEnName());
                        PySearchInfo.setChiName(info.getTcName());
                        PySearchInfo.setChiSCName(info.getScName());
                        PySearchInfo.setCode(info.getCode());
                        PySearchInfo.setDispCode(info.getAHFTDispCode());
                        String underlyingCode = Util.getFutureUnderlying(info.getCode());
                        PySearchInfo.setStockCode(underlyingCode);
                        sflInfoList.add(PySearchInfo);
                    }
                }
            }
        }
    }

    public static void makeScreenList4Option(List nameList, List codeList, String screenID, boolean indexRight,
            boolean stockRight, List<SingleOptionListInfo> sflInfoList) {
        nameList.clear();
        codeList.clear();
        if (sflInfoList != null) {
            sflInfoList.clear();
        }

        // use Price depth screen list as dual future quote
        List<IndexBaseInfo> list = DataLoadScreen.getScreenList(screenID);
        if (list != null) {
            for (IndexBaseInfo info : list) {
                String code = info.getCode();
                String name = info.getName();
                Integer underlyingCode = info.getUnderlyingStockCode();

                boolean isStockNubmer = true;
                if (underlyingCode.intValue() == 0) { // it is index option. its underlying code is always 0 ;
                    isStockNubmer = false;
                }
                // boolean isNubmer = com.etnet.ui.formatter.Util.isNumeric(code);
                if ((isStockNubmer && stockRight) || (!isStockNubmer && indexRight)) {
                    codeList.add(info.getCode());
                    nameList.add(info.getName());

                    if (sflInfoList != null) {
                        SingleOptionListInfo PySearchInfo = new SingleOptionListInfo();

                        PySearchInfo.setEngName(info.getEnName());
                        PySearchInfo.setChiName(info.getTcName());
                        PySearchInfo.setChiSCName(info.getScName());
                        PySearchInfo.setCode(info.getCode());
                        // String underlyingCode = Util.getFutureUnderlying(info.getCode());
                        // PySearchInfo.setStockCode(underlyingCode);
                        sflInfoList.add(PySearchInfo);
                    }
                }
            }
        }
    }

    // public static List<String> getOptionList() {
    // List<String> optionList = StaticDataController.getOptionList();
    // if (optionList != null) {
    // Collections.sort(optionList);
    // return optionList;
    // } else
    // return new Vector<String>();
    // }

    public static String getIndustryNameBySecCode(String secCode) {
        return Util.getIndustryName(Util.getCodeIndustry(secCode));
    }

    public static int validateLong(String str, boolean allowEmpty, boolean allowNegative, boolean zeroEquualsEmpty) {
        if (str != null) {
            if (allowEmpty && str.equals("")) {
                return 1;
            }
            if (allowNegative) {
                if (str.matches("(-)?\\d+") && str.length() <= 20) {
                    if (zeroEquualsEmpty) {
                        long l = Long.parseLong(str);
                        if (l != 0)
                            return 0;
                        else
                            return 1;
                    } else
                        return 0;
                }
            } else {
                if (str.matches("\\d+") && str.length() <= 20) {
                    if (zeroEquualsEmpty) {
                        long l = Long.parseLong(str);
                        if (l != 0)
                            return 0;
                        else
                            return 1;
                    } else
                        return 0;
                }
            }
        }
        return -1;
    }

    public static int validateLong(String str, boolean allowEmpty, boolean allowNegative) {
        return validateLong(str, allowEmpty, allowNegative, false);
    }

    public static int validateDouble(String str, boolean allowEmpty, boolean allowNegative) {
        return validateDouble(str, allowEmpty, allowNegative, false);
    }

    public static int validateDouble(String str, boolean allowEmpty, boolean allowNegative, boolean zeroEquualsEmpty) {
        if (str != null) {
            if (allowEmpty && str.equals("")) {
                return 1;
            }
            if (allowNegative) {
                if (str.matches("(-)?\\d+(\\.(\\d){1,3})?")) {
                    if (zeroEquualsEmpty) {
                        double d = Double.parseDouble(str);
                        if (d != 0)
                            return 0;
                        else
                            return 1;
                    } else
                        return 0;
                }
            } else {
                if (str.matches("\\d+(\\.(\\d){1,3})?")) {
                    if (zeroEquualsEmpty) {
                        double d = Double.parseDouble(str);
                        if (d != 0)
                            return 0;
                        else
                            return 1;
                    } else
                        return 0;
                }
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        System.out.println(validateDouble("-0.1", true, true, true));
    }

    public static int validateDate(String str, boolean allowEmpty) {
        if (str != null) {
            if (allowEmpty && str.equals("")) {
                return 1;
            }
            if (str.matches("((0?[1-9]{1})|([1-2]\\d)|(3(0|1)))/((0?[1-9])|(1[0-2]))/(\\d{4})")) {
                return 0;
            }
        }
        return -1;
    }

    public static boolean validateCode(String codeStr) {
        if (codeStr != null && !codeStr.trim().equals("")) {
            if (codeStr.matches("[0-9](\\d){0,5}"))
                return true;
        }
        return false;
    }

    public static String getUnderlyingCode(String secCode) {
        return StaticDataController.getUnderlyingCode(secCode);
    }

    public static int getStockType(String code) {
        int secType = 0;
        int nPos = code.indexOf('.');
        if (nPos >= 0) {
            String iCode = code.substring(0, nPos);
            String month = code.substring(nPos + 1);
            List<String> iList = DataLoadScreen.getFutureMonth(iCode);
            if (iList != null) {
                if (iList.contains(month))
                    secType = 1;
                else
                    secType = 2;
            } else
                secType = 2;
        }
        return secType;
    }

    public static Vector<String> getTradingDay() {
        return StaticDataController.getTradingDay();
    }

    public static String formateDate(String dateStr) {
        // TODO
        if (dateStr != null && dateStr.length() == 8) {
            return dateStr.substring(4, 6) + "/" + dateStr.substring(6, 8) + "/" + dateStr.substring(0, 4);
        }
        return "";
    }

    public static String formateDate(String dateStr, int formatid) {
        // TODO
        if (dateStr != null && dateStr.length() == 8) {
            if (formatid == 1) {
                return dateStr.substring(4, 6) + "/" + dateStr.substring(6, 8) + "/" + dateStr.substring(0, 4);
            } else if (formatid == 2) {
                return dateStr.substring(6, 8) + "/" + dateStr.substring(4, 6) + "/" + dateStr.substring(0, 4);
            } else {
                return dateStr.substring(6, 8) + "/" + dateStr.substring(4, 6) + "/" + dateStr.substring(0, 4);
            }
        }

        return "";
    }

    public static String formatDate(long time) {
        Calendar c = Calendar.getInstance();
        c.setTimeZone(IQClient.timeZone_GMT8);
        c.setTimeInMillis(time);
        String retStr = "";
        retStr += _getFullNum(c.get(Calendar.DAY_OF_MONTH));
        retStr += "/" + _getFullNum(c.get(Calendar.MONTH) + 1);
        retStr += "/" + _getFullNum(c.get(Calendar.YEAR));
        return retStr;
    }

    public static String formatTime(long time) {
        Calendar c = Calendar.getInstance();
        c.setTimeZone(IQClient.timeZone_GMT8);
        c.setTimeInMillis(time);
        String retStr = "";
        retStr += " " + _getFullNum(c.get(Calendar.HOUR_OF_DAY));
        retStr += ":" + _getFullNum(c.get(Calendar.MINUTE));
        return retStr;
    }

    private static String _getFullNum(int num) {
        if (num < 10)
            return "0" + num;
        else
            return Integer.toString(num);
    }

    public static List<IndexBaseInfo> getCeiBarList() {
        // List<IndexBaseInfo> list = StaticDataController.getCeiBarList();

        // List<IndexBaseInfo> retList = new ArrayList<IndexBaseInfo>();
        // if (list != null && list.size() != 0) {
        // for (int i = 0; i < list.size(); i++) {
        // if (list.get(i).getPosition().equals("R1C2")) {
        // retList.add(list.get(i));
        // }
        // }
        // }
        // return retList;

        List<IndexBaseInfo> list = StaticDataController.getCeiBarList();
        // System.err.println("getCeiBarList=" + list);
        return list;

    }

    public static List<IndexBaseInfo> getFhsiBarList() {
        List<IndexBaseInfo> list = StaticDataController.getFhsiBarList();
        return list;

        // List<IndexBaseInfo> list = StaticDataController.getFhsiBarList();
        // List<IndexBaseInfo> retList = new ArrayList<IndexBaseInfo>();
        // if (list != null && list.size() != 0) {
        // for (int i = 0; i < list.size(); i++) {
        // if (list.get(i).getPosition().equals("R2C1")) {
        // retList.add(list.get(i));
        // }
        // }
        // }
        // System.err.println("getFhsiBarList=" + retList);
        // return retList;
    }

    /**
     * only for index bar
     * 
     * @param infoList
     * @param realCodeList
     * @param underlyingCodeList
     *            Bug Fixed History: modified by Stephen on 23/1/2013 to fix codes mis-match bug for fhsiIndexCodeList
     *            and futureUnderlyingCodeList from IndexBarScreen Detail Information: Wrong index code and its
     *            underlying code cause one future Premium value is wrong. Bug version's two lists content in
     *            IndexBarScreen's FutureIndexPanel as below: fhsiIndexCodeList: [ HSI.201301, HSI.201302,
     *            HSI.201301|HS1.201301, ...] total 8 elements futureUnderlyingCodeList:[ HSIS.HSI, HSIS.HSI, HSIS.HSI,
     *            HSIS.null, ...] total 12 elements which causes finding a indexCode's underlying wrong After fix, the
     *            two lists are same size.
     */
    public static void getFhsiRealCode(List<IndexBaseInfo> infoList, List<String> realCodeList,
            List<String> underlyingCodeList) {
        int k = 0;
        if (infoList != null && infoList.size() != 0) {
            for (int i = 0; i < infoList.size(); i++) {

                String fullCode = infoList.get(i).getCode();

                // System.err.println("in Util.java, getFhsiRealCode(), full code =" + fullCode);
                // System.err.println("----------------");

                String underlyingCode = "";
                String underlyingCodeStore = "";

                if (fullCode.indexOf("_") != -1) {

                    String[] allCodes = fullCode.split("_");
                    String combineCode = "";
                    String seperateStr = "";

                    underlyingCodeStore = getFutureUnderlying(allCodes[0].substring(1, 4));

                    // System.err.println("in Util, Pt1 code=" + allCodes[0].substring(1, 4) +
                    // " and its underlyingCode=" + underlyingCodeStore);

                    underlyingCode = "HSIS." + underlyingCodeStore;
                    underlyingCodeList.add(underlyingCode);

                    for (String sperateCode : allCodes) {
                        String code = sperateCode.substring(1, 4);

                        // System.err.println("code =" + code);
                        String month = sperateCode.substring(4, 5);
                        // System.err.println("month =" + month);

                        // System.err.println("in Util, Pt2 code=" + code + " and underlyingCode=" +
                        // underlyingCodeStore);

                        List<String> monthList = getFutureMonth(code);
                        if (monthList != null) {
                            String realMonth = "";
                            if (month.equals("1") && monthList.size() > 0) {
                                // realCodeList.add(code + "." + monthList.get(0));
                                realMonth = monthList.get(0);
                            } else if (month.equals("2") && monthList.size() > 1) {
                                // realCodeList.add(code + "." + monthList.get(1));
                                realMonth = monthList.get(1);
                            } else {
                                realMonth = "";
                                // realCodeList.add("");
                            }
                            if (realMonth.length() > 0) {
                                combineCode = combineCode + seperateStr + code + "." + realMonth;
                                seperateStr = "|";
                            }
                        }
                    } // end of for (String sperateCode : allCodes) {
                    // System.err.println("in Util, Pt3 combineCode=" + combineCode);
                    realCodeList.add(combineCode);

                } else {
                    String code = fullCode.substring(1, 4);

                    // System.err.println("Else code =" + code);
                    String month = fullCode.substring(4, 5);
                    // System.err.println("Else month =" + month);

                    underlyingCodeStore = getFutureUnderlying(code);

                    // System.err.println("in Util, Else Pt2 code=" + code + " and underlyingCode=" +
                    // underlyingCodeStore);

                    underlyingCode = "HSIS." + underlyingCodeStore;
                    underlyingCodeList.add(underlyingCode);

                    List<String> monthList = getFutureMonth(code);
                    if (monthList != null) {
                        String realMonth = "";
                        if (month.equals("1") && monthList.size() > 0) {
                            // realCodeList.add(code + "." + monthList.get(0));
                            realMonth = monthList.get(0);
                        } else if (month.equals("2") && monthList.size() > 1) {
                            // realCodeList.add(code + "." + monthList.get(1));
                            realMonth = monthList.get(1);
                        } else {
                            realMonth = "";
                            // realCodeList.add("");
                        }
                        if (realMonth.length() > 0) {
                            realCodeList.add(code + "." + realMonth);
                        }
                    }

                } // end of Else about if (fullCode.indexOf("_") != -1) {

            }
        }
    }

    public static List<IndexBaseInfo> getGlobalBarList() {
        List<IndexBaseInfo> list = StaticDataController.getGlobalBarList();
        // List<IndexBaseInfo> retList = new ArrayList<IndexBaseInfo>();
        // if (list != null && list.size() != 0) {
        // for (int i = 0; i < list.size(); i++) {
        // if (list.get(i).getPosition().equals("R2C3")) {
        // retList.add(list.get(i));
        // }
        // }
        // }
        // return retList;
        return list;
    }

    public static String getUngroupBrokerName(String brokerCode) {
        String name = StaticDataController.getBrokerName(brokerCode, ResManager.getLanguage(), false);
        if (name == null || name.trim().equals("")) {
            name = StaticDataController.getBrokerName(brokerCode, ResManager.ENG, false);
        }

        if (name == null || name.trim().equals("")) {
            name = "";
            // System.out.println("broke code = " + brokerCode + ", broker name = " + name);
        }
        return name;
    }

    public static String getSpreadPrice(String type, Double price, int spread) {
        if ((type == null) || (price == null)) {
            return "";
        }
        Double value = null;
        try {
            // value = StaticDataController.getSpreadPrice("1", price, spread);
            value = StaticDataController.getSpreadPrice(type, price, spread);
        } catch (Exception e) {
            // System.err.println("[" + Util.class.getSimpleName() + "] get spread price occur exception ! price = "
            // + price + ", spread = " + spread);
            // System.err.println("type = " + type + ", price = " + price + ", spread = " + spread + ", spread price = "
            // + value);
            return "";
        }
        // System.out.println("price = " + price + ", spread = " + spread + ", spread price = " + value);
        return Util.priceFormat(value, 3, NORMALNEGATIVESIGN, true);
    }

    /**
     * only for news time format
     * 
     * @param timeStr
     * @return
     */
    public static String timeFormat(String timeStr) {
        String hourStr = timeStr.substring(8, 10);
        String minuteStr = timeStr.substring(10, 12);
        return hourStr + ":" + minuteStr;
    }

    public static String getWarCBBCTypeValue(String type) {
        String value = "";
        if ((type != null) && (!type.trim().equalsIgnoreCase(""))) {
            if (type.equals("CALL")) {
                value = ResManager.getText("IQ.Call");
            } else if (type.equals("PUT")) {
                value = ResManager.getText("IQ.Put");
            } else if (type.equals("BULL")) {
                value = ResManager.getText("IQ.Bull");
            } else if (type.equals("BEAR")) {
                value = ResManager.getText("IQ.Bear");
            } else if (type.equals("WAR_INL")) {
                value = ResManager.getText("IQ.Inline");
            }
        }
        return value;
    }

    public static String getMoneynessTypeValue(Double moneyness) {
        String value = "";
        if ((moneyness != null) && (moneyness != 0)) {
            value = moneyness > 0 ? ResManager.getText("IQ.MoneynessIn") : ResManager.getText("IQ.MoneynessOut");
        }
        return value;
    }

    public static int getWarrantType(String code) {
        int type = DataLoadScreen.SEC_TYPE_NONE;
        try {
            type = StaticDataController.getWarrantType(code);
        } catch (Exception e) {
        }
        return type;
    }

    public static int getCBBCType(String code) {
        int type = DataLoadScreen.SEC_TYPE_NONE;
        try {
            type = StaticDataController.getCBBCType(code);
        } catch (Exception e) {
        }
        return type;
    }

    public static Set<String> getIssueSet() {
        Set<String> issuerSet = null;
        issuerSet = StaticDataController.getIssueSet(ResManager.getLanguage());

        if (issuerSet != null) {
            // System.out.println("issuerSet size = " + issuerSet.size());
        } else {
            // System.err.println("issuerSet = " + issuerSet);
        }
        return issuerSet;
    }

    public static List<String> getSpecialUnderlyList() {
        return StaticDataController.getSpeUnderList();
    }

    public static int getAShareType(String aShareCode) {
        if (aShareCode != null) {
            return StaticDataController.getSZorSH(aShareCode);
        }
        return DataLoadScreen.AH_TYPE_NONE;
    }

    public static String codeTrim(String code) {
        if (code != null)
            try {
                Integer i = Integer.parseInt(code);
                return i.toString();
            } catch (NumberFormatException e) {
                return code;
            }
        return code;
    }

    public static boolean isBlockTrade(Long turnover) {
        if (turnover != null && turnover >= BLOCKTRADENUM)
            return true;
        return false;
    }

    public static String formatStrike(Double nominal) {
        if (nominal != null) {
            if (nominal < 1000)
                return priceFormat(nominal, 3, NORMALNEGATIVESIGN, false);
            // return priceFormat1(nominal, 3);
            else if (nominal >= 1000 && nominal < 10000)
                return priceFormat(nominal, 3, NORMALNEGATIVESIGN, false);
            // return priceFormat1(nominal, 2);
            else if (nominal >= 10000 && nominal < 100000)
                return priceFormat(nominal, 3, NORMALNEGATIVESIGN, false);
            // return priceFormat1(nominal, 1);
            else if (nominal >= 100000)
                return Integer.toString(nominal.intValue());
        }
        return "";
    }

    public static String getOptionUnderlying(String indexCode) {
        return StaticDataController.getOptionUnderlying(indexCode);
    }

    public static boolean isNumber(String text) {
        if (text != null && !text.equals("")) {
            try {
                Double.parseDouble(text);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return false;
    }

    public static String getAShareTypeStr(String aShareCode) {
        String typeStr = "";
        int type = Util.getAShareType(aShareCode);
        if (type == DataLoadScreen.AH_TYPE_SH) {
            typeStr = ResManager.getText("SectorScreen.SH");
        } else if (type == DataLoadScreen.AH_TYPE_SZ) {
            typeStr = ResManager.getText("SectorScreen.SZ");
        } else {
            typeStr = "";
        }
        return typeStr;
    }

    public static String formatAShareCode(String code) {
        String ashareCode = code;
        if (code != null && StaticDataController.isSHShareCode(code) && !code.startsWith(ASHARE_SH)) {
            ashareCode = ASHARE_SH + code;
        } else if (code != null && StaticDataController.isSZShareCode(code) && !code.startsWith(ASHARE_SZ)) {
            ashareCode = ASHARE_SZ + formatCode(code, 6);
        }
        return ashareCode;
    }

    public static String formatCode(String code, int length) {
        if (code.length() < length) {
            int size = length - code.length();
            for (int i = 0; i < size; i++) {
                code = "0" + code;
            }
        }
        return code;
    }

    public static String getDisCode(String code) {
        String disCode = code;
        if (code != null && code.startsWith(ASHARE_SH)) {
            disCode = code.substring(ASHARE_SH.length());
        } else if (code != null && code.startsWith(ASHARE_SZ)) {
            disCode = code.substring(ASHARE_SZ.length());
        }
        return disCode;
    }

    public static boolean isAShareCodeWhenNotAShareRight(String code) {
        return isSHShareWhenNotSHRight(code) || isSZShareWhenNotSZRight(code);
    }

    public static boolean isETF(String code) {
        return StaticDataController.isETF(code);
    }

    public static int getCBBCNRType(String secCode) {
        return StaticDataController.getCBBCNRType(secCode);
    }

    public static String getToday() {
        return StaticDataController.getToday_HK();
    }

    // Edited By Kenneth, For AHFT v6.9
    public static String getAHFTCode(String indexCode) {
        return StaticDataController.getAHFTCode(indexCode);
    }

    public static boolean isAHFTIndex(String indexCode) {
        return StaticDataController.isAHFTIndex(indexCode);
    }

    public static String getAHFTKeyByValue(String indexCode) {
        return StaticDataController.getAHFTKeyByValue(indexCode);
    }

    // End Edited

    public static Dimension getJLayeredPaneLocation(Container component) {
        int x = component.getX();
        int y = component.getY();
        while (component.getParent() != null && !(component.getParent() instanceof JLayeredPane)) {
            component = component.getParent();
            x = x + component.getX();
            y = y + component.getY();
        }
        return new Dimension(x, y);
    }

    private static String[] months = { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov",
            "Dec" };

    public static String getEnglisMouth(int month) {
        month = month - 1;
        if (month < months.length && month >= 0) {
            return months[month];
        }
        return "";
    }

    public static int getPorfolioNum() {
        return Parameters.portfolioFiles;
    }

    public static int getPortfolioAShareCode() {
        return getPorfolioNum() + 1;
    }

    public static boolean limitAlarmWithIndexFut() {
        return true;
    }

    public static String formatAShareCodeAddZero(String newCode) {
        return formatCode(newCode, 6);
    }

    public static boolean checkCodeIfHaveRightToRequest(String code) {
        if (isSHShareWhenNotSHRight(code) && !AccessRightController.getInstance().isHaveSHShareAccessRight()) {
            return false;
        } else if (isSZShareWhenNotSZRight(code) && !AccessRightController.getInstance().isHaveSZShareAccessRight()) {
            return false;
        }
        return true;
    }

    private static boolean isSHShareWhenNotSHRight(String code) {
        if (code != null && code.startsWith(ASHARE_SH) && code.substring(ASHARE_SH.length()).length() == 6) {
            return true;
        }
        return false;
    }

    private static boolean isSZShareWhenNotSZRight(String code) {
        if (code != null && code.startsWith(ASHARE_SZ) && code.substring(ASHARE_SZ.length()).length() == 6) {
            return true;
        }
        return false;
    }

    public static String getDisplayTypeWhenAShare(String code) {
        String tyeStr = "";
        if (isSHShareWhenNotSHRight(code) || StaticDataController.isSHShareCode(code)) {
            tyeStr = ResManager.getText("SingleQuoteScreen.SH");
        } else if (isSZShareWhenNotSZRight(code) || StaticDataController.isSZShareCode(code)) {
            tyeStr = ResManager.getText("SingleQuoteScreen.SZ");
        }
        return tyeStr;
    }


	
    public static CASVCMType getCASVCMType(String code) {
        CASVCMType retVal= CASVCMType.NONE;

        StockInfo info = StaticDataController.getStockInfoMap().get(code);
        
        if(info != null){
            if((info.isCAS() ||info.isPOS()) && info.isVCM()){
                retVal= CASVCMType.BOTH;
            }else if(info.isCAS() ||info.isPOS()){
                retVal= CASVCMType.ONLY_CAS_POS;
            }else if(info.isVCM()){
                retVal= CASVCMType.ONLY_VCM;
            }
        }
        
        return retVal;
    }
    public static String getDelayAshareCode(String AShareCode) {
    	String retVal = AShareCode;
    	
        if ((AShareCode != null) && (!AShareCode.trim().equals(""))) {
    		if(AShareCode.matches("(^SZ\\.){0,1}[03][0-9]{5}")) {
    			retVal = AShareCode.replace("SZ.","A.");
    		}else if(AShareCode.matches("(^SH\\.){0,1}6[0-9]{5}")) {
    			retVal = AShareCode.replace("SH.","A.");
    		}
        }
        
        return retVal;
	
    }
    
    public static boolean validateAShareCode(String code) {
    	if (code != null && !code.trim().equals("")) {
            if (code.matches("((^SZ\\.){0,1}[03][0-9]{5})|((^SH\\.){0,1}6[0-9]{5})|((^A\\.){0,1}[036]{1}[0-9]{5})"))
                return true;    		
        }
        return false;
    }

    public static Double calcPremium(Double hPrice, Double aPrice, Double ratio) {
    	Double premium = null;
    		if(hPrice != null && aPrice != null && ratio!= null){
    			if(hPrice != 0.00 && aPrice != 0.00 && ratio!= 0.00) {
    				premium = (aPrice * ratio -hPrice) / hPrice;
    			}
    		}
    		
    	return premium;
    }
    

}
