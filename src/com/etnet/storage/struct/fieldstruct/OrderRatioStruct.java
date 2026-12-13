package com.etnet.storage.struct.fieldstruct;

import java.util.Map;

public class OrderRatioStruct {
    private BidAskSummaryMap bidAskSummaryMap;
    private Double orderRatio;
    private int orderNum;

    public OrderRatioStruct(int orderNum) {
        this.orderNum = orderNum;
    }

    public void calculateOrderRatio() {
        Double value = null;
        if (bidAskSummaryMap != null) {
            Map<Integer, BidAskSummaryStruct> map = bidAskSummaryMap.getMap();
            BidAskSummaryStruct struct = null;
            String volume = "";
            Double bidTotalVolume = 0D;
            Double askTotalVolume = 0D;
            for (int i = 0; i < orderNum; i++) {
                struct = map.get(i);
                if (struct != null) {
                    if ((volume = struct.getBidVolume()) != null) {
                        bidTotalVolume = bidTotalVolume + StringToDouble(volume);
                    }
                    if ((volume = struct.getAskVolume()) != null) {
                        askTotalVolume = askTotalVolume + StringToDouble(volume);
                    }
                }
            }

            if ((bidTotalVolume + askTotalVolume) != 0) {
                value = (bidTotalVolume - askTotalVolume) / (bidTotalVolume + askTotalVolume) * 100;
            }
        }
        this.setOrderRatio(value);
    }

    public static void main(String[] args) {
        String str = "0";
        Double val = StringToDouble(str);

    }

    private static Double StringToDouble(String str) {
        Double value = 0D;
        if (str != null) {
            str = str.trim();
            if (str.length() > 0) {
                int nPos = str.length() - 1;
                String numberStr = str.substring(0, nPos);
                if (numberStr.length() > 1) {
                    value = Double.parseDouble(numberStr);
                }
                char ch = str.charAt(nPos);
                if (ch == 'M' || ch == 'm') {
                    value *= 1000000;
                } else if (ch == 'K' || ch == 'k') {
                    value *= 1000;
                } else {
                    value = Double.parseDouble(str);
                }
            }
        }
        return value;
    }

    public BidAskSummaryMap getBidAskSummaryMap() {
        return bidAskSummaryMap;
    }

    public void setBidAskSummaryMap(BidAskSummaryMap bidAskSummaryMap) {
        this.bidAskSummaryMap = bidAskSummaryMap;
    }

    public Double getOrderRatio() {
        return orderRatio;
    }

    public void setOrderRatio(Double orderRatio) {
        this.orderRatio = orderRatio;
    }
}
