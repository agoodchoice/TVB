package com.etnet.ui.util;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;

public class GeneralUtilities {

    static DateFormat df = new SimpleDateFormat("dd/MM/yy");
    static DateFormat df2 = new SimpleDateFormat("yyyyMMdd");

    public static boolean isWarrCBBCEventReminderExpired(String lastTrandingTime) {
        boolean ret = false;

        // Vector<String> tradeDay = StaticDataController.getTradingDay();
        try {
            Date targetDate = df.parse(lastTrandingTime);
            // Date currDate2 = df2.parse(tradeDay.get(5));
            Date currDate = df2.parse(StaticDataController.getToday_HK());

            Calendar targetCalendar = Calendar.getInstance();
            Calendar currCalendar = Calendar.getInstance();

            targetCalendar.setTime(targetDate);
            currCalendar.setTime(currDate);
            if (targetCalendar.before(currCalendar)) {
                ret = true;
            } else {
                ret = false;
            }

        } catch (ParseException e) {
            e.printStackTrace();
        }

        return ret;
    }

    public static String getWarrCBBCEventReminderMessage(int warrCBBCavailableTradingDay) {
        String ret = "";
        if (warrCBBCavailableTradingDay < 5) {
            String eventText = ResManager.getText("SingleQuoteScreen.lastTrandingEventReminderName");
            String dayText = "";
            if (warrCBBCavailableTradingDay == 0) {
                dayText = ResManager.getText("GeneralUtilities.Today_Event");
            } else if (warrCBBCavailableTradingDay == 1) {
                dayText = ResManager.getText("GeneralUtilities.NextTranDay_Event");
            } else {
                dayText = ResManager.getText("GeneralUtilities.TranDay_Event");
                if (ResManager.getLanguage() == ResManager.ENG) {
                    dayText = " " + dayText + " ";
                    dayText = warrCBBCavailableTradingDay + dayText;
                    return "( " + dayText + eventText + " )";

                }
                dayText = warrCBBCavailableTradingDay + dayText;
            }
            ret = "( " + dayText + eventText + " )";
        } else {
            ret = null;
        }
        return ret;
    }

    public static String formmaterCurrency(String currency) {
        String result = "";
        if (currency.contains("(") && currency.contains(")")) {
            String temp = currency.substring(currency.indexOf("("), currency.indexOf(")") + 1);
            if (temp.length() > 2) {
                result = currency;
            } else {
                result = currency.substring(0, currency.indexOf("("));
            }
        } else {
            result = currency;
        }
        return result;
    }

}
