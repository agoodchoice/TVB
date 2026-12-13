package com.etnet.utilities;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.DecimalFormat;
import java.util.regex.Pattern;

import javax.swing.JFrame;

import com.etnet.newsscreen.Calender;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;

/**
 * It's for formatting numbers.
 * 
 * @classname : NumberFormatter.java
 * @author : Chris
 * @version :
 * @date : 2009-12-9
 */

public class NumberFormatter {

    static DecimalFormat formatter = new DecimalFormat("0.00");
    static DecimalFormat longFormatter = new DecimalFormat("00000");

    public static double format(double value) {
        double formatd;
        if (value == 0) {
            formatd = 0;
        } else if (value == 1.00) {
            formatd = 1.00;
        } else {
            String formatsString = formatter.format(value);
            if (formatsString.equals("0.00")) {
                formatd = 0.01;
            } else if (formatsString.equals("1.00")) {
                formatd = 0.99;
            } else {
                formatd = Double.parseDouble(formatsString);
            }

        }
        return formatd;
    }

    /** Change 1,01 to 00001 */
    public static String formatLonger(String value) {
        if (value == null || value.trim().equals("")) {
            return "";
        }
        String format;
        format = longFormatter.format(Long.parseLong(value));
        return format;
    }

    /** Change 01, 0001, 00001 to 1 */
    public static String formatShorter(String value) {
        String result = value;
        for (int i = 0; i < value.length(); i++) {
            if (result.startsWith("0")) {
                result = result.substring(1);
            }
        }
        return result;
    }

    /**
     * Check the date by these conditions 1 If matches the formatter dd/mm/yyyy 2 If earlier than more than one year 3
     * If the end date is earlier than the start date
     */
    public static boolean checkSearchDate(String startDate, String endDate, JFrame frame) {
        // Pattern pattern =
        // Pattern.compile("^((((1[6-9]|[2-9]\\d)\\d{2})/(0?[13578]|1[02])/(0?[1-9]|[12]\\d|3[01]))|(((1[6-9]|[2-9]\\d)\\d{2})/(0?[13456789]|1[012])/(0?[1-9]|[12]\\d|30))|(((1[6-9]|[2-9]\\d)\\d{2})/0?2/(0?[1-9]|1\\d|2[0-9]))|(((1[6-9]|[2-9]\\d)(0[48]|[2468][048]|[13579][26])|((16|[2468][048]|[3579][26])00))/0?2-29/))$");
        if (!checkDatePattern(startDate) || !checkDatePattern(endDate)) {
            Util.showMessageDialog(frame, ResManager.getText("NewsScreen.Date_not_matches"));
            return false;
        } else {
            int startInt = getIntDate(startDate);
            int endInt = getIntDate(endDate);
            int today = Integer.parseInt(formatToYYYYMMDD(Calender.TODAY));
            int lastYear = today - 10000;
            if (startInt < lastYear) {

                Util.showMessageDialog(frame, ResManager.getText("NewsScreen.Start_Date_Earlier")
                        + Calender.TODAYOFLASTYEAR);
                return false;
            } else if (endInt < lastYear) {
                Util.showMessageDialog(frame, ResManager.getText("NewsScreen.End_Date_Earlier") + Calender.TODAY);
                return false;
            } else if (startInt > endInt) {
                Util.showMessageDialog(frame, ResManager.getText("NewsScreen.Date_Past"));
                return false;
            }
        }
        return true;
    }

    private static boolean checkDatePattern(String date) {
        Pattern pattern = Pattern.compile("\\d{2}/\\d{2}/\\d{4}");

        if (!pattern.matcher(date).matches()) {

            return false;
        } else {
            int yyyy = Integer.parseInt(date.substring(6));
            int mm = Integer.parseInt(date.substring(3, 5));
            int dd = Integer.parseInt(date.substring(0, 2));
            int dateV = yyyy * 10000 + mm * 100 + dd;
            if (!isLegality(yyyy, mm, dd)) {
                return false;
            }
        }
        return true;
    }

    public static int getIntDate(String date) {
        int yyyy = Integer.parseInt(date.substring(6));
        int mm = Integer.parseInt(date.substring(3, 5));
        int dd = Integer.parseInt(date.substring(0, 2));
        int dateV = yyyy * 10000 + mm * 100 + dd;
        return dateV;
    }

    private static boolean isLegality(int y, int m, int d) {
        boolean bRet = false;
        if (m == 2) {
            if (isLeapYear(y)) {
                if (d > 0 && d < 30) {
                    bRet = true;
                }
            } else {
                if (d > 0 && d < 29) {
                    bRet = true;
                }
            }
        }
        if (m > 0 && m < 13 && m != 2) {
            if (m > 7) {
                m = m - 7;
            }
            if (m % 2 == 0) {
                if (d > 0 && d < 31) {
                    bRet = true;
                }
            } else {
                if (d > 0 && d < 32) {
                    bRet = true;
                }
            }
        }
        // }
        return bRet;
    }

    private static boolean isLeapYear(int y) {
        boolean bRet = true;
        if (y % 400 == 0) {
            bRet = true;
        } else if (y % 100 == 0) {
            bRet = false;
        } else if (y % 4 == 0) {
            bRet = true;
        } else {
            bRet = false;
        }
        return bRet;
    }

    /** Change the form from dd/mm/yyyy to yyyymmdd */
    public static String formatToYYYYMMDD(String value) {
        String result = "";
        String dd = value.substring(0, 2);
        String mm = value.substring(3, 5);
        String yyyy = value.substring(6);
        result = yyyy + mm + dd;
        return result;
    }

    public static String formatFromYYYYMMDDHHMM(String time) {
        String formatTime = "";
        if (time != null && !time.trim().equals("")) {
            String year = time.substring(0, 4);
            String month = time.substring(4, 6);
            String day = time.substring(6, 8);
            String hour = time.substring(8, 10);
            String minute = time.substring(10, 12);
            formatTime = day + "/" + month + "/" + year + " " + hour + ":" + minute;
        }
        return formatTime;
    }

    public static void main(String[] args) {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String s = "";
        try {
            while (!(s = br.readLine()).equals("end")) {
                // System.out.println(formatLonger(s));
                // System.out.println(checkDatePattern(s));
            }
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

}
