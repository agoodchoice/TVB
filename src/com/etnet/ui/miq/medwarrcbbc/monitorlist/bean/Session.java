package com.etnet.ui.miq.medwarrcbbc.monitorlist.bean;

import java.util.HashSet;
import java.util.Set;

import com.etnet.storage.staticdata.DataLoadScreen;

public class Session {
    final static Set<String> FOCUS_WARRANT_SET = new HashSet<String>();
    final static Set<String> FOCUS_CBBC_SET = new HashSet<String>();

    public static void addFocusSecCode(Set<String> set, int secType) {
        switch (secType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            FOCUS_WARRANT_SET.addAll(set);
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            FOCUS_CBBC_SET.addAll(set);
            break;
        }
        }
    }

    public static void addFocusSecCode(String secCode, int secType) {
        switch (secType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            FOCUS_WARRANT_SET.add(secCode);
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            FOCUS_CBBC_SET.add(secCode);
            break;
        }
        }
    }

    public static void removeFocusSecCode(Set<String> set, int secType) {
        switch (secType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            FOCUS_WARRANT_SET.removeAll(set);
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            FOCUS_CBBC_SET.removeAll(set);
            break;
        }
        }
    }

    public static void removeFocusSecCode(String secCode, int secType) {
        switch (secType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            FOCUS_WARRANT_SET.remove(secCode);
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            FOCUS_CBBC_SET.remove(secCode);
            break;
        }
        }
    }

    public static Set<String> getFocusSecCode(int secType) {
        Set<String> set = null;
        switch (secType) {
        case DataLoadScreen.SEC_TYPE_WARR: {
            set = FOCUS_WARRANT_SET;
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            set = FOCUS_CBBC_SET;
            break;
        }
        }
        return set;
    }
}
