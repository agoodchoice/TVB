package com.etnet.storage.struct.sortedstruct;

/**
 * @classname : S_Double.java
 * @author : chris
 * @version :
 * @data : 2010-1-19
 */
public class S_Double implements MyComparable<Object> {

    private Double value = null;

    public String toString() {
    	String returnVal = null;
    	if(value!= null) {
    		returnVal = value.toString();
    	}
    	
    	return returnVal;
    }
    
    public S_Double(String value) {
        this.value = Double.valueOf(value);
    }

    public S_Double() {
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public int compareTo(Object o) {
        int compare = 0;
        S_Double target = (S_Double) o;
        if (this.getValue() == null && target.getValue() == null) {
            return 0;
        }
        if (this.getValue() == null) {
            return 1;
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

    /*
     * the value 0 if the argument Character is equal to this Character; a value less than 0 if this Character is
     * numerically less than the Character argument; and a value greater than 0 if this Character is numerically greater
     * than the Character argument (unsigned comparison). Note that this is strictly a numerical comparison;
     */
    public int compareTo(Object o, String CompareType) {
        int compare = 1;

        if ("A".equalsIgnoreCase(CompareType)) {
            compare = -1;
        }
        S_Double target = (S_Double) o;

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
