package com.etnet.storage.structformatter;

import java.util.List;

import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.utilities.NumberFormatter;

/**
 * FieldID = 88 buySellTurnoverRatioBar
 * 
 * @classname : BuySellFormatter.java
 * @author : Chris
 * @version :
 * @date : 2009-12-4
 */

public class BuySellFormatter extends FieldFormatter {
    private static BuySellFormatter buySellFormatter;

    public static BuySellFormatter getInstance() {
        if (buySellFormatter == null) {
            buySellFormatter = new BuySellFormatter();
        }
        return buySellFormatter;
    }

    private BuySellFormatter() {

    }

    public BuySellBarStruct formatData(double bidAM, double bidPM, double askAM, double askPM) {

        BuySellBarStruct buySellBarStruct = new BuySellBarStruct();

        double total = bidAM + askAM + bidPM + askPM;
        double bidTotal = bidAM + bidPM;
        double askTotal = askAM + askPM;

        double bidPer = 0;
        double askPer = 0;
        if (total != 0) {
            bidPer = bidTotal / total;
            askPer = askTotal / total;
        }
        double bidPerF = NumberFormatter.format(bidPer);
        double askPerF = NumberFormatter.format(askPer);

        double bidAMPer = 0.0;
        double askAMPer = 0.0;
        double bidPMPer = 0.0;
        double askPMPer = 0.0;

        if (bidTotal != 0) {
            bidAMPer = bidAM / bidTotal;
            bidPMPer = bidPM / bidTotal;
        }
        double bidAMPerF = NumberFormatter.format(bidAMPer);
        double bidPMPerF = NumberFormatter.format(bidPMPer);

        if (askTotal != 0) {
            askAMPer = askAM / askTotal;
            askPMPer = askPM / askTotal;
        }
        double askAMPerF = NumberFormatter.format(askAMPer);
        double askPMPerF = NumberFormatter.format(askPMPer);

        buySellBarStruct.setBidPer(bidPerF);
        buySellBarStruct.setAskPer(askPerF);
        buySellBarStruct.setBidAMPer(bidAMPerF);
        buySellBarStruct.setAskAMPer(askAMPerF);
        buySellBarStruct.setBidPMPer(bidPMPerF);
        buySellBarStruct.setAskPMPer(askPMPerF);

        return buySellBarStruct;

    }

    /**
     * 88 : 17514460|12120540|0|0
     */

    public String getField() {
        // TODO Auto-generated method stub
        return field;
    }

    IQStorageController iqStorageController;

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public Object formatList(List value) {
        return null;
    }

    public Object formatString(String value) {
        String string = value;
        String[] values = string.split("\\|");
        BuySellBarStruct buySellBarStruct = new BuySellBarStruct();
        if (values.length == 4) {
            double bidAM = Double.parseDouble(values[0]);
            double askAM = Double.parseDouble(values[1]);
            double bidPM = Double.parseDouble(values[2]);
            double askPM = Double.parseDouble(values[3]);

            double total = bidAM + askAM + bidPM + askPM;
            double bidTotal = bidAM + bidPM;
            double askTotal = askAM + askPM;

            double bidPer = 0;
            double askPer = 0;
            if (total != 0) {
                bidPer = bidTotal / total;
                askPer = askTotal / total;
            }
            double bidPerF = NumberFormatter.format(bidPer);
            double askPerF = NumberFormatter.format(askPer);

            double bidAMPer = 0.0;
            double askAMPer = 0.0;
            double bidPMPer = 0.0;
            double askPMPer = 0.0;

            if (bidTotal != 0) {
                bidAMPer = bidAM / bidTotal;
                bidPMPer = bidPM / bidTotal;
            }
            double bidAMPerF = NumberFormatter.format(bidAMPer);
            double bidPMPerF = NumberFormatter.format(bidPMPer);

            if (askTotal != 0) {
                askAMPer = askAM / askTotal;
                askPMPer = askPM / askTotal;
            }
            double askAMPerF = NumberFormatter.format(askAMPer);
            double askPMPerF = NumberFormatter.format(askPMPer);

            buySellBarStruct.setBidPer(bidPerF);
            buySellBarStruct.setAskPer(askPerF);
            buySellBarStruct.setBidAMPer(bidAMPerF);
            buySellBarStruct.setAskAMPer(askAMPerF);
            buySellBarStruct.setBidPMPer(bidPMPerF);
            buySellBarStruct.setAskPMPer(askPMPerF);

        }
        iqStorageController.getIQStorage(code).getFieldValueMap().put(field, buySellBarStruct);
        return buySellBarStruct;
    }

}
