package com.etnet.newsscreen;

import java.util.ArrayList;
import java.util.List;

/**
 * @classname : AlertStruct.java
 * @author : chris
 * @version :
 * @data : 2010-7-9
 */
public class AlertStruct {

    public final static String TARGET_CODE = "\u500b\u80a1\u63d0\u793a";
    public final static String TARGET_COMM = "\u8a55\u8ad6\u63d0\u793a";
    private int orderNum;
    private String code;
    // private String name;
    private String target;
    private List<String> criterias = new ArrayList<String>();

    public int getOrderNum() {
        return orderNum;
    }

    public void setOrderNum(int orderNum) {
        this.orderNum = orderNum;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    // public String getName() {
    // return name;
    // }

    // public void setName(String name) {
    // this.name = name;
    // }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public List<String> getCriterias() {
        return criterias;
    }

    public void setCriterias(List<String> criterias) {
        this.criterias = criterias;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (code != null)
            sb.append(code);
        sb.append(target);
        sb.append(criterias);
        return sb.toString();
    }

}
