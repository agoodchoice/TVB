/**
 * 2010-May-19 Created by Rocky
 * 
 **/

package com.etnet.ti;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TiParameter {
    int sma[] = null; // such as 5,10,20
    String smaName[] = null; // such as SMA-5,SMA-10,SMA-20

    String TiNmae = null; // such as "RSI", "Will","BB"
    String subTiName[] = null;
    Map<String, List<String>> mapToPara = new HashMap<String, List<String>>();
    Map<String, String> mapToLine = new HashMap<String, String>();

    public void RemovePara(String tiname) {
        List<String> list = mapToPara.get(tiname);
        if (list == null) {
            mapToPara.remove(tiname);
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            mapToLine.remove(list.get(i));
        }
        mapToPara.remove(tiname);
    }

    public void setPara(String tiname, String para, String linename) {
        List<String> list = mapToPara.get(tiname);
        if (list == null) {
            list = new ArrayList<String>();
            mapToPara.put(tiname, list);
        }
        boolean bFind = false;
        for (int i = 0; i < list.size(); i++) {
            if (para.equalsIgnoreCase(list.get(i))) {
                bFind = true;
                break;
            }
        }
        if (!bFind)
            list.add(para);
        mapToLine.put(para, linename);
    }

    public List<String> getTitle(String tiname) {
        if (tiname == null)
            return null;
        return mapToPara.get(tiname);
    }

    public String getLineName(String title) {
        if (title == null)
            return null;
        return mapToLine.get(title);
    }

    public int[] getSma() {
        return sma;
    }

    public void setSma(int[] sma) {
        this.sma = sma;
    }

    public String[] getSmaName() {
        return smaName;
    }

    public void setSmaName(String[] smaName) {
        this.smaName = smaName;
    }

    public String getTiNmae() {
        return TiNmae;
    }

    public void setTiNmae(String tiNmae) {
        TiNmae = tiNmae;
    }

    public String[] getSubTiName() {
        return subTiName;
    }

    public void setSubTiName(String[] subTiName) {
        this.subTiName = subTiName;
    }

}
