package com.etnet.storage.struct.sortedstruct;

import java.util.Arrays;

import com.etnet.ui.comm.Screen;

/**
 * @classname : SortCommandInfo.java
 * @author : chris
 * @version :
 * @data : 2010-1-27
 */
public class SortCommandInfo {

    private String reqID;
    private int seqNo;
    private String code;
    private String sortFieldID;
    private String order;
    private int start;
    private int recordNum;
    private String sortOrder;
    private String filters;
    private Screen screen;
    private String commandType;

    public SortCommandInfo(String reqID, int seqNo, String commandType, String code, String sortFieldID, String order,
            int start, int recordNum, String sortOrder, String filters, Screen screen) {
        this.reqID = reqID;
        this.seqNo = seqNo;
        this.commandType = commandType;
        this.code = code;
        this.sortFieldID = sortFieldID;
        this.order = order;
        this.start = start;
        this.recordNum = recordNum;
        this.sortOrder = sortOrder;
        this.filters = filters;
        this.screen = screen;
    }

    public String getCommandType() {
        return commandType;
    }

    public void setCommandType(String commandType) {
        this.commandType = commandType;
    }

    public String getReqID() {
        return reqID;
    }

    public void setReqID(String reqID) {
        this.reqID = reqID;
    }

    public int getSeqNo() {
        return seqNo;
    }

    public void setSeqNo(int seqNo) {
        this.seqNo = seqNo;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getSortFieldID() {
        return sortFieldID;
    }

    public void setSortFieldID(String sortFieldID) {
        this.sortFieldID = sortFieldID;
    }

    public String getOrder() {
        return order;
    }

    public void setOrder(String order) {
        this.order = order;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getRecordNum() {
        return recordNum;
    }

    public void setRecordNum(int recordNum) {
        this.recordNum = recordNum;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getFilters() {
        return filters;
    }

    public void setFilters(String filters) {
        this.filters = filters;
    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    public String toString() {
        return "reqID=" + reqID + "\t seqNo= " + seqNo + "\t commandType=" + commandType + "\t code=" + code
                + "\t sortFieldID=" + sortFieldID + "\t order=" + order + "\t recordNum=" + recordNum + "\t filters="
                + Arrays.asList(filters) + "\t screen=" + screen.getClass().getSimpleName() + "\n";
    }
}
