package com.etnet.storage.struct.sortedstruct;

/**
 * @classname : S_Integer.java
 * @author : chris
 * @version :
 * @data : 2010-1-19
 */
public class S_Integer implements MyComparable<Object> {

    private Integer value;

    public String toString() {
    	String returnVal = null;
    	if(value!= null) {
    		returnVal = value.toString();
    	}
    	
    	return returnVal;
    }

    public S_Integer(String value) {
        this.value = Integer.valueOf(value);
    }

    public S_Integer() {
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    // this method added by Luther, on 2010-9-16
    public void setValue(String value) {
        this.value = null;
        if (value != null) {
            try {
                this.value = Integer.valueOf(value);
            } catch (NumberFormatException e) {
                this.value = null;
            }
        }
    }

    public int compareTo(Object o) {
        int compare = 0;
        S_Integer target = (S_Integer) o;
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
        S_Integer target = (S_Integer) o;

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
