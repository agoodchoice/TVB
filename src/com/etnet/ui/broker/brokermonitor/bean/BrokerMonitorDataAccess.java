package com.etnet.ui.broker.brokermonitor.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import com.etnet.storage.struct.brokermonitorstruct.BrokerMonitorQueue;
import com.etnet.storage.struct.brokermonitorstruct.BrokerMonitorStruct;
import com.etnet.storage.struct.brokermonitorstruct.CodeInfo;

public class BrokerMonitorDataAccess {

    private Map<Integer, SortedSet<DetailInfo>> dataMap = Collections
            .synchronizedMap(new HashMap<Integer, SortedSet<DetailInfo>>());
    // Map<String, DetailInfo> dataStoreMap = new HashMap<String, DetailInfo>();
    Map<String, DetailInfo> dataStoreMap = new TreeMap<String, DetailInfo>();

    public void clearData() {
        dataMap.clear();
        dataStoreMap.clear();
        seqNo = -1;
        maxSpread = 0;
        minSpread = 0;
    }

    public synchronized SortedSet<DetailInfo> getData(Integer spreadNo) {
        return dataMap.get(spreadNo);
    }

    private int maxSpread = 0;
    private int minSpread = 0;

    public static final Integer totalNum = 141;

    int seqNo = -1;

    public int getSeqNo() {
        return seqNo;
    }

    public void setSeqNo(int seqNo) {
        this.seqNo = seqNo;
    }

    public static final String BIDCHAR = "B";
    public static final String ASKCHAR = "A";

    public synchronized void updateData(BrokerMonitorQueue queue) {
        if (queue != null) {
            Comparator<DetailInfo> comparator = new DetailInfoComparator();
            int seqNoTemp = Integer.parseInt(queue.getSeqNo());
            if (this.seqNo == seqNoTemp) {
                Map<String, BrokerMonitorStruct> map = queue.getMonitorMap();

                for (Iterator<Map.Entry<String, BrokerMonitorStruct>> it = map.entrySet().iterator(); it.hasNext();) {
                    Map.Entry<String, BrokerMonitorStruct> entry = it.next();
                    BrokerMonitorStruct struct = entry.getValue();
                    // String bidaskTarget = struct.getBidaskTarget();
                    Map<Integer, CodeInfo> askMap = struct.getAskCodeInfo();
                    Map<Integer, CodeInfo> bidMap = struct.getBidCodeInfo();

                    String spreadStr = struct.getSpreadNo();
                    int spreadNo = 1 + Integer.parseInt(spreadStr);

                    SortedSet<DetailInfo> askDetailList;
                    if (!dataMap.containsKey(spreadNo))
                        askDetailList = Collections.synchronizedSortedSet(new TreeSet<DetailInfo>(comparator));
                    else {
                        askDetailList = dataMap.get(spreadNo);
                    }
                    boolean changeFlag = false;
                    for (Iterator<Map.Entry<Integer, CodeInfo>> askIt = askMap.entrySet().iterator(); askIt.hasNext();) {
                        Map.Entry<Integer, CodeInfo> codeEntry = (Map.Entry<Integer, CodeInfo>) askIt.next();
                        CodeInfo codeInfo = codeEntry.getValue();
                        String storeCode = spreadNo + "**" + codeInfo.getCode();
                        DetailInfo detailInfo = null;
                        if (!dataStoreMap.containsKey(storeCode)) {
                            detailInfo = new DetailInfo();
                            dataStoreMap.put(storeCode, detailInfo);
                        } else {
                            detailInfo = dataStoreMap.get(storeCode);
                        }
                        detailInfo.setSpread(spreadNo);
                        // System.out.println("spreadNo:" + spreadNo);
                        // System.out.println("monitor data --- code:" + codeInfo.getCode() + " count:"
                        // + codeInfo.getCount());
                        detailInfo.update(codeInfo);
                        changeFlag = true;
                        if (detailInfo.getCount() != 0) {
                            if (!askDetailList.contains(detailInfo))
                                askDetailList.add(detailInfo);
                        } else {
                            askDetailList.remove(detailInfo);
                            dataStoreMap.remove(storeCode);
                        }
                        if (maxSpread < spreadNo) {
                            maxSpread = spreadNo;
                        }
                    }
                    // System.out.println("spreadNo:" + spreadNo + "  detailList:" + askDetailList);
                    dataMap.put(spreadNo, askDetailList);
                    if (changeFlag) {
                        ;
                    }

                    spreadNo = -spreadNo;
                    // List<DetailInfo> bidDetailList;
                    SortedSet<DetailInfo> bidDetailList;
                    if (!dataMap.containsKey(spreadNo))
                        bidDetailList = Collections.synchronizedSortedSet(new TreeSet<DetailInfo>(comparator));
                    else {
                        bidDetailList = dataMap.get(spreadNo);
                    }
                    for (Iterator<Map.Entry<Integer, CodeInfo>> bidIt = bidMap.entrySet().iterator(); bidIt.hasNext();) {
                        Map.Entry<Integer, CodeInfo> codeEntry = (Map.Entry<Integer, CodeInfo>) bidIt.next();
                        CodeInfo codeInfo = codeEntry.getValue();
                        String storeCode = spreadNo + "**" + codeInfo.getCode();
                        DetailInfo detailInfo = null;
                        if (!dataStoreMap.containsKey(storeCode)) {
                            detailInfo = new DetailInfo();
                            dataStoreMap.put(storeCode, detailInfo);
                        } else {
                            detailInfo = dataStoreMap.get(storeCode);
                        }
                        detailInfo.setSpread(spreadNo);
                        // System.out.println("spreadNo:" + spreadNo);
                        // System.out.println("monitor data --- code:" + codeInfo.getCode() + " count:"
                        // + codeInfo.getCount());
                        detailInfo.update(codeInfo);
                        if (detailInfo.getCount() != 0) {
                            if (!bidDetailList.contains(detailInfo))
                                bidDetailList.add(detailInfo);
                        } else {
                            bidDetailList.remove(detailInfo);
                            dataStoreMap.remove(storeCode);
                        }
                        if (minSpread > spreadNo) {
                            minSpread = spreadNo;
                        }
                    }
                    // System.out.println("spreadNo:" + spreadNo + "  detailList:" + bidDetailList);
                    dataMap.put(spreadNo, bidDetailList);
                }

                int count = 0;
                int tempSpread = 0;
                // String tempCode = null;
                ArrayList<DetailInfo> removeList = new ArrayList<DetailInfo>();
                for (int i = 1; i < 21; i++) {
                    SortedSet<DetailInfo> set = dataMap.get(i);
                    if (tempSpread != 0) {
                        dataMap.remove(set);
                    }
                    if (set != null) {
                        for (Iterator<DetailInfo> it = set.iterator(); it.hasNext();) {
                            DetailInfo info = it.next();
                            count++;
                            if (count > totalNum) {
                                tempSpread = i;
                                removeList.add(info);
                            }
                        }

                        if (removeList.size() != 0) {
                            for (DetailInfo info : removeList) {
                                set.remove(info);
                                dataStoreMap.remove(info.getSpread() + "**" + info.getCode());
                                // System.out.println("remove spread=" + info.getSpread() + "  code=" + info.getCode());
                            }
                            removeList.clear();
                        }
                    }
                }

                tempSpread = 0;
                count = 0;
                for (int i = -1; i > -21; i--) {
                    SortedSet<DetailInfo> set = dataMap.get(i);
                    if (tempSpread != 0) {
                        dataMap.remove(set);
                    }
                    if (set != null) {
                        for (Iterator<DetailInfo> it = set.iterator(); it.hasNext();) {
                            DetailInfo info = it.next();
                            count++;
                            if (count > totalNum) {
                                tempSpread = i;
                                removeList.add(info);
                            }
                        }

                        if (removeList.size() != 0) {
                            for (DetailInfo info : removeList) {
                                set.remove(info);
                                dataStoreMap.remove(info.getSpread() + "**" + info.getCode());
                                // System.out.println("remove spread=" + info.getSpread() + "  code=" + info.getCode());
                            }
                            removeList.clear();
                        }
                    }
                }
            }
        }
    }

    /*
     * private boolean compareDetail(TreeSet<DetailInfo> bdl, DetailInfo di) { for (Iterator<DetailInfo> bdlIterator =
     * bdl.iterator(); bdlIterator.hasNext();) { DetailInfo info = bdlIterator.next(); if((info.code).equals(di.code) &&
     * info.spread == di.spread) { return true; } } return false; }
     */

    public int getMaxSpread() {
        return maxSpread;
    }

    public void setMaxSpread(int maxSpread) {
        this.maxSpread = maxSpread;
    }

    public int getMinSpread() {
        return minSpread;
    }

    public void setMinSpread(int minSpread) {
        this.minSpread = minSpread;
    }
}
