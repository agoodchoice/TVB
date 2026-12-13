package com.etnet.storage.struct.sortedstruct;

/**
 * @classname : S_String.java
 * @author : chris
 * @version :
 * @data : 2010-1-19
 */
public class S_String implements MyComparable<Object> {

    private String value = null;

    public String toString() {
    	String returnVal = null;
    	if(value!= null) {
    		returnVal = value.toString();
    	}
    	
    	return returnVal;
    }

    
    public S_String(String value) {
        this.value = value;
    }

    public S_String() {
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public int compareTo(Object o) {
        int compare = 0;
        S_String target = (S_String) o;
        if (this.getValue() == null && target.getValue() == null) {
            return 0;
        }
        if (this.getValue() == null) {
            return -1;
        }
        if (target.getValue() == null) {
            return 1;
        }
        compare = this.getValue().compareTo(target.getValue());
        return compare;
    }

    public int compareTo(Object o, String CompareType) {
        int compare = 1;

        if ("A".equalsIgnoreCase(CompareType)) {
            compare = -1;
        }
        S_String target = (S_String) o;

        if (this.getValue() == null && target.getValue() == null) {
            // System.err.println("o=null" + ",this =null" + ", compare=0");
            return 0;
        }

        if (this.getValue() == null) {
            // System.err.println("this = null" + ", compare=1");
            return 1;
        }

        if (target.getValue() == null) {
            // System.err.println("target = null" + ", compare= -1");
            return -1;
        }

        // int compareTemp = this.getValue().compareTo(target.getValue());

        int compareTemp = target.getValue().compareTo(this.getValue());

        compare = compareTemp * compare;
        // compare = compareTemp * compare * (-1);

        // if (this.getValue() > target.getValue()) {
        // compare *= -1;
        // } else if (this.getValue() < target.getValue()) {
        // compare *= 1;
        // } else {
        // compare = 0;
        // }

        // System.err.println("o=" + target.getValue() + ",this =" + this.getValue() + ", compare=" + compare);

        return compare;
    }

}
