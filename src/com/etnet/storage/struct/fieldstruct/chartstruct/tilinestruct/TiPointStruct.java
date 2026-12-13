package com.etnet.storage.struct.fieldstruct.chartstruct.tilinestruct;

/**
 * @classname : TiPointStruct.java
 * @author : chris
 * @version :
 * @data : 2010-5-13
 */
public class TiPointStruct {

    Double value;

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public TiPointStruct copy() {
        TiPointStruct newTiPointStruct = new TiPointStruct();
        if (this.value != null) {
            newTiPointStruct.setValue(new Double(this.value));
        } else {
            newTiPointStruct.setValue(null);
        }

        return newTiPointStruct;
    }
}
