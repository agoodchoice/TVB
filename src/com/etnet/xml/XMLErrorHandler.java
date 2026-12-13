package com.etnet.xml;

import org.xml.sax.HandlerBase;
import org.xml.sax.SAXParseException;

/**
 * Title: WebContent Project Description: This class is the error handler of XMLDecoder. Copyright: Copyright (c) 2001
 * Company: ET Net Ltd.
 * 
 * @author Winnie
 * @version 1.0
 */

public class XMLErrorHandler extends HandlerBase {
    // treat validation errors as fatal
    public void error(SAXParseException e) throws SAXParseException {
        throw e;
    }
}
