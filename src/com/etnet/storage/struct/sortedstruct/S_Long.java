package com.etnet.storage.struct.sortedstruct;

/**
 * @classname : S_Long.java
 * @author : chris
 * @version :
 * @data : 2010-1-19
 */
public class S_Long implements MyComparable<Object> {

    private Long value = null;

    public String toString() {
    	String returnVal = null;
    	if(value!= null) {
    		returnVal = value.toString();
    	}
    	
    	return returnVal;
    }

    public S_Long(String value) {
        this.value = Long.valueOf(value);
    }

    public S_Long() {
    }

    public Long getValue() {
        return value;
    }

    public void setValue(Long value) {
        this.value = value;
    }

    public int compareTo(Object o) {
        int compare = 0;
        S_Long target = (S_Long) o;
        if (this.getValue() == null && target.getValue() == null) {
            return 0;
        }
        if (this.getValue() == null) {
            return -1;
        }
        if (target.getValue() == null) {
            return 1;
        }
        if (this.getValue() > target.getValue()) {
            compare = 1;
        } else if (this.getValue() < target.getValue()) {
            compare = -1;
        } else {
            compare = 0;
        }
        return compare;
    }

    public int compareTo(Object o, String CompareType) {
        int compare = 1;

        if ("A".equalsIgnoreCase(CompareType)) {
            compare = -1;
        }
        S_Long target = (S_Long) o;

        if (this.getValue() == null && target.getValue() == null) {
            // System.err.println("o=null" +",this =null" + ", compare=0");
            return 0;
        }

        if (this.getValue() == null) {
            // System.err.println("this = null" + ", compare=1" );
            return 1;
        }

        if (target.getValue() == null) {
            // System.err.println("target = null" + ", compare= -1" );
            return -1;
        }

        if (this.getValue() > target.getValue()) {
            compare *= -1;
        } else if (this.getValue() < target.getValue()) {
            compare *= 1;
        } else {
            compare = 0;
        }

        // System.err.println("o=" + target.getValue() +",this =" +this.getValue() + ", compare=" + compare );

        return compare;
    }

}
