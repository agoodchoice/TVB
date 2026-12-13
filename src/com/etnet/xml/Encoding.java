package com.etnet.xml;

/**
 * Title: Internet Quotation (IQ) Description: IQ is an applet that run on IE browser.<BR>
 * The applet show data of stock quote and other finanical information.<BR>
 * This file is only source files for the client.<BR>
 * Copyright: Copyright (c) 2002 Company: ETNet Network Limited
 * 
 * @author System Team
 * @since Nov 2002
 */

public final class Encoding {
    public static final Encoding TRADITIONAL_CHINESE = new Encoding(1);
    public static final Encoding SIMPLIFIED_CHINESE = new Encoding(2);
    public static final Encoding ENGLISH = new Encoding(3);
    public static final Encoding NONE = new Encoding(4);

    private int enc;

    private Encoding(int enc) {
        this.enc = enc;
    }

    public int getSequence() {
        return enc - 1;
    }

    public boolean equals(Object parm1) {
        if (parm1 == null || !(parm1 instanceof Encoding)) {
            return false;
        } else {
            return ((Encoding) parm1).enc == enc;
        }
    }

    public String toString() {
        if (enc == 1)
            return "TRADITIONAL_CHINESE";
        else if (enc == 2)
            return "SIMPLIFIEDL_CHINESE";
        else
            return "ENGLISH";
    }

    public static Encoding getInstance(int nEnc) {
        if (nEnc == 0)
            return TRADITIONAL_CHINESE;// new Encoding(1);

        if (nEnc == 1)
            return SIMPLIFIED_CHINESE;// new Encoding(2);

        if (nEnc == 2)
            return ENGLISH;// new Encoding(3);

        return ENGLISH;
    }
};