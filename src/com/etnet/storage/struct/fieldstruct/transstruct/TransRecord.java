package com.etnet.storage.struct.fieldstruct.transstruct;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * It's a record in the TransQueue, not be formatted
 * 
 * @classname : TransRecord.java
 * @author : Chris
 * @version :
 * @date : 2009-12-11
 */

public class TransRecord implements Comparable {

    private String code = "";
    private String bidAskFlg = "";
    private String transType = "";
    private Integer price = 0;
    private String time = "";
    private Long volume = 0L;
    private Long turnover = 0L;
    private Integer transNo = -1;

    public String getBidAskFlg() {
        return bidAskFlg;
    }

    public String getCode() {
        return code;
    }

    public Integer getPrice() {
        return price;
    }

    public String getTime() {
        return time;
    }

    public Integer getTransNo() {
        return transNo;
    }

    public String getTransType() {
        return transType;
    }

    public Long getTurnover() {
        return turnover;
    }

    public Long getVolume() {
        return volume;
    }

    public void setBidAskFlg(String bidAskFlg) {
        this.bidAskFlg = bidAskFlg;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setTransNo(Integer transNo) {
        this.transNo = transNo;
    }

    public void setTransType(String transType) {
        this.transType = transType;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
    }

    public int compareTo(Object obj) {
        return this.getTransNo().compareTo(((TransRecord) obj).getTransNo());
    }

    public static void main(String[] args) {
        long time1 = System.currentTimeMillis();
        List<TransRecord> records = new ArrayList<TransRecord>();
        for (int i = 0; i < 10000; i++) {
            TransRecord record = new TransRecord();
            record.setTransNo((int) (Math.random() * 20000));
            if (record.getTransNo() < 200 || record.getTransNo() > 1000) {
                records.add(record);
            }
            System.err.println(record.getTransNo());
        }
        Collections.sort(records);
        long time2 = System.currentTimeMillis();
        System.out.println(time2 - time1);
    }

}
