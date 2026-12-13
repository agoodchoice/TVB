package com.etnet.storage.struct.fieldstruct;

/**
 * @classname : PriceUDStruct.java
 * @author : chris
 * @version :
 * @data : 2010-2-8
 */
public class PriceUDStruct {

    private Long up;
    private Long no;
    private Long down;

    public Long getUp() {
        return up;
    }

    public void setUp(Long up) {
        this.up = up;
    }

    public Long getNo() {
        return no;
    }

    public void setNo(Long no) {
        this.no = no;
    }

    public Long getDown() {
        return down;
    }

    public void setDown(Long down) {
        this.down = down;
    }

}
