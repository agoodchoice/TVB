package com.etnet.storage.struct.fieldstruct;

/**
 * @classname : MemoStruct.java
 * @author : chris
 * @version :
 * @data : 2010-3-29
 */
public class MemoStruct implements FieldStruct {
    private String[] memo;

    public String[] getMemo() {
        return memo;
    }

    public void setMemo(String[] memo) {
        this.memo = memo;
    }

}
