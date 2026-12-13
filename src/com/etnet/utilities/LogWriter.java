package com.etnet.utilities;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import javax.swing.JFileChooser;

import com.etnet.client.IQClient;
import com.etnet.ui.ResManager;

/**
 * @classname : LogWriter.java
 * @author : chris
 * @version :
 * @data : 2010-1-22
 */
public class LogWriter {
    static Logger log = Logger.getAnonymousLogger();
    final static String LOGFILE = "logfile";
    final static String LEVEL = "loglevel";
    final static String FILESIZE = "filesize";

    public static void initLogger() {
        Level level = LogLevel.values()[Integer.parseInt(ResManager.getInstance().getSystemCfg(LEVEL))]
                .getDescription();
        log.setLevel(level);
        Handler fh = null;
        // ConsoleHandler ch = null;
        File file = null;
        try {
            // file = new File(IQClient.logMap.get(LOGFILE));
            JFileChooser chooser = new JFileChooser();
            String fileName = chooser.getFileSystemView().getDefaultDirectory().toString()
                    + ResManager.getInstance().getSystemCfg(LOGFILE);
            // System.out.println(fileName);
            file = new File(fileName);
            if (file.length() >= Long.parseLong(ResManager.getInstance().getSystemCfg(FILESIZE))) {
                fh = new FileHandler(ResManager.getInstance().getSystemCfg(LOGFILE), false);
            } else {
                fh = new FileHandler(ResManager.getInstance().getSystemCfg(LOGFILE), true);
            }

            fh.setFormatter(new LogFormatter());
            // ch = new ConsoleHandler();
            // ch.setFormatter(new LogFormatter());

        } catch (SecurityException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        log.addHandler(fh);
        // log.addHandler(ch);
        log.setUseParentHandlers(false);
    }

    //
    // public static void main(String[] args){
    // log.setLevel(Level.INFO);
    // Handler fh = null;
    // ConsoleHandler ch = null;
    // try {
    // File file = new File("D:/my.log");
    // System.out.println(file.length());
    // if(file.length() > 100000 ){
    // fh = new FileHandler("D:/my.log", false);
    // }else{
    // fh = new FileHandler("D:/my.log", true);
    // }
    //
    // fh.setFormatter(new LogFormatter());
    // } catch (SecurityException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // } catch (IOException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // }
    // ch = new ConsoleHandler();
    // ch.setFormatter(new LogFormatter());
    // log.addHandler(ch);
    // log.addHandler(fh);
    // // log.setUseParentHandlers(false);
    // // Level level = LogLevel.values()[Integer.parseInt(IQClient.logMap.get(LOGFILE))].getDescription();
    // // log.setLevel(Level.WARNING);
    // // Handler fh = null;
    // // ConsoleHandler ch = null;
    // // try {
    // // fh = new FileHandler(IQClient.logMap.get(LOGFILE));
    // // fh.setFormatter(new LogFormatter());
    // // } catch (SecurityException e) {
    // // // TODO Auto-generated catch block
    // // e.printStackTrace();
    // // } catch (IOException e) {
    // // // TODO Auto-generated catch block
    // // e.printStackTrace();
    // // }
    // // ch = new ConsoleHandler();
    // // ch.setFormatter(new LogFormatter());
    // // log.addHandler(ch);
    // // log.addHandler(fh);
    // writeInfo("asdf");
    // writeWarning("asee");
    // }

    public static void writeInfo(String info) {
        if (IQClient.NEEDLOG.equals("true"))
            log.info(info);
    }

    public static void writeWarning(String warning) {
        if (IQClient.NEEDLOG.equals("true"))
            log.warning(warning);
    }

    enum LogLevel {

        INFO, WARNING, OFF;
        Level getDescription() {
            switch (this.ordinal()) {
            case 0:
                return Level.INFO;
            case 1:
                return Level.WARNING;
            case 2:
                return Level.OFF;
            default:
                return null;
            }
        }
    }

}

/** Use to format the output for the log */
class LogFormatter extends Formatter {
    private String lineSeparator = (String) java.security.AccessController
            .doPrivileged(new sun.security.action.GetPropertyAction("line.separator"));

    public String format(LogRecord record) {
        StringBuffer buf = new StringBuffer(1000);
        buf.append(new Date().toLocaleString());
        buf.append(' ');
        buf.append(record.getLevel());
        buf.append(' ');
        buf.append(formatMessage(record));
        buf.append(lineSeparator);
        return buf.toString();
    }

}