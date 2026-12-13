package com.etnet.ui.jsUtil;

import java.applet.Applet;

import netscape.javascript.JSException;
import netscape.javascript.JSObject;

/**
 * <p>
 * Title:
 * </p>
 * <p>
 * Description:
 * </p>
 * <p>
 * Copyright: Copyright (c) 2002
 * </p>
 * <p>
 * Company:
 * </p>
 * 
 * @author Helix
 * @version 1.0
 */

public class JSHandler {

    public JSHandler() {
    }

    /**
     * The caller can call the JavaScript method via this method.<BR>
     * Be remember that the applet should have MAYSCRIPT in its applet<Br>
     * definition.<BR>
     * Assume the following code existed in HTML page.<BR>
     * <i> function windowopener(theURL,winName,features) {<BR>
     * Win=window.open(theURL,winName,features); <BR>
     * }<BR>
     * the programm can call it by<BR>
     * <i> String[] s = {"http://www.etnet.com.hk", "test", "scrollbars=yes,width=640,height=400"};<BR>
     * JSHandler.callJS(applet, "windowopener", s);<BR>
     * 
     * @param applet
     *            the applet reference
     * @param function
     *            name of Javscript method.
     * @param para
     *            parameter array
     * @return true if submit OK
     */
    public static boolean callJS(Applet applet, String function, Object[] param) {
        try {
            return callJSWithThrowException(applet, function, param);
        } catch (java.lang.NullPointerException npe) {
            return false;
        } catch (java.lang.SecurityException se) {
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean callJSWithThrowException(Applet applet, String function, Object[] param) throws JSException {
        JSObject jsroot = getJSObject(applet);
        if (jsroot == null) {
            return false;
        }
        jsroot.call(function, param);
        return true;
    }

    /**
     * Methods used to using Javascript with a return value expected
     * 
     * @param applet
     *            the applet reference.
     * @param function
     *            name of Javscript method.
     * @param para
     *            parameter array.
     * @return Object the expected return value.
     */
    public static Object callJSWithRtnVal(Applet applet, String function, Object[] param) {
        try {
            // JSObject jsroot = JSObject.getWindow(applet);
            JSObject jsroot = getJSObject(applet);
            if (jsroot == null) {
                return null;
            }

            // * to print log for calling javascript function
            StringBuffer strInfo = new StringBuffer();
            strInfo.append("To call a javascript: ?=");
            strInfo.append(function);
            strInfo.append("(");
            if (param.length > 0) {
                strInfo.append("");
                strInfo.append(param[0]);
                for (int i = 1; i < param.length; i++) {
                    strInfo.append(",");
                    strInfo.append(param[i]);
                }
            }
            strInfo.append(")");
            // IQLogWriter.debug(IQLogWriter.LOG_NETWORK, "JS", strInfo.toString());
            // */
            return jsroot.call(function, param);
        } catch (java.lang.NullPointerException npe) {
            // IQLogWriter.error(IQLogWriter.LOG_NETWORK, "JS","Error on calling Javascript: ?=" + function + ", Msg= "
            // + npe.getMessage());
            return null;
        } catch (java.lang.SecurityException se) {
            // IQLogWriter.warn(IQLogWriter.LOG_NETWORK, "JS","Error on calling Javascript: ?=" + function + ", Msg= " +
            // se.getMessage());
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Object eval_call_JS(Applet applet, String code) {
        JSObject jsroot = JSObject.getWindow(applet);
        // IQLogWriter.debug(IQLogWriter.LOG_NETWORK, "JS","To call a javascript: eval("+code+")");
        return jsroot.eval(code);
    }

    private static JSObject getJSObject(Applet applet) {
        JSObject jsroot = null;
        try {
            jsroot = JSObject.getWindow(applet);
        } catch (JSException e) {
            // e.printStackTrace();
            // System.err.println("[" + JSHandler.class.getSimpleName() +
            // "] getJSObject method occur err, maybe by reason of not start IQ in Applet !");
        }
        return jsroot;
    }
}