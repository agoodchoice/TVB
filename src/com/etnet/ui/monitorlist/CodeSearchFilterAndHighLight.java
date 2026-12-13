package com.etnet.ui.monitorlist;

import com.etnet.storage.staticdata.StockInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.futures.futuresquotation.bean.SingleFutureListInfo;
import com.etnet.ui.futures.options.bean.SingleOptionListInfo;
import com.etnet.ui.monitorlist.bean.WarrantListInfo;
import com.etnet.ui.translog.Util;

public class CodeSearchFilterAndHighLight {

    private String filterSymbolString;
    private String notInputSynbolString;
    private String allSymbolString;

    public CodeSearchFilterAndHighLight() {
        filterSymbolString = getFilterSymbolString();
        notInputSynbolString = getNotInputSynbolString();
        allSymbolString = getAllSymbolString();
    }

    private String getAllSymbolString() {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1012));
        String str = "";
        for (int i = 0; i < symbol.length; i++) {
            str = str + symbol[i];
        }
        return str;
    }

    public static boolean isStockNamewithSymbol(String filterStr) {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1012));
        boolean inputSymbolFlag = false;
        for (int i = 0; i < symbol.length; i++) {
            if (filterStr.contains(symbol[i])) {
                inputSymbolFlag = true;
                break;
            }
        }
        return inputSymbolFlag;
    }

    public boolean stockFitFilterStr(String code, StockInfo stockInfo, String filterStr) {
        if (filterStr == null || filterStr.equals("")) {
            return true;
        }

        char[] stringArray = filterStr.toCharArray();
        String engSubStr = "";
        String tcSubStr = "";
        String scSubStr = "";

        boolean[] isFilter = new boolean[stringArray.length];
        boolean advMatch = false;
        for (int i = 0; i < stringArray.length; i++) {
            if (i == 0) {
                if ((stockInfo.getScName() == null ? false : (stockInfo.getScName().indexOf(stringArray[i]) != -1))
                        || (stockInfo.getTcName() == null ? false
                                : (stockInfo.getTcName().indexOf(stringArray[i]) != -1))) {
                    isFilter[i] = true;
                } else {
                    isFilter[i] = false;
                }
                if (stockInfo.getTcName() != null && stockInfo.getTcName().indexOf(stringArray[i]) != -1)
                    tcSubStr = stockInfo.getTcName() == null ? "" : stockInfo.getTcName()
                            .substring(stockInfo.getTcName().indexOf(stringArray[i]) + 1);
                if (stockInfo.getScName() != null && stockInfo.getScName().indexOf(stringArray[i]) != -1)
                    scSubStr = stockInfo.getScName() == null ? "" : stockInfo.getScName()
                            .substring(stockInfo.getScName().indexOf(stringArray[i]) + 1);
            } else {
                if (engSubStr.indexOf(stringArray[i]) != -1 || tcSubStr.indexOf(stringArray[i]) != -1
                        || scSubStr.indexOf(stringArray[i]) != -1) {
                    isFilter[i] = true;
                } else
                    isFilter[i] = false;
                if (tcSubStr.indexOf(stringArray[i]) != -1)
                    tcSubStr = tcSubStr.substring(tcSubStr.indexOf(stringArray[i]) + 1);
                if (scSubStr.indexOf(stringArray[i]) != -1)
                    scSubStr = scSubStr.substring(scSubStr.indexOf(stringArray[i]) + 1);
            }
        }
        for (int y = 0; y < isFilter.length; y++) {
            advMatch = isFilter[y];
            if (!advMatch)
                break;
        }

        boolean isFilterMatched = false;
        if (isStockNamewithSymbol(filterStr)) { // if (filterAndHighLight.isStockNamewithSymbol(filterStr)) {
            isFilterMatched = (Util.formatCode(code).contains(filterStr)
                    || (stockInfo.getEnName() == null ? false : stockInfo.getNoSpecialSymbolEnName()
                            .contains(filterStr))
                    || (stockInfo.getScName() == null ? false : stockInfo.getNoSpecialSymbolScName()
                            .contains(filterStr))
                    || (stockInfo.getTcName() == null ? false : stockInfo.getNoSpecialSymbolTcName()
                            .contains(filterStr))
                    || (stockInfo.getPyName() == null ? false : stockInfo.getPyName().contains(filterStr)) || advMatch);
        } else {

            isFilterMatched = (Util.formatCode(Util.getDisCode(code)).contains(filterStr)
                    || (stockInfo.getEnName() == null ? false : stockInfo.getNoSymbolEnName().contains(filterStr))
                    || (stockInfo.getScName() == null ? false : stockInfo.getNoSymbolScName().contains(filterStr))
                    || (stockInfo.getTcName() == null ? false : stockInfo.getNoSymbolTcName().contains(filterStr))
                    || (stockInfo.getPyName() == null ? false : stockInfo.getPyName().contains(filterStr)) || advMatch);
        }

        return isFilterMatched;
    }

    public void setStockInfoHighLightPostion(StockInfo info, String highlightString, boolean isStockNamewithSymbol) {
        int startPos = 0;
        int endPos = 0;
        String text = "";
        String textWithoutSpace = "";
        String symbolString = "";
        if (isStockNamewithSymbol) {
            text = info.getEnName();
            textWithoutSpace = info.getNoSpecialSymbolEnName();
            symbolString = notInputSynbolString;
        } else {
            text = info.getEnName();
            textWithoutSpace = info.getNoSymbolEnName();
            symbolString = allSymbolString;
        }

        if (textWithoutSpace.indexOf(highlightString) != -1) {
            char[] textArray = text.toCharArray();
            char[] filterStringArray = highlightString.toCharArray();
            int i = 0;

            for (startPos = 0; startPos < text.length(); startPos++) {
                if (textArray[startPos] == filterStringArray[i]) {
                    endPos = startPos;
                    endPos++;
                    i++;
                    while ((i < filterStringArray.length)
                            && endPos < textArray.length
                            && ((textArray[endPos] == filterStringArray[i]) || (symbolString.contains(String
                                    .valueOf(textArray[endPos]))))) {
                        if (symbolString.contains(String.valueOf(textArray[endPos]))) {
                            endPos++;
                        } else if (textArray[endPos] == filterStringArray[i]) {
                            endPos++;
                            i++;
                        }
                        if (i >= filterStringArray.length) {
                            break;
                        }
                    }
                    if (i >= filterStringArray.length) {
                        break;
                    } else {
                        i = 0;
                    }
                } else {
                    i = 0;
                }

            }
            if (info.getTcName() == null || info.getTcName().equals("")) {
                info.setChHighLightBeginPostion(startPos);
                info.setChHighLightEndPostion(endPos);
            }
            info.setEnHighLightBeginPostion(startPos);
            info.setEnHighLightEndPostion(endPos);
        }
        if (info.getPyName() != null) {
            String name = (String) info.getPyName();
            String tcName = (String) info.getTcName();
            if (tcName == null || tcName.equals("")) {
                tcName = (String) info.getEnName();
            }
            int pyidx = name.indexOf(highlightString);
            if (pyidx != -1) {
                char[] firstNameChar = tcName.substring(0, pyidx).toCharArray();
                int index = 0;
                for (int i = 0; i < firstNameChar.length; i++) {
                    if (filterSymbolString.contains(String.valueOf(firstNameChar[i]))) {
                        if (String.valueOf(firstNameChar[i]).equals(".")
                                && name.substring(i - index, i - index + 1).equalsIgnoreCase("D")) {

                        } else {
                            index++;
                            firstNameChar = tcName.substring(0, pyidx + index).toCharArray();
                        }

                    }
                }
                char[] laterNameChar = tcName.substring(pyidx + index).toCharArray();
                int end = 0;
                int lenght = 0;
                int pos = pyidx;
                boolean isFlag = true;
                for (int i = 0; i < laterNameChar.length; i++) {
                    if (filterSymbolString.contains(String.valueOf(laterNameChar[i])) && isFlag) {
                        pyidx++;
                    } else {
                        isFlag = false;
                        end++;
                        if (!filterSymbolString.contains(String.valueOf(laterNameChar[i]))) {
                            lenght++;
                            if (lenght == highlightString.length()) {
                                break;
                            }
                        } else {
                            int indexD = pos + lenght;
                            if (String.valueOf(laterNameChar[i]).equals(".")
                                    && name.substring(indexD, indexD + 1).equalsIgnoreCase("D")) {
                                lenght++;
                            }
                            if (lenght == highlightString.length()) {
                                break;
                            }
                        }
                    }
                }
                info.setChHighLightBeginPostion(index + pyidx);
                info.setChHighLightEndPostion(index + pyidx + end);
            }
        }
        if (info.getTcName() != null) {
            String name = (String) info.getTcName();
            int pyidx = name.indexOf(highlightString);
            if (pyidx != -1) {
                info.setChHighLightBeginPostion(pyidx);
                info.setChHighLightEndPostion(pyidx + highlightString.length());
                return;
            }
        }
        if (info.getScName() != null) {
            String name = (String) info.getScName();
            int pyidx = name.indexOf(highlightString);
            if (pyidx != -1) {
                info.setChHighLightBeginPostion(pyidx);
                info.setChHighLightEndPostion(pyidx + highlightString.length());
                return;
            }
        }

    }

    public void advStockHighlight(StockInfo info, String highlightString) {
        char[] stringArray = highlightString.toCharArray();
        int idxTC[] = new int[stringArray.length];
        int idxSC[] = new int[stringArray.length];
        boolean[] isFilterTC = new boolean[stringArray.length];
        boolean[] isFilterSC = new boolean[stringArray.length];
        boolean advMatchTC = false;
        boolean advMatchSC = false;
        String textTC = null;
        String textSC = null;
        String subStrTC = null;
        String subStrSC = null;

        textTC = (String) info.getTcName();
        textSC = (String) info.getScName();

        for (int i = 0; i < stringArray.length; i++) {
            if (i == 0) {
                if (textTC != null && textTC.indexOf(stringArray[i]) != -1) {
                    isFilterTC[i] = true;
                    idxTC[i] = textTC.indexOf(stringArray[i]);
                } else {
                    isFilterTC[i] = false;
                    idxTC[i] = -1;
                }
                if (textSC != null && textSC.indexOf(stringArray[i]) != -1) {
                    isFilterSC[i] = true;
                    idxSC[i] = textSC.indexOf(stringArray[i]);
                } else {
                    isFilterSC[i] = false;
                    idxSC[i] = -1;
                }
                if (textTC != null)
                    subStrTC = textTC.substring(textTC.indexOf(stringArray[i]) + 1);
                if (textSC != null)
                    subStrSC = textSC.substring(textSC.indexOf(stringArray[i]) + 1);
            } else {
                if (subStrTC != null && subStrTC.indexOf(stringArray[i]) != -1) {
                    isFilterTC[i] = true;
                    idxTC[i] = subStrTC.indexOf(stringArray[i]) + 1 + idxTC[i - 1];
                } else {
                    isFilterTC[i] = false;
                    idxTC[i] = -1;
                }
                if (subStrSC != null && subStrSC.indexOf(stringArray[i]) != -1) {
                    isFilterSC[i] = true;
                    idxSC[i] = subStrSC.indexOf(stringArray[i]) + 1 + idxSC[i - 1];
                } else {
                    isFilterSC[i] = false;
                    idxSC[i] = -1;
                }
                if (subStrTC != null)
                    subStrTC = subStrTC.substring(subStrTC.indexOf(stringArray[i]) + 1);
                if (subStrSC != null)
                    subStrSC = subStrSC.substring(subStrSC.indexOf(stringArray[i]) + 1);
            }
        }
        for (int y = 0; y < isFilterTC.length; y++) {
            advMatchTC = isFilterTC[y];
            if (!advMatchTC)
                break;
        }
        for (int y = 0; y < isFilterSC.length; y++) {
            advMatchSC = isFilterSC[y];
            if (!advMatchSC)
                break;
        }

        if (advMatchTC) {
            info.setChSigleHighLightPostion(idxTC);
        }
        if (advMatchSC) {
            info.setChSigleHighLightPostion(idxSC);
        }
    }

    public String getFilterSymbolString() {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1008));
        String str = "";
        for (int i = 0; i < symbol.length; i++) {
            str = str + symbol[i];
        }
        return str;
    }

    public String getNotInputSynbolString() {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1010));
        String str = "";
        for (int i = 0; i < symbol.length; i++) {
            str = str + symbol[i];
        }
        return str;
    }

    public boolean fitFilterStr(Object info, String filterStr) {
        if (filterStr == null || filterStr.equals("")) {
            return true;
        }

        if (info instanceof SingleFutureListInfo) {
            // adv search criteria for seperate string example:?��? can have result ?��?黃�?
            char[] stringArray = filterStr.toCharArray();
            String engSubStr = "";
            String tcSubStr = "";
            String scSubStr = "";

            boolean[] isFilter = new boolean[stringArray.length];
            boolean advMatch = false;
            // add check for duplicate input like "tt"
            for (int i = 0; i < stringArray.length; i++) {
                if (i == 0) {
                    if ((((SingleFutureListInfo) info).getSecChiSCName() == null ? false
                            : (((SingleFutureListInfo) info).getSecChiSCName().indexOf(stringArray[i]) != -1))
                            || (((SingleFutureListInfo) info).getSecChiName() == null ? false
                                    : (((SingleFutureListInfo) info).getSecChiName().indexOf(stringArray[i]) != -1))) {
                        isFilter[i] = true;
                    } else
                        isFilter[i] = false;
                    if (((SingleFutureListInfo) info).getSecChiName() != null
                            && ((SingleFutureListInfo) info).getSecChiName().indexOf(stringArray[i]) != -1)
                        tcSubStr = ((SingleFutureListInfo) info).getSecChiName() == null ? ""
                                : ((SingleFutureListInfo) info).getSecChiName()
                                        .substring(
                                                   ((SingleFutureListInfo) info).getSecChiName()
                                                           .indexOf(stringArray[i]) + 1);
                    if (((SingleFutureListInfo) info).getSecChiSCName() != null
                            && ((SingleFutureListInfo) info).getSecChiSCName().indexOf(stringArray[i]) != -1)
                        scSubStr = ((SingleFutureListInfo) info).getSecChiSCName() == null ? ""
                                : ((SingleFutureListInfo) info).getSecChiSCName()
                                        .substring(
                                                   ((SingleFutureListInfo) info).getSecChiSCName()
                                                           .indexOf(stringArray[i]) + 1);
                } else {

                    if (engSubStr.indexOf(stringArray[i]) != -1 || tcSubStr.indexOf(stringArray[i]) != -1
                            || scSubStr.indexOf(stringArray[i]) != -1) {
                        isFilter[i] = true;
                    } else
                        isFilter[i] = false;
                    if (tcSubStr.indexOf(stringArray[i]) != -1)
                        tcSubStr = tcSubStr.substring(tcSubStr.indexOf(stringArray[i]) + 1);
                    if (scSubStr.indexOf(stringArray[i]) != -1)
                        scSubStr = scSubStr.substring(scSubStr.indexOf(stringArray[i]) + 1);
                }
            }
            for (int y = 0; y < isFilter.length; y++) {
                advMatch = isFilter[y];
                if (!advMatch)
                    break;
            }
            boolean isFilterMatched = false;
            if (isStockNamewithSymbol(filterStr)) { // if (filterAndHighLight.isStockNamewithSymbol(filterStr)) {
                isFilterMatched = (((SingleFutureListInfo) info).getDispCode().contains(filterStr)
                        || (((SingleFutureListInfo) info).getSecEngName() == null ? false
                                : ((SingleFutureListInfo) info).getNoSpecialSymbolEngName().toUpperCase()
                                        .contains(filterStr))
                        || (((SingleFutureListInfo) info).getSecChiName() == null ? false
                                : ((SingleFutureListInfo) info).getNoSpecialSymbolChiName().contains(filterStr))
                        || (((SingleFutureListInfo) info).getNoSepecialSymbolChiScName() == null ? false
                                : ((SingleFutureListInfo) info).getSecChiSCName().contains(filterStr)) || advMatch);
            } else {
                isFilterMatched = (((SingleFutureListInfo) info).getDispCode().contains(filterStr)
                        || (((SingleFutureListInfo) info).getSecEngName() == null ? false
                                : ((SingleFutureListInfo) info).getNoAllSymbolEngName().toUpperCase()
                                        .contains(filterStr))
                        || (((SingleFutureListInfo) info).getSecChiName() == null ? false
                                : ((SingleFutureListInfo) info).getNoAllSymbolChiName().contains(filterStr))
                        || (((SingleFutureListInfo) info).getNoSepecialSymbolChiScName() == null ? false
                                : ((SingleFutureListInfo) info).getNoAllSymbolChiScName().contains(filterStr)) || advMatch);
            }

            return isFilterMatched;
        } else if (info instanceof WarrantListInfo) {
            // adv search criteria for seperate string example:?��? can have result ?��?黃�?
            char[] stringArray = filterStr.toCharArray();
            String engSubStr = "";
            String tcSubStr = "";
            String scSubStr = "";

            boolean[] isFilter = new boolean[stringArray.length];
            boolean advMatch = false;
            // add check for duplicate input like "tt"
            for (int i = 0; i < stringArray.length; i++) {
                if (i == 0) {
                    if ((((WarrantListInfo) info).getSecChiSCName() == null ? false : (((WarrantListInfo) info)
                            .getSecChiSCName().indexOf(stringArray[i]) != -1))
                            || (((WarrantListInfo) info).getSecChiName() == null ? false : (((WarrantListInfo) info)
                                    .getSecChiName().indexOf(stringArray[i]) != -1))) {
                        isFilter[i] = true;
                    } else
                        isFilter[i] = false;
                    if (((WarrantListInfo) info).getSecChiName() != null
                            && ((WarrantListInfo) info).getSecChiName().indexOf(stringArray[i]) != -1)
                        tcSubStr = ((WarrantListInfo) info).getSecChiName() == null ? "" : ((WarrantListInfo) info)
                                .getSecChiName().substring(
                                                           ((WarrantListInfo) info).getSecChiName()
                                                                   .indexOf(stringArray[i]) + 1);
                    if (((WarrantListInfo) info).getSecChiSCName() != null
                            && ((WarrantListInfo) info).getSecChiSCName().indexOf(stringArray[i]) != -1)
                        scSubStr = ((WarrantListInfo) info).getSecChiSCName() == null ? "" : ((WarrantListInfo) info)
                                .getSecChiSCName().substring(
                                                             ((WarrantListInfo) info).getSecChiSCName()
                                                                     .indexOf(stringArray[i]) + 1);
                } else {

                    if (engSubStr.indexOf(stringArray[i]) != -1 || tcSubStr.indexOf(stringArray[i]) != -1
                            || scSubStr.indexOf(stringArray[i]) != -1) {
                        isFilter[i] = true;
                    } else
                        isFilter[i] = false;
                    if (tcSubStr.indexOf(stringArray[i]) != -1)
                        tcSubStr = tcSubStr.substring(tcSubStr.indexOf(stringArray[i]) + 1);
                    if (scSubStr.indexOf(stringArray[i]) != -1)
                        scSubStr = scSubStr.substring(scSubStr.indexOf(stringArray[i]) + 1);
                }
            }
            for (int y = 0; y < isFilter.length; y++) {
                advMatch = isFilter[y];
                if (!advMatch)
                    break;
            }
            boolean isFilterMatched = false;
            if (isStockNamewithSymbol(filterStr)) { // if (filterAndHighLight.isStockNamewithSymbol(filterStr)) {
                isFilterMatched = (((WarrantListInfo) info).getCode().contains(filterStr)
                        || (((WarrantListInfo) info).getSecEngName() == null ? false : ((WarrantListInfo) info)
                                .getNoSpecialSymbolEngName().toUpperCase().contains(filterStr))
                        || (((WarrantListInfo) info).getNoSpecialSymbolChiName() == null ? false
                                : ((WarrantListInfo) info).getNoSpecialSymbolChiName().contains(filterStr))
                        || (((WarrantListInfo) info).getNoSepecialSymbolChiScName() == null ? false
                                : ((WarrantListInfo) info).getNoSepecialSymbolChiScName().contains(filterStr)) || advMatch);
            } else {
                isFilterMatched = (((WarrantListInfo) info).getCode().contains(filterStr)
                        || (((WarrantListInfo) info).getSecEngName() == null ? false : ((WarrantListInfo) info)
                                .getNoSpecialSymbolEngName().toUpperCase().contains(filterStr))
                        || (((WarrantListInfo) info).getNoSpecialSymbolChiName() == null ? false
                                : ((WarrantListInfo) info).getNoAllSymbolChiName().contains(filterStr))
                        || (((WarrantListInfo) info).getNoSepecialSymbolChiScName() == null ? false
                                : ((WarrantListInfo) info).getNoAllSymbolChiSCName().contains(filterStr)) || advMatch);
            }

            return isFilterMatched;

        } else if (info instanceof SingleOptionListInfo) {
            // adv search criteria for seperate string example:?��? can have result ?��?黃�?
            char[] stringArray = filterStr.toCharArray();
            String engSubStr = "";
            String tcSubStr = "";
            String scSubStr = "";

            boolean[] isFilter = new boolean[stringArray.length];
            boolean advMatch = false;
            // add check for duplicate input like "tt"
            for (int i = 0; i < stringArray.length; i++) {
                if (i == 0) {
                    if ((((SingleOptionListInfo) info).getSecChiSCName() == null ? false
                            : (((SingleOptionListInfo) info).getSecChiSCName().indexOf(stringArray[i]) != -1))
                            || (((SingleOptionListInfo) info).getSecChiName() == null ? false
                                    : (((SingleOptionListInfo) info).getSecChiName().indexOf(stringArray[i]) != -1))) {
                        isFilter[i] = true;
                    } else
                        isFilter[i] = false;
                    if (((SingleOptionListInfo) info).getSecChiName() != null
                            && ((SingleOptionListInfo) info).getSecChiName().indexOf(stringArray[i]) != -1)
                        tcSubStr = ((SingleOptionListInfo) info).getSecChiName() == null ? ""
                                : ((SingleOptionListInfo) info).getSecChiName()
                                        .substring(
                                                   ((SingleOptionListInfo) info).getSecChiName()
                                                           .indexOf(stringArray[i]) + 1);
                    if (((SingleOptionListInfo) info).getSecChiSCName() != null
                            && ((SingleOptionListInfo) info).getSecChiSCName().indexOf(stringArray[i]) != -1)
                        scSubStr = ((SingleOptionListInfo) info).getSecChiSCName() == null ? ""
                                : ((SingleOptionListInfo) info).getSecChiSCName()
                                        .substring(
                                                   ((SingleOptionListInfo) info).getSecChiSCName()
                                                           .indexOf(stringArray[i]) + 1);
                } else {

                    if (engSubStr.indexOf(stringArray[i]) != -1 || tcSubStr.indexOf(stringArray[i]) != -1
                            || scSubStr.indexOf(stringArray[i]) != -1) {
                        isFilter[i] = true;
                    } else
                        isFilter[i] = false;
                    if (tcSubStr.indexOf(stringArray[i]) != -1)
                        tcSubStr = tcSubStr.substring(tcSubStr.indexOf(stringArray[i]) + 1);
                    if (scSubStr.indexOf(stringArray[i]) != -1)
                        scSubStr = scSubStr.substring(scSubStr.indexOf(stringArray[i]) + 1);
                }
            }
            for (int y = 0; y < isFilter.length; y++) {
                advMatch = isFilter[y];
                if (!advMatch)
                    break;
            }
            boolean isFilterMatched = false;
            if (isStockNamewithSymbol(filterStr)) { // if (filterAndHighLight.isStockNamewithSymbol(filterStr)) {
                isFilterMatched = (((SingleOptionListInfo) info).getCode().contains(filterStr)
                        || (((SingleOptionListInfo) info).getSecEngName() == null ? false
                                : ((SingleOptionListInfo) info).getNoSpecialSymbolEngName().toUpperCase()
                                        .contains(filterStr))
                        || (((SingleOptionListInfo) info).getSecChiName() == null ? false
                                : ((SingleOptionListInfo) info).getNoSpecialSymbolChiName().contains(filterStr))
                        || (((SingleOptionListInfo) info).getSecChiSCName() == null ? false
                                : ((SingleOptionListInfo) info).getNoSepecialSymbolChiScName().contains(filterStr)) || advMatch);
            } else {
                isFilterMatched = (((SingleOptionListInfo) info).getCode().contains(filterStr)
                        || (((SingleOptionListInfo) info).getSecEngName() == null ? false
                                : ((SingleOptionListInfo) info).getNoAllSymbolEngName().toUpperCase()
                                        .contains(filterStr))
                        || (((SingleOptionListInfo) info).getSecChiName() == null ? false
                                : ((SingleOptionListInfo) info).getNoAllSymbolChiName().contains(filterStr))
                        || (((SingleOptionListInfo) info).getSecChiSCName() == null ? false
                                : ((SingleOptionListInfo) info).getNoAllSymbolChiScName().contains(filterStr)) || advMatch);
            }

            return isFilterMatched;
        } else if (info instanceof IndexFutStruct) {
            // adv search criteria for seperate string example:?��? can have result ?��?黃�?
            char[] stringArray = filterStr.toCharArray();
            String tcSubStr = "";
            boolean[] isFilter = new boolean[stringArray.length];
            boolean advMatch = false;
            // add check for duplicate input like "tt"
            for (int i = 0; i < stringArray.length; i++) {
                if (i == 0) {
                    if (((IndexFutStruct) info).getchiName() == null ? false : (((IndexFutStruct) info).getchiName()
                            .indexOf(stringArray[i]) != -1)) {
                        isFilter[i] = true;
                    } else
                        isFilter[i] = false;
                    if (((IndexFutStruct) info).getchiName() != null
                            && ((IndexFutStruct) info).getchiName().indexOf(stringArray[i]) != -1)
                        tcSubStr = ((IndexFutStruct) info).getchiName() == null ? "" : ((IndexFutStruct) info)
                                .getchiName()
                                .substring(((IndexFutStruct) info).getchiName().indexOf(stringArray[i]) + 1);
                } else {

                    if (tcSubStr.indexOf(stringArray[i]) != -1) {
                        isFilter[i] = true;
                    } else
                        isFilter[i] = false;
                    if (tcSubStr.indexOf(stringArray[i]) != -1)
                        tcSubStr = tcSubStr.substring(tcSubStr.indexOf(stringArray[i]) + 1);
                }
            }
            for (int y = 0; y < isFilter.length; y++) {
                advMatch = isFilter[y];
                if (!advMatch)
                    break;
            }

            boolean isFilterMatched = false;
            if (isStockNamewithSymbol(filterStr)) { // if (filterAndHighLight.isStockNamewithSymbol(filterStr)) {
                isFilterMatched = (((IndexFutStruct) info).getHSCode().contains(filterStr)
                        || (((IndexFutStruct) info).getengName() == null ? false : ((IndexFutStruct) info)
                                .getNoSpecialSymbolEngName().toUpperCase().contains(filterStr))
                        || (((IndexFutStruct) info).getchiName() == null ? false : ((IndexFutStruct) info)
                                .getNoSpecialSymbolChiName().contains(filterStr))
                        || ((IndexFutStruct) info).getNoSepecialSymbolTcName().contains(filterStr) || advMatch);
            } else {
                isFilterMatched = (((IndexFutStruct) info).getHSCode().contains(filterStr)
                        || (((IndexFutStruct) info).getengName() == null ? false : ((IndexFutStruct) info)
                                .getNoAllSymbolEngName().toUpperCase().contains(filterStr))
                        || (((IndexFutStruct) info).getchiName() == null ? false : ((IndexFutStruct) info)
                                .getNoAllChiSymbolName().contains(filterStr))
                        || ((IndexFutStruct) info).getNoAllTcSymbolName().contains(filterStr) || advMatch);
            }

            return isFilterMatched;
        }

        return true;
    }
}
