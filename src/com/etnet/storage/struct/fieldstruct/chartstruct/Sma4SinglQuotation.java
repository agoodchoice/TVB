package com.etnet.storage.struct.fieldstruct.chartstruct;

/**
 * @classname : Sma4SinglQuotation.java
 * @author : Rocky
 * @version :
 * @data : 2010-6-24
 */

public class Sma4SinglQuotation extends ChartData {

    Double sma5Forpreminum;
    Double sma5ForAstock;
    Double sma10ForAstock;
    Double sma20ForAstock;

    public Double getSma5Forpreminum() {
        return sma5Forpreminum;
    }

    public void setSma5Forpreminum(Double sma5Forpreminum) {
        this.sma5Forpreminum = sma5Forpreminum;
    }

    public Double getSma5ForAstock() {
        return sma5ForAstock;
    }

    public void setSma5ForAstock(Double sma5ForAstock) {
        this.sma5ForAstock = sma5ForAstock;
    }

    public Double getSma10ForAstock() {
        return sma10ForAstock;
    }

    public void setSma10ForAstock(Double sma10ForAstock) {
        this.sma10ForAstock = sma10ForAstock;
    }

    public Double getSma20ForAstock() {
        return sma20ForAstock;
    }

    public void setSma20ForAstock(Double sma20ForAstock) {
        this.sma20ForAstock = sma20ForAstock;
    }

}
