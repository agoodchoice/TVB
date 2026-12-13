package com.etnet.processor.newsprocessor;

import java.util.Vector;

import com.etnet.client.Parameters;
import com.etnet.listener.newslistener.NewsListener;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.processor.Processor;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.storage.structformatter.newsformatter.NewsFormatter;

/**
 * @classname : NewsProcessor.java
 * @author : chris
 * @version :
 * @data : 2010-5-25
 */
public class NewsProcessor extends Processor {

    IQStorageController iqStorageController;
    TCPConnectController tcpConnectController;
    boolean needPrint = true;
    static boolean firstLogin = true;

    public void process(Vector<String> struct) {

        if (struct.size() < 2)
            return;
        String data = struct.get(1);
        // data =
        // "TIP58461:{\"IsContentReady\":\"\",\"NewsType\":\"TIP\",\"NewsHeadline\":\"22792證非職業炒家部署對象，只宜即市\",\"NewsDatetime\":\"201005281044\",\"NewsLang\":\"T\"}";
        NewsFormatter newsFormatter = NewsFormatter.getInstance();
        newsFormatter.setIQStorageController(iqStorageController);
        // if (data.length() > 900)
        // System.out.println("data : " + data.substring(0, 5000));
        // else {
        // System.out.println("data : " + data);
        // }
        // LogWriter.writeInfo(data);
        
        NewsInfoList list = (NewsInfoList) newsFormatter.formatData(null, null, data);
        NewsListener newsListener = NewsListener.getInstance();
        newsListener.informNews(list);
        
        if (firstLogin) {
            synchronized (tcpConnectController) {
                tcpConnectController.notifyAll();
                firstLogin = false;
            }
        }
        if (Parameters.loadingTest && needPrint) {
            needPrint = false;
            // System.err.println("processing news : "
            // + (System.currentTimeMillis() - DataLoadScreen.LOADING_TIME_START_LIST.get(0)));
        }
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public void setTcpConnectController(TCPConnectController tcpConnectController) {
        this.tcpConnectController = tcpConnectController;
    }

}
