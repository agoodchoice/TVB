package com.etnet.storage.struct.fieldstruct;

import java.util.ArrayList;
import java.util.List;

/**
 * @classname : FieldInfoList.java
 * @author : chris
 * @version :
 * @data : 2010-5-17
 */
public class FieldInfoList {

    List<FieldInfoStruct> list = new ArrayList<FieldInfoStruct>();

    public List<FieldInfoStruct> getList() {
        return this.list;
    }

    public void setList(List<FieldInfoStruct> list) {
        this.list = list;
    }

    public void add(FieldInfoStruct struct) {
        this.list.add(struct);
    }

    public FieldInfoStruct getStruct(int i) {
        return this.list.get(i);
    }

    public int size() {
        return list.size();
    }
    public String toString() {
        return list.toString();
         
     }
}
