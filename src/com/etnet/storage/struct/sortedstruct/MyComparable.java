package com.etnet.storage.struct.sortedstruct;

public interface MyComparable<T> {
    public int compareTo(T o);

    public int compareTo(T o, String type);
}
