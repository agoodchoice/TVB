package com.etnet.ui.monitorlist.bean;

import java.util.HashMap;
import java.util.Map;

import com.etnet.storage.struct.sortedstruct.MyComparable;
import com.etnet.storage.struct.sortedstruct.S_Double;
import com.etnet.storage.struct.sortedstruct.S_Integer;
import com.etnet.storage.struct.sortedstruct.S_Long;
import com.etnet.storage.struct.sortedstruct.S_String;
import com.etnet.storage.struct.sortedstruct.SortedStruct;
import com.etnet.ui.ResManager;

public class Info implements SortedStruct {
    private String code = null;
    private String tcName = null;
    private String scName = null;
    private String enName = null;
    private String tcIssuerName = null;
    private String scIssuerName = null;
    private String enIssuerName = null;
    private String type = null;
    private Double nominal = null;
    private Double chg = null;
    private Double percentChg = null;
    private Long turnover = null;
    private Long noOfTran = null;
    private Double bid = null;
    private Double ask = null;
    private Double strikePrice = null;
    private Double IV = null;
    private Double perMoneyness = null;
    private Double percentPrem = null;
    private Double EGratio = null;
    private Long availableTrDay = null;

    private Double callPrice = null;
    private Double perChgToCallPrice = null;
    private Double moneyness = null;

    private Double GRatio = null;
    private Double perOutQty = null;
    private Long outQty = null;
    private String expiryDate = null;

    private Double entitlementRatio = null;
    private Double delta = null;

    private boolean called = false;

	private Double PotentialReturn = null;
    private String InoutofRange = null;
    private Double DistanceToStrikeRate = null;
    private Double UpperStrike = null;
    private Double LowerStrike = null;
    private Double DistanceToUpperRate = null;
    private Double DistanceToLowerRate = null;
    
    private Double DistanceToUpper = null;
    private Double DistanceToLower = null;
    
    private Double RangeWidth = null;
    
    public String toString() {
    	return code +"-" + InoutofRange +"-- " + turnover;
    }
    
    public Double getPotentialReturn() {
		return PotentialReturn;
	}

	public Double getDistanceToUpper() {
		return DistanceToUpper;
	}

	public void setDistanceToUpper(Double distanceToUpper) {
		DistanceToUpper = distanceToUpper;
	}

	public Double getDistanceToLower() {
		return DistanceToLower;
	}

	public void setDistanceToLower(Double distanceToLower) {
		DistanceToLower = distanceToLower;
	}

	public void setPotentialReturn(Double potentialReturn) {
		this.PotentialReturn = potentialReturn;
		this.s_PotentialReturn.setValue(this.PotentialReturn);
	}

	public String getInoutofRange() {
		return InoutofRange;
	}

	public void setInoutofRange(String inoutofRange) {
		if(inoutofRange!= null && inoutofRange.length() == 0) {
			// inoutofRange = null;
			inoutofRange = "Z";
		}
		
		this.InoutofRange = inoutofRange;
		
		this.s_InoutofRange.setValue(this.InoutofRange);
	}

	public Double getDistanceToStrikeRate() {
		return DistanceToStrikeRate;
	}

	public void setDistanceToStrikeRate(Double distanceToStrike) {
		DistanceToStrikeRate = distanceToStrike;
		this.s_DistanceToStrikeRate.setValue(this.DistanceToStrikeRate);
	}

	public Double getUpperStrike() {
		return UpperStrike;
	}

	public void setUpperStrike(Double upperStrike) {
		UpperStrike = upperStrike;
		this.s_UpperStrike.setValue(this.UpperStrike);
	}

	public Double getLowerStrike() {
		return LowerStrike;
	}

	public void setLowerStrike(Double lowerStrike) {
		LowerStrike = lowerStrike;
		this.s_LowerStrike.setValue(this.LowerStrike);
	}

	public Double getDistanceToUpperRate() {
		return DistanceToUpperRate;
	}

	public void setDistanceToUpperRate(Double distanceToUpperPercent) {
		DistanceToUpperRate = distanceToUpperPercent;
		this.s_DistanceToUpperRate.setValue(this.DistanceToUpperRate);
	}

	public Double getDistanceToLowerRate() {
		return DistanceToLowerRate;
	}

	public void setDistanceToLowerRate(Double distanceToLowerPercent) {
		DistanceToLowerRate = distanceToLowerPercent;
		this.s_DistanceToLowerRate.setValue(this.DistanceToLowerRate);
	}

	public Double getRangeWidth() {
		return RangeWidth;
	}

	public void setRangeWidth(Double rangeWidth) {
		RangeWidth = rangeWidth;
		this.s_RangeWidth.setValue(this.RangeWidth);
	}
    
    public boolean isCalled() {
        return called;
    }

    public void setCalled(boolean called) {
        this.called = called;
    }

    private S_Integer s_Code;

    private S_String s_TcIssuerName;
    private S_String s_ScIssuerName;
    private S_String s_EnIssuerName;

    private S_String s_TcName;
    private S_String s_ScName;
    private S_String s_EnName;

    private S_String s_Type;
    private S_Double s_Nominal;
    private S_Double s_Chg;
    private S_Double s_PercentChg;
    private S_Long s_Turnover;
    private S_Long s_NoOfTran;
    private S_Double s_Bid;
    private S_Double s_Ask;
    private S_Double s_StrikePrice;
    private S_Double s_IV;
    private S_Double s_PerMoneyness;
    private S_Double s_PercentPrem;
    private S_Double s_EGratio;
    private S_Long s_AvailableTrDay;

    private S_Double s_CallPrice;
    private S_Double s_PerChgToCallPrice;
    private S_Double s_Moneyness;

    private S_Double s_GRatio;
    private S_Double s_perOutQty;
    private S_Long s_outQty;
    private S_String s_expiryDate;

    private S_Double s_entitmentRatio;
    private S_Double s_delta;

	private S_Double s_PotentialReturn = new S_Double();
    private S_String s_InoutofRange = new S_String();
    private S_Double s_DistanceToStrikeRate = new S_Double();
    
    private S_Double s_UpperStrike = new S_Double();
    private S_Double s_LowerStrike = new S_Double();
    private S_Double s_DistanceToUpperRate = new S_Double();
    private S_Double s_DistanceToLowerRate = new S_Double();
    private S_Double s_RangeWidth = new S_Double();    

    /** The map is for mapping the relationship of fieldIDs and the datastruct in this struct */
    Map<Object, MyComparable> fieldMap;

    public Info() {
        initSortObject();
    }

    private void initSortObject() {
        fieldMap = new HashMap<Object, MyComparable>();

        // s_Code = new S_String();
        s_Code = new S_Integer();
        fieldMap.put(ResManager.getFieldID("code"), s_Code);

        s_TcIssuerName = new S_String();
        fieldMap.put(ResManager.getFieldID("IssuerShortTcName"), s_TcIssuerName);
        s_ScIssuerName = new S_String();
        fieldMap.put(ResManager.getFieldID("IssuerShortScName"), s_ScIssuerName);
        s_EnIssuerName = new S_String();
        fieldMap.put(ResManager.getFieldID("IssuerShortEnName"), s_EnIssuerName);

        s_TcName = new S_String();
        fieldMap.put(ResManager.getFieldID("nameTChi"), s_TcName);
        s_ScName = new S_String();
        fieldMap.put(ResManager.getFieldID("nameSChi"), s_ScName);
        s_EnName = new S_String();
        fieldMap.put(ResManager.getFieldID("nameEng"), s_EnName);

        s_Type = new S_String();
        fieldMap.put(ResManager.getFieldID("secType"), s_Type);

        s_Nominal = new S_Double();
        fieldMap.put(ResManager.getFieldID("nominal"), s_Nominal);

        s_Chg = new S_Double();
        fieldMap.put(ResManager.getFieldID("change"), s_Chg);

        s_PercentChg = new S_Double();
        fieldMap.put(ResManager.getFieldID("perChange"), s_PercentChg);

        s_Turnover = new S_Long();
        fieldMap.put(ResManager.getFieldID("turnover"), s_Turnover);

        s_NoOfTran = new S_Long();
        fieldMap.put(ResManager.getFieldID("noOfTransaction"), s_NoOfTran);

        s_Bid = new S_Double();
        fieldMap.put(ResManager.getFieldID("bid"), s_Bid);

        s_Ask = new S_Double();
        fieldMap.put(ResManager.getFieldID("ask"), s_Ask);

        s_StrikePrice = new S_Double();
        fieldMap.put(ResManager.getFieldID("exercsePrice"), s_StrikePrice);

        s_IV = new S_Double();
        fieldMap.put(ResManager.getFieldID("perIV"), s_IV);

        s_PerMoneyness = new S_Double();
        fieldMap.put(ResManager.getFieldID("PerMoneyness"), s_PerMoneyness);

        s_PercentPrem = new S_Double();
        fieldMap.put(ResManager.getFieldID("perPremium"), s_PercentPrem);

        s_EGratio = new S_Double();
        fieldMap.put(ResManager.getFieldID("effectiveGearingRatio"), s_EGratio);

        s_AvailableTrDay = new S_Long();
        fieldMap.put(ResManager.getFieldID("availableTradingDay"), s_AvailableTrDay);

        s_CallPrice = new S_Double();
        fieldMap.put(ResManager.getFieldID("callPrice"), s_CallPrice);

        s_PerChgToCallPrice = new S_Double();
        fieldMap.put(ResManager.getFieldID("PerChgToCallPrice"), s_PerChgToCallPrice);

        s_Moneyness = new S_Double();
        fieldMap.put(ResManager.getFieldID("PerMoneyness"), s_Moneyness);

        s_GRatio = new S_Double();
        fieldMap.put(ResManager.getFieldID("gearingRatio"), s_GRatio);

        s_perOutQty = new S_Double();
        fieldMap.put(ResManager.getFieldID("perOutstandingQuantity"), s_perOutQty);

        s_outQty = new S_Long();
        fieldMap.put(ResManager.getFieldID("outstandingQuantity"), s_outQty);

        s_expiryDate = new S_String();
        fieldMap.put(ResManager.getFieldID("expiryDate"), s_expiryDate);

        s_entitmentRatio = new S_Double();
        fieldMap.put(ResManager.getFieldID("entitlementRatio"), s_entitmentRatio);

        s_delta = new S_Double();
        fieldMap.put(ResManager.getFieldID("delta"), s_delta);
        
        
        handleOneDoubleField("D_PotentialReturn", s_PotentialReturn);
        handleOneStringField("D_isInTheRange", s_InoutofRange);
        
        handleOneDoubleField("D_StrikeDistanceRate", s_DistanceToStrikeRate);
        
        handleOneDoubleField("D_UpperStrikePrice", s_UpperStrike);
        
        handleOneDoubleField("D_LowerStrikePrice", s_LowerStrike);
        
        handleOneDoubleField("D_UpperStrikeDistanceRate", s_DistanceToUpperRate);
        handleOneDoubleField("D_LowerStrikeDistanceRate", s_DistanceToLowerRate);
        handleOneDoubleField("D_StrikeWidth", s_RangeWidth);
		
//        DistanceToUpper = null;
//        DistanceToLower = null;

    }
    
    private void handleOneDoubleField(String fieldName, S_Double  s_Double) {
    	//s_Double =  new S_Double();
    	fieldMap.put(ResManager.getFieldID(fieldName), s_Double);
    }
    
    private void handleOneStringField(String fieldName, S_String  s_String) {
    	// s_String =  new S_String();
    	fieldMap.put(ResManager.getFieldID(fieldName), s_String);
    }
    
    public Map getFieldMap() {
        return this.fieldMap;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
        this.s_Code.setValue(code);
    }

    public String getTcName() {
        return tcName;
    }

    public void setTcName(String tcName) {
        this.tcName = tcName;
        this.s_TcName.setValue(tcName);
    }

    public String getScName() {
        return scName;
    }

    public void setScName(String scName) {
        this.scName = scName;
        this.s_TcName.setValue(scName);
    }

    public String getEnName() {
        return enName;
    }

    public void setEnName(String enName) {
        this.enName = enName;
        this.s_EnName.setValue(enName);
    }

    public String getTcIssuerName() {
        return tcIssuerName;
    }

    public void setTcIssuerName(String issuerName) {
        this.tcIssuerName = issuerName;
        this.s_TcIssuerName.setValue(issuerName);
    }

    public String getScIssuerName() {
        return scIssuerName;
    }

    public void setScIssuerName(String scIssuerName) {
        this.scIssuerName = scIssuerName;
        this.s_ScIssuerName.setValue(scIssuerName);
    }

    public String getEnIssuerName() {
        return enIssuerName;
    }

    public void setEnIssuerName(String enIssuerName) {
        this.enIssuerName = enIssuerName;
        this.s_EnIssuerName.setValue(enIssuerName);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
        this.s_Type.setValue(type);
    }

    public Double getNominal() {
        return nominal;
    }

    public void setNominal(Double nominal) {
        this.nominal = nominal;
        this.s_Nominal.setValue(nominal);
    }

    public Double getChg() {
        return chg;
    }

    public void setChg(Double chg) {
        this.chg = chg;
        this.s_Chg.setValue(chg);
    }

    public Double getPercentChg() {
        return percentChg;
    }

    public void setPercentChg(Double percentChg) {
        this.percentChg = percentChg;
        this.s_PercentChg.setValue(percentChg);
    }

    public Long getTurnover() {
        return turnover;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
        this.s_Turnover.setValue(turnover);
    }

    public Long getNoOfTran() {
        return noOfTran;
    }

    public void setNoOfTran(Long noOfTran) {
        this.noOfTran = noOfTran;
        this.s_NoOfTran.setValue(noOfTran);
    }

    public Double getBid() {
        return bid;
    }

    public void setBid(Double bid) {
        this.bid = bid;
        this.s_Bid.setValue(bid);
    }

    public Double getAsk() {
        return ask;
    }

    public void setAsk(Double ask) {
        this.ask = ask;
        this.s_Ask.setValue(ask);
    }

    public Double getStrikePrice() {
        return strikePrice;
    }

    public void setStrikePrice(Double strikePrice) {
        this.strikePrice = strikePrice;
        this.s_StrikePrice.setValue(strikePrice);
    }

    public Double getPercentPrem() {
        return percentPrem;
    }

    public void setPercentPrem(Double percentPrem) {
        this.percentPrem = percentPrem;
        this.s_PercentPrem.setValue(percentPrem);
    }

    public Double getIV() {
        return IV;
    }

    public void setIV(Double iv) {
        IV = iv;
        this.s_IV.setValue(iv);
    }

    public Double getEGratio() {
        return EGratio;
    }

    /**
     * @param gratio
     *            the eGratio to set
     */
    public void setEGratio(Double gratio) {
        EGratio = gratio;
        this.s_EGratio.setValue(EGratio);
    }

    /**
     * @return the perMoneyness
     */
    public Double getPerMoneyness() {
        return perMoneyness;
    }

    /**
     * @param perMoneyness
     *            the moneyness to set
     */
    public void setPerMoneyness(Double perMoneyness) {
        this.perMoneyness = perMoneyness;
        this.s_PerMoneyness.setValue(perMoneyness);
    }

    /**
     * @return the availableTrDay
     */
    public Long getAvailableTrDay() {
        return availableTrDay;
    }

    /**
     * @param availableTrDay
     *            the availableTrDay to set
     */
    public void setAvailableTrDay(Long availableTrDay) {
        this.availableTrDay = availableTrDay;
        this.s_AvailableTrDay.setValue(availableTrDay);
    }

    public Double getCallPrice() {
        return callPrice;
    }

    public void setCallPrice(Double callPrice) {
        this.callPrice = callPrice;
        this.s_CallPrice.setValue(callPrice);
    }

    public Double getPerChgToCallPrice() {
        return perChgToCallPrice;
    }

    public void setPerChgToCallPrice(Double perChgToCallPrice) {
        this.perChgToCallPrice = perChgToCallPrice;
        this.s_PerChgToCallPrice.setValue(perChgToCallPrice);
    }

    public Double getMoneyness() {
        return moneyness;
    }

    public void setMoneyness(Double moneyness) {
        this.moneyness = moneyness;
        this.s_Moneyness.setValue(moneyness);
    }

    public Double getGRatio() {
        return GRatio;
    }

    public void setGRatio(Double ratio) {
        GRatio = ratio;
        this.s_GRatio.setValue(GRatio);
    }

    public Double getPerOutQty() {
        return perOutQty;
    }

    public void setPerOutQty(Double perOutQty) {
        this.perOutQty = perOutQty;
        this.s_perOutQty.setValue(perOutQty);
    }

    public Long getOutQty() {
        return outQty;
    }

    public void setOutQty(Long outQty) {
        this.outQty = outQty;
        this.s_outQty.setValue(outQty);
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
        this.s_expiryDate.setValue(expiryDate);
    }

    public Double getEntitlementRatio() {
        return entitlementRatio;
    }

    public void setEntitlementRatio(Double entitlementRatio) {
        this.entitlementRatio = entitlementRatio;
        this.s_entitmentRatio.setValue(entitlementRatio);
    }

    public Double getDelta() {
        return delta;
    }

    public void setDelta(Double delta) {
        this.delta = delta;
        this.s_delta.setValue(delta);
    }

    public String getName() {
        switch (ResManager.getLanguage()) {
        case ResManager.TC:
            return this.getTcName();
        case ResManager.SC:
            return this.getScName();
        case ResManager.ENG:
            return this.getEnName();
        default:
            return "";
        }
    }

    public String getIssuerName() {
        switch (ResManager.getLanguage()) {
        case ResManager.TC:
            return this.getTcIssuerName();
        case ResManager.SC:
            return this.getScIssuerName();
        case ResManager.ENG:
            return this.getEnIssuerName();
        default:
            return "";
        }
    }

    public MyComparable getData(String fieldID) {
        return fieldMap.get(fieldID);
    }

    public boolean isNull(String fieldID) {
        Object boj = fieldMap.get(fieldID);
        return boj == null;
    }
}
