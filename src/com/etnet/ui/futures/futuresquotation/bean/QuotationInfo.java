package com.etnet.ui.futures.futuresquotation.bean;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.struct.fieldstruct.BidAskQtyStruct;
import com.etnet.ui.ResManager;

public class QuotationInfo {
    private String code;
    private String name;
    private String realCode;
    
    //Original data in map
    protected Map<String, Object> fieldToValueMap = new HashMap<String, Object>();
    
    ResManager rm = ResManager.getInstance();    
    
    //Calculated data
    private String askVolume;// 119 FutureSingleQty
    private String bidVolume;
    private Double perPrice;// turnover/volume
    private String lhigh;//
    private String llow;//
    private String finalDate;//
    
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setValue(String key, Object value) {
        if (key != null && fieldIds.contains(key)) {
            if (key.equals(rm.getFieldID("FutureSingleQty"))) {
                this.setBidAskVolume((BidAskQtyStruct) value);
            } else if (key.equals(rm.getFieldID("turnover")) || key.equals(rm.getFieldID("noOfTransaction"))) {
                fieldToValueMap.put(key, value);
                Long noOfTransaction = (Long) this.getValue(rm.getFieldID("noOfTransaction"));
                Long turnover = (Long) this.getValue(rm.getFieldID("turnover"));
                if (noOfTransaction != null && turnover != null && noOfTransaction != 0) {
                    this.setPerPrice(turnover / noOfTransaction.doubleValue());
                }
            } else if (value == null) {

            } else {
                fieldToValueMap.put(key, value);
            }
        }
    }

    public Object getValue(String key) {
        return fieldToValueMap.get(key);
    }



    static Set<String> fieldIds = new HashSet<String>();
    {
        fieldIds.add(rm.getFieldID("FutureSingleQty"));
        fieldIds.add(rm.getFieldID("ask"));
        fieldIds.add(rm.getFieldID("bid"));
        fieldIds.add(rm.getFieldID("nominal"));
        fieldIds.add(rm.getFieldID("FutureLastQty"));
        fieldIds.add(rm.getFieldID("change"));
        fieldIds.add(rm.getFieldID("perChange"));
        fieldIds.add(rm.getFieldID("Premium"));
        fieldIds.add(rm.getFieldID("turnover"));
        fieldIds.add(rm.getFieldID("noOfTransaction"));
        fieldIds.add(rm.getFieldID("FutureLastIndicator"));

        fieldIds.add(rm.getFieldID("close"));
        fieldIds.add(rm.getFieldID("open"));
        fieldIds.add(rm.getFieldID("high"));
        fieldIds.add(rm.getFieldID("low"));
        fieldIds.add(rm.getFieldID("FuturePrvVol"));
        fieldIds.add(rm.getFieldID("FutureChgVol"));
        fieldIds.add(rm.getFieldID("FutureGOI"));
        fieldIds.add(rm.getFieldID("FutureChgGOI"));
        fieldIds.add(rm.getFieldID("FutureNOI"));
        fieldIds.add(rm.getFieldID("FutureChgNOI"));

        fieldIds.add(rm.getFieldID("FutureEAS"));

        fieldIds.add(rm.getFieldID("volume"));
        fieldIds.add(rm.getFieldID("SLHigh"));
        fieldIds.add(rm.getFieldID("SLLow"));
        fieldIds.add(rm.getFieldID("expiryDate"));
		
		// VCM Elligible
        fieldIds.add(rm.getFieldID("S_VCMIndicator"));
        // VCM Event happen
        fieldIds.add(rm.getFieldID("D_VcmTrigger"));
    }

    // add 122 LastIndicator


    public void setBidAskVolume(BidAskQtyStruct struct) {
        if (struct != null) {
            askVolume = struct.getAsk();
            bidVolume = struct.getBid();
        }
    }

    public String getAskVolume() {
        return askVolume;
    }

    public void setAskVolume(String askVolume) {
        this.askVolume = askVolume;
    }

    public String getBidVolume() {
        return bidVolume;
    }

    public void setBidVolume(String bidVolume) {
        this.bidVolume = bidVolume;
    }

    //
    // public Double getNominal() {
    // return nominal;
    // }
    //
    // public void setNominal(Double nominal) {
    // this.nominal = nominal;
    // }
    //
    // public String getNominalVolume() {
    // return nominalVolume;
    // }
    //
    // public void setNominalVolume(String nominalVolume) {
    // this.nominalVolume = nominalVolume;
    // }
    //
    // public Double getChange() {
    // return change;
    // }
    //
    // public void setChange(Double change) {
    // this.change = change;
    // }
    //
    // public Double getPerChange() {
    // return perChange;
    // }
    //
    // public void setPerChange(Double perChange) {
    // this.perChange = perChange;
    // }
    //
    // public Double getPremium() {
    // return premium;
    // }
    //
    // public void setPremium(Double premium) {
    // this.premium = premium;
    // }
    //
    // public Long getTurnover() {
    // return turnover;
    // }
    //
    // public void setTurnover(Long turnover) {
    // this.turnover = turnover;
    // if (turnover != null && volume != null && volume != 0) {
    // Double d = turnover.doubleValue();
    // this.perPrice = d / volume;
    // }
    // }
    //
    // public Long getVolume() {
    // return volume;
    // }
    //
    // public void setVolume(Long volume) {
    // this.volume = volume;
    // if (turnover != null && volume != null && volume != 0) {
    // Double d = turnover.doubleValue();
    // this.perPrice = d / volume;
    // }
    // }

    public Double getPerPrice() {
        return perPrice;
    }

    public void setPerPrice(Double perPrice) {
        this.perPrice = perPrice;
    }

    // public Double getClose() {
    // return close;
    // }
    //
    // public void setClose(Double close) {
    // this.close = close;
    // }
    //
    // public Double getOpen() {
    // return open;
    // }
    //
    // public void setOpen(Double open) {
    // this.open = open;
    // }
    //
    // public Double getHigh() {
    // return high;
    // }
    //
    // public void setHigh(Double high) {
    // this.high = high;
    // }
    //
    // public Double getLow() {
    // return low;
    // }
    //
    // public void setLow(Double low) {
    // this.low = low;
    // }

    public String getLhigh() {
        return lhigh;
    }

    public void setLhigh(String lhigh) {
        this.lhigh = lhigh;
    }

    public String getLlow() {
        return llow;
    }

    public void setLlow(String llow) {
        this.llow = llow;
    }

    // public String getLastDayVolume() {
    // return lastDayVolume;
    // }
    //
    // public void setLastDayVolume(String lastDayVolume) {
    // this.lastDayVolume = lastDayVolume;
    // }
    //
    // public String getLastDayChange() {
    // return lastDayChange;
    // }
    //
    // public void setLastDayChange(String lastDayChange) {
    // this.lastDayChange = lastDayChange;
    // }
    //
    // public Long getGoi() {
    // return goi;
    // }
    //
    // public void setGoi(Long goi) {
    // this.goi = goi;
    // }
    //
    // public Long getGoiChange() {
    // return goiChange;
    // }
    //
    // public void setGoiChange(Long goiChange) {
    // this.goiChange = goiChange;
    // }
    //
    // public Long getNoi() {
    // return noi;
    // }
    //
    // public void setNoi(Long noi) {
    // this.noi = noi;
    // }
    //
    // public Long getNoiChange() {
    // return noiChange;
    // }
    //
    // public void setNoiChange(Long noiChange) {
    // this.noiChange = noiChange;
    // }
    //
    // public String getEas() {
    // return eas;
    // }
    //
    // public void setEas(String eas) {
    // this.eas = eas;
    // }
    //    
    // public Double getAskPrice() {
    // return askPrice;
    // }
    //    
    // public void setAskPrice(Double askPrice) {
    // this.askPrice = askPrice;
    // }
    //    
    // public Double getBidPrice() {
    // return bidPrice;
    // }
    //    
    // public void setBidPrice(Double bidPrice) {
    // this.bidPrice = bidPrice;
    // }

    public String getFinalDate() {
        return finalDate;
    }

    public void setFinalDate(String finalDate) {
        this.finalDate = finalDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRealCode() {
        return realCode;
    }

    public void setRealCode(String realCode) {
        this.realCode = realCode;
    }
}
