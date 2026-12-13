package com.etnet.newsscreen;

import java.awt.Font;

/**
 * @classname : ContentInfo.java
 * @author : chris
 * @version :
 * @data : 2010-6-9
 */
public class ContentInfo {

    public final static int LINELENGTH = 42;
    private String headLine;
    private String content;
    private String time;
    private int row;
    private Font font;

    public String getHeadLine() {
        return headLine;
    }

    public void setHeadLine(String headLine) {
        this.headLine = headLine;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public Font getFont() {
        return font;
    }

    public void setFont(Font font) {
        this.font = font;
    }

}
