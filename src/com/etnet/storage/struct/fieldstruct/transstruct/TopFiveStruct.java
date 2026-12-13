package com.etnet.storage.struct.fieldstruct.transstruct;

/**
 * It's a struct for counting the top five turnovers Used in TopFiveQueue.
 * 
 * @classname : TopfiveStruct.java
 * @author : Chris
 * @version :
 * @date : 2009-12-16
 */

public class TopFiveStruct implements Comparable<Object> {

    private Integer price;
    private Long volume;

    public TopFiveStruct(Integer price, Long volume) {
        this.price = price;
        this.volume = volume;
    }

    public int compareTo(Object o) {
        TopFiveStruct object = (TopFiveStruct) o;
        if (this.volume == null)
            return 1;
        if (object.getVolume() == null)
            return -1;

        if (volume < object.getVolume()) {
            return 1;
        } else if (volume > object.getVolume()) {
            return -1;
        } else {
            return 0;
        }

    }

    public Integer getPrice() {
        return price;
    }

    public Long getVolume() {
        return volume;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
    }

}
