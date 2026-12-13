package com.etnet.storage.struct.fieldstruct;

public class FluctuationStruct {
    private Double dayHigh;
    private Double dayLow;
    private Double prevousClose;
    private Double fluctuation;

    public void calculateFluctuation() {
        // double result = Double.NaN;
        // float dayHigh = cm.getHigh();
        // float dayLow = cm.getLow();
        //
        // if (!Float.isNaN(dayHigh) && !Float.isNaN(dayLow))
        // {
        // if (!Float.isNaN(cm.getPreviousClose()))
        // {
        // if (dayHigh > cm.getPreviousClose() && dayLow > cm.getPreviousClose())
        // dayLow = cm.getPreviousClose();
        // else if (dayHigh < cm.getPreviousClose() && dayLow < cm.getPreviousClose())
        // dayHigh = cm.getPreviousClose();
        // }
        // if ( (dayHigh + dayLow)/2 != 0)
        // result = ((dayHigh - dayLow) / ((dayHigh + dayLow)/2))*100;
        // }

        Double result = null;
        if ((dayHigh != null) && (dayLow != null)) {
            if (prevousClose != null) {
                if (dayHigh > prevousClose && dayLow > prevousClose)
                    dayLow = prevousClose;
                else if (dayHigh < prevousClose && dayLow < prevousClose)
                    dayHigh = prevousClose;
            }
            if ((dayHigh + dayLow) / 2 != 0)
                result = ((dayHigh - dayLow) / ((dayHigh + dayLow) / 2)) * 100;
        }
        this.setFluctuation(result);
    }

    public Double getDayHigh() {
        return dayHigh;
    }

    public void setDayHigh(Double dayHigh) {
        this.dayHigh = dayHigh;
    }

    public Double getDayLow() {
        return dayLow;
    }

    public void setDayLow(Double dayLow) {
        this.dayLow = dayLow;
    }

    public Double getPrevousClose() {
        return prevousClose;
    }

    public void setPrevousClose(Double prevousClose) {
        this.prevousClose = prevousClose;
    }

    public Double getFluctuation() {
        return fluctuation;
    }

    public void setFluctuation(Double fluctuation) {
        this.fluctuation = fluctuation;
    }
}
