package com.etnet.ui.formatter;

import java.awt.Component;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JOptionPane;

import org.jfree.util.Log;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQOptionPane;

public class Util {
    public static String formatDecimal(Double d, int noOfDecimal) {
        String pattern = null;
        DecimalFormat decimalformat = null;
        if (d != null) {
            if (Double.isNaN(d) || Double.isInfinite(d) || noOfDecimal < 0)
                return "";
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
            }
        }
        return "";
    }

    public static String formatDecimal(double obj, String formart) {
        DecimalFormat df = new DecimalFormat(formart);
        return df.format(obj);
    }

    public static boolean isPositiveInt(String value) {
        try {
            int temp = Integer.parseInt(value);
            if ((temp > 0)) {
                return true;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        return false;
    }

    public static boolean isNumeric(String str) {
        if (str != null && !str.equals("")) {
            Pattern pattern = Pattern.compile("^[-\\+]?[.\\d]*$");
            Matcher isNum = pattern.matcher(str);
            if (isNum.matches()) {
                return true;
            }
        }
        return false;
    }

    public static boolean isInteger(String str) {
        if (str != null && !str.equals("")) {
            Pattern pattern = Pattern.compile("^[-\\+]?[\\d]*$");
            return pattern.matcher(str).matches();
        }
        return false;
    }

    public static boolean isPureInteger(String str) {
        if (str != null && !str.equals("")) {
            Pattern pattern = Pattern.compile("0|[1-9]\\d*");
            return pattern.matcher(str).matches();
        }
        return false;
    }

    public static boolean isDouble(String str) {
        if (str != null && !str.equals("")) {
            Pattern pattern = Pattern.compile("^[-\\+]?[.\\d]*$");
            return pattern.matcher(str).matches();
        }
        return false;
    }

    public static boolean isPureDouble(String str) {
        if (str != null && !str.equals("")) {
            Pattern pattern = Pattern.compile("(0|[1-9]\\d*).?\\d*");
            return pattern.matcher(str).matches();
        }
        return false;
    }

    public static String formatSign(Double value) {
        if (value != null) {
            if (value > 0) {
                return "+" + value;
            } else {
                return value.toString();
            }
        }
        return "";
    }

    public static String formatSign(Long value) {
        if (value != null) {
            if (value > 0) {
                return "+" + value;
            } else {
                return value.toString();
            }
        }
        return "";
    }

    public static String formatSign(String numStr) {
        if (numStr != null && !numStr.equals("")) {
            if (isNumeric(numStr) && Double.parseDouble(numStr) > 0) {
                return "+" + numStr;
            } else {
                return numStr;
            }
        }
        return "";
    }

    public static String formatDate(Object dateStr, String srcPattern, String targetPattern) {
        if (dateStr != null && !dateStr.toString().equals("")) {
            SimpleDateFormat format = new SimpleDateFormat(srcPattern);
            try {
                Date date = format.parse(dateStr.toString());
                format = new SimpleDateFormat(targetPattern);
                return format.format(date);
            } catch (ParseException e) {
                Log.error(e.getMessage(), e);
            }
        }
        return "";
    }

    public static String formatString(String s) {
        if (s != null)
            return s;
        else
            return "";
    }

    public static void showMessageDialog(Component parentComponent, String message) {
        String[] options = { ResManager.getText("ConfirmDialog.Ok") };
        String title = ResManager.getText("ConfirmDialog.Message");
        IQOptionPane.showOptionDialog(parentComponent, message, title, JOptionPane.INFORMATION_MESSAGE,
                                      JOptionPane.INFORMATION_MESSAGE, null, options, JOptionPane.OK_OPTION);
    }
}
