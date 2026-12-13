package com.etnet.storage.struct.fieldstruct.chartstruct;

/**
 * @classname : ChartMainStruct.java
 * @author : chris
 * @version :
 * @data : 2010-5-13
 */
public class ChartMainStruct {
    private Double open = 0d;
    private Double high = 0d;
    private Double low = 0d;
    private Double close = 0d;
    private String date;
    private Long date_long = 0l;
    private Long volume = 0l;
    private Long transno = 0l;
    private boolean isNewLine = false;
    private boolean updateFromHS = false;

    private final Double ZERO = 0.001d;

    public long getTransno() {
        return transno;
    }

    public boolean isUpdateFromHS() {
        return updateFromHS;
    }

    public void setUpdateFromHS(boolean updateFromHS) {
        this.updateFromHS = updateFromHS;
    }

    public void setTransno(Long number) {
        this.transno = number;
    }

    public Double getOpen() {
        return open;
    }

    public void setOpen(Double open) {
        this.open = open;
    }

    public Double parseDouble(String price, String code) {
        Double prc = Double.valueOf(price);
        // This is for AOI, GOI index. its price = -0.001 or 0.001
        if (code.indexOf("HSIS") == 0) {
            if (prc <= ZERO && prc >= -ZERO) {
                prc = 0.00d;
            }
        }
        return prc;
    }

    public void setOpen(String open, String code) {
        this.setOpen(parseDouble(open, code));
    }

    public void setHigh(String high, String code) {
        this.setHigh(parseDouble(high, code));
    }

    public void setLow(String low, String code) {
        this.setLow(parseDouble(low, code));
    }

    public void setClose(String close, String code) {
        this.setClose(parseDouble(close, code));
    }

    public void setPrice(String price, String code) {
        Double prc = parseDouble(price, code);
        this.high = prc;
        this.low = prc;
        this.close = prc;
        this.open = prc;
    }

    public Double getHigh() {
        return high;
    }

    public void setHigh(Double high) {
        this.high = high;
    }

    public Double getLow() {
        return low;
    }

    public void setLow(Double low) {
        this.low = low;
    }

    public Double getClose() {
        return close;
    }

    public void setClose(Double close) {
        this.close = close;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Long getDate_long() {
        return date_long;
    }

    public void setDate_long(Long date_long) {
        this.date_long = date_long;
    }
    
    public Long getVolume() {
        return volume;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
    }

    public boolean isNewLine() {
        return isNewLine;
    }

    public void setNewLine(boolean isNewLine) {
        this.isNewLine = isNewLine;
    }

    public ChartMainStruct copy() {

        ChartMainStruct newChartMainStruct = new ChartMainStruct();

        if (this.date_long == null) {
            newChartMainStruct.setDate_long(null);
        } else {
            newChartMainStruct.setDate_long(this.date_long);
        }
        
        if (this.date == null) {
            newChartMainStruct.setDate(null);
        } else {
            newChartMainStruct.setDate(this.date);
        }

        if (this.high == null) {
            newChartMainStruct.setHigh(null);
        } else {
            newChartMainStruct.setHigh(new Double(this.high));
        }

        if (this.low == null) {
            newChartMainStruct.setLow(null);
        } else {
            newChartMainStruct.setLow(new Double(this.low));
        }

        newChartMainStruct.setNewLine(this.isNewLine);

        if (this.open == null) {
            newChartMainStruct.setOpen(null);
        } else {
            newChartMainStruct.setOpen(new Double(this.open));
        }

        if (this.close == null) {
            newChartMainStruct.setClose(null);
        } else {
            newChartMainStruct.setClose(new Double(this.close));
        }

        if (this.volume == null) {
            newChartMainStruct.setVolume(null);
        } else {
            newChartMainStruct.setVolume(new Long(this.volume));
        }
        if (this.transno == null) {
            newChartMainStruct.setTransno(null);
        } else {
            newChartMainStruct.setTransno(new Long(this.transno));
        }

        return newChartMainStruct;
    }

    public String toString() {
        return "date=" + date + "\t open=" + open + "\t high=" + high + "\t low=" + low + "\t close=" + close
                + "\t volume=" + volume +"\n";
    }

}
