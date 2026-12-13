package com.etnet.commandcontroller;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.etnet.network.Sender;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.storage.struct.sortedstruct.SortCommandInfo;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.storage.struct.sortedstruct.SortOrder;
import com.etnet.ui.comm.Screen;

/**
 * It's for sending sort command
 * 
 * @classname : SortCommand.java
 * @author : Chris
 * @version :
 * @date : 2009-12-25 1 (2010-01-27)Add a map to control reconnecting for sort command.
 */

public class SortCommand {

    TCPConnectController tcpConnectController;
    Map<Integer, SortCommandInfo> sortCommandInfoMap;

    public void reSubscribeCode() {
        Iterator iterator = sortCommandInfoMap.entrySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            Entry<Integer, SortCommandInfo> entry = (Entry) iterator.next();
            int seq = entry.getKey();
            SortCommandInfo info = entry.getValue();
            String reqID = info.getReqID();
            String code = info.getCode();
            String sortFieldID = info.getSortFieldID();
            String order = info.getOrder();
            int start = info.getStart();
            int recordNum = info.getRecordNum();
            String sortOrderString = info.getSortOrder();
            String filtersString = info.getFilters();
            Screen screen = info.getScreen();
            String commandType = info.getCommandType();

            tcpConnectController.getTCPSender().sendAddSortRecCommand(reqID, seq, commandType, code, sortFieldID,
                                                                      order, start, recordNum, sortOrderString,
                                                                      filtersString, screen);
        }
    }

    /** For normal sorting */
    public int subscribeCodeSorting(String reqID, int seqNo, String code, String sortFieldID, String order, int start,
            int recordNum, Screen screen) {
        int seq = tcpConnectController.getTCPSender().sendAddSortCommand(reqID, seqNo, Sender.COMMAND_ADD_BOTH, code,
                                                                         sortFieldID, order, start, recordNum, null,
                                                                         null, screen);

        SortCommandInfo sortCommandInfo = new SortCommandInfo(reqID, seqNo, Sender.COMMAND_ADD_BOTH, code, sortFieldID,
                order, start, recordNum, null, null, screen);
        sortCommandInfoMap.put(Integer.valueOf(seq), sortCommandInfo);
        return seq;
    }

    /**
     * For sorting with sortOrders and filters
     * 
     * @return
     */
    public int subscribeCodeSorting(String reqID, int seqNo, String code, SortOrder sortOrder, List<String> filters,
            int start, int recordNum, Screen screen) {
        String sortFieldID = null;
        String order = null;
        String sortOrderString = null;
        String filtersString = null;

        if (sortOrder == null || sortOrder.size() == 0) {
            sortFieldID = "";
            order = "";
        } else {
            SortFieldInfo info = sortOrder.get(0);
            sortFieldID = info.getFieldID();
            order = info.getOrder();

        }
        sortOrderString = constructSortOrder(sortOrder);
        filtersString = constructFilter(filters);
        int seq = tcpConnectController.getTCPSender().sendAddSortCommand(reqID, seqNo, Sender.COMMAND_ADD_BOTH, code,
                                                                         sortFieldID, order, start, recordNum,
                                                                         sortOrderString, filtersString, screen);
        SortCommandInfo sortCommandInfo = new SortCommandInfo(reqID, seqNo, Sender.COMMAND_ADD_BOTH, code, sortFieldID,
                order, start, recordNum, sortOrderString, filtersString, screen);
        sortCommandInfoMap.put(Integer.valueOf(seq), sortCommandInfo);
        return seq;
    }

    /** For Warrant which just need snapshot */
    /** For normal sorting */
    public int subscribeCodeSorting(String reqID, int seqNo, String commandType, String code, String sortFieldID,
            String order, int start, int recordNum, Screen screen) {
        int seq = tcpConnectController.getTCPSender().sendAddSortCommand(reqID, seqNo, commandType, code, sortFieldID,
                                                                         order, start, recordNum, null, null, screen);
        SortCommandInfo sortCommandInfo = new SortCommandInfo(reqID, seqNo, commandType, code, sortFieldID, order,
                start, recordNum, null, null, screen);
        sortCommandInfoMap.put(Integer.valueOf(seq), sortCommandInfo);
        return seq;
    }

    /**
     * For sorting with sortOrders and filters
     * 
     * @return
     */
    public int subscribeCodeSorting(String reqID, int seqNo, String commandType, String code, SortOrder sortOrder,
            List<String> filters, int start, int recordNum, Screen screen) {
        String sortFieldID = null;
        String order = null;
        String sortOrderString = null;
        String filtersString = null;

        if (sortOrder == null || sortOrder.size() == 0) {
            sortFieldID = "";
            order = "";
        } else {
            SortFieldInfo info = sortOrder.get(0);
            sortFieldID = info.getFieldID();
            order = info.getOrder();

        }
        sortOrderString = constructSortOrder(sortOrder);
        filtersString = constructFilter(filters);
        int seq = tcpConnectController.getTCPSender().sendAddSortCommand(reqID, seqNo, commandType, code, sortFieldID,
                                                                         order, start, recordNum, sortOrderString,
                                                                         filtersString, screen);
        SortCommandInfo sortCommandInfo = new SortCommandInfo(reqID, seqNo, commandType, code, sortFieldID, order,
                start, recordNum, sortOrderString, filtersString, screen);
        sortCommandInfoMap.put(Integer.valueOf(seq), sortCommandInfo);

        return seq;
    }

    public void unSubscribeCodeSorting(String reqID, int seqNo, String sortFieldId, Screen screen) {
        tcpConnectController.getTCPSender().sendRemoveSortCommand(reqID, seqNo, sortFieldId, screen);
        sortCommandInfoMap.remove(Integer.valueOf(seqNo));
    }

    public void setTCPConnectController(TCPConnectController tcpConnectController) {
        this.tcpConnectController = tcpConnectController;
    }

    /** Construct the string from sortOrder */
    public String constructSortOrder(SortOrder sortOrder) {
        String sortString = "";
        StringBuilder sb = new StringBuilder();
        if (sortOrder == null || sortOrder.size() <= 1)
            return sortString;
        /** Get sort order from the second order */
        for (int i = 1; i < sortOrder.size(); i++) {
            SortFieldInfo info = sortOrder.get(i);
            String fieldID = info.getFieldID();
            String orderString = null;
            String order = info.getOrder();
            sb.append(fieldID);
            sb.append(order);
            sb.append("|");
        }
        sb.setCharAt(sb.length() - 1, ' ');
        sortString = sb.toString().trim();
        return sortString;
    }

    /***/
    public String constructFilter(List<String> filters) {
        String filterString = "";
        StringBuilder sb = new StringBuilder();
        if (filters == null || filters.size() == 0) {
            return filterString;
        }
        for (int i = 0; i < filters.size(); i++) {
            String filter = filters.get(i);
            if (filter.contains("|")) {
                sb.append("(");
                sb.append(filter);
                sb.append(")&");
            } else {
                sb.append(filter);
                sb.append("&");
            }
        }
        sb.setCharAt(sb.length() - 1, ' ');
        filterString = sb.toString().trim();
        return filterString;
    }

    public void setSortCommandInfoMap(Map sortCommandInfoMap) {
        this.sortCommandInfoMap = sortCommandInfoMap;
    }
}
