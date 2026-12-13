package com.etnet.storage.struct.fieldstruct;

public class VcmTriggePeriodStruct implements Comparable<VcmTriggePeriodStruct> {

    Long seqNo = 0L;
    String startTime = "";
    String endTime = "";
    String refPrice = "";
    String lowPrice = "";
    String upperPrice = "";
    boolean indicator = false; //false means INDICATOR_OFF; default is false;
    boolean isValid = false;
    boolean isMoringRecordIndicator = true;
    
    public boolean isMoringRecordIndicator() {
		return isMoringRecordIndicator;
	}

	public void setMoringRecordIndicator(boolean isMoringRecord) {
		this.isMoringRecordIndicator = isMoringRecord;
	}

	public boolean isValid() {
        return isValid;
    }

    public void setValid(boolean isValid) {
        this.isValid = isValid;
    }

    public Long getSeqNo() {
        return seqNo;
    }

    public void setSeqNo(Long seqNo) {
        this.seqNo = seqNo;
    }

    public String getStartTime() {
    	return this.startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
        if(this.startTime == null){
        	this.startTime = "";
        }
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getRefPrice() {
        return refPrice;
    }

    public void setRefPrice(String refPrice) {
        this.refPrice = refPrice;
    }

    public String getLowPrice() {
        return lowPrice;
    }

    public void setLowPrice(String lowPrice) {
        this.lowPrice = lowPrice;
    }

    public String getUpperPrice() {
        return upperPrice;
    }

    public void setUpperPrice(String upperPrice) {
        this.upperPrice = upperPrice;
    }

    public boolean isIndicator() {
        return indicator;
    }
    
    public void setIndicator(boolean indicator) {
        this.indicator = indicator;
    }

    public String toString() {
        return "seqNo=" + seqNo + "\t startTime=" + startTime + "\t endTime=" + endTime + "\t refPrice=" + refPrice
                + "\t lowPrice=" + lowPrice + "\t upperPrice=" + upperPrice + "\t indicator=" + indicator;
    }

	public int compareTo(VcmTriggePeriodStruct o) {
		// TODO Auto-generated method stub
		
		return this.getStartTime().compareTo(o.getStartTime());
	}

}
