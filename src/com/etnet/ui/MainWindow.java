package com.etnet.ui;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JPanel;

import com.etnet.commandcontroller.CommandController;
import com.etnet.listener.heartbeatlistener.HeartBeatTimeListener;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.ScalePanel;
import com.etnet.ui.mainwindowbar.indexbar.IndexBarScreen;
import com.etnet.ui.mainwindowbar.newsbar.NewsBarScreen;
import com.etnet.ui.menubar.IQMenuBar;
import com.etnet.ui.portfolio.CurrencyExchange;
import com.etnet.utilities.LogWriter;

public class MainWindow extends ScalePanel {
    private Screen indexBar;
    private IQMenuBar menuBar;
    private Screen newsBar;
    private JPanel contentArea;
    private CardLayout cardLayout = new CardLayout();
    private CommandController commandController;
    private Map<String, Map> codeFieldScreenMap;

    public MainWindow() {
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();

        this.setRequestFocusEnabled(true);
        this.requestFocusInWindow();
        this.requestFocusInWindow();
        /** init the currency data for portfolio */
        CurrencyExchange.getInstance();
    }

    private void createGUI() {
        indexBar = this.createIndexBar();
        menuBar = new IQMenuBar();
        IQComboBox.menuBar = menuBar;
        newsBar = this.createNewsBar();

        contentArea = new JPanel();
        contentArea.setLayout(cardLayout);

        double[][] layoutSize = { { 100D / 990, 1, TableLayoutConstants.FILL },
                { 46D / 690, 1, TableLayoutConstants.FILL, 55D / 690 } };
        this.setLayout(new TableLayout(layoutSize));

        this.add(indexBar, "0, 0, 2, 0");
        this.add(menuBar, "0, 2, 0, 3");
        this.add(contentArea, "2, 2");
        this.add(newsBar, "2, 3");
    }

    private Screen createIndexBar() {
        IndexBarScreen indexBar = new IndexBarScreen();
        return indexBar;
    }

    private void printLog() {
        /** Added by chris for print log */
        JButton jbLog = new JButton("Print log");
        jbLog.addMouseListener(new MouseAdapter() {

            public void mousePressed(MouseEvent e) {
                Screen currScreen = null; // TODO
                currScreen.printLog();
                Map<String, Map<Screen, StringBuilder>> orgMap = new HashMap<String, Map<Screen, StringBuilder>>();
                Iterator<String> iterator1 = codeFieldScreenMap.keySet().iterator();
                for (int i = 0; iterator1.hasNext(); i++) {
                    String code = iterator1.next();
                    // LogWriter.writeWarning("code : " + code);
                    Map mapField = codeFieldScreenMap.get(code);
                    Map<Screen, StringBuilder> printMap = new HashMap<Screen, StringBuilder>();

                    Iterator iterator2 = mapField.keySet().iterator();
                    for (int j = 0; iterator2.hasNext(); j++) {
                        String field = (String) iterator2.next();

                        Vector<Screen> screens = (Vector<Screen>) mapField.get(field);
                        if (screens != null) {
                            for (int m = 0; m < screens.size(); m++) {
                                if (!screens.get(m).getClass().getSimpleName().equals("DataLoadScreen")) {
                                    StringBuilder fields = printMap.get(screens.get(m));
                                    if (fields == null) {
                                        fields = new StringBuilder();
                                        printMap.put(screens.get(m), fields);
                                    }
                                    fields.append(field + " ");
                                    // printMap.put(screens.get(m), fields);
                                }

                            }
                        }
                    }
                    if (printMap.size() != 0) {
                        orgMap.put(code, printMap);
                    }
                }

                Iterator<String> iterator = orgMap.keySet().iterator();
                for (int i = 0; iterator.hasNext(); i++) {
                    String code = iterator.next();
                    LogWriter.writeInfo("code : " + code);
                    Map<Screen, StringBuilder> screenMap = orgMap.get(code);
                    Iterator<Screen> iterator2 = screenMap.keySet().iterator();
                    for (int j = 0; iterator2.hasNext(); j++) {
                        Screen screen = iterator2.next();
                        LogWriter.writeInfo("--Screen : " + screen.getClass().getSimpleName());
                        StringBuilder fields = screenMap.get(screen);
                        LogWriter.writeInfo("--Fields : " + fields.toString());
                    }
                }
            }
        });
    }

    private Screen createNewsBar() {
        NewsBarScreen newsBar = new NewsBarScreen();
        return newsBar;
    }

    public void setCodeFieldScreenMap(Map map) {
        codeFieldScreenMap = map;
    }

    public CommandController getCommandController() {
        return commandController;
    }

    public void setCommandController(CommandController commandController) {
        this.commandController = commandController;
        newsBar.setCommandController(commandController);
        newsBar.active("");
        indexBar.setCommandController(commandController);
        indexBar.active("");
    }

    public HeartBeatTimeListener getTimeListener() {
        return ((NewsBarScreen) newsBar).getTimeListener();
    }

    public Screen getNewsBar() {
        return newsBar;
    }

    public void setNewsBar(Screen newsBar) {
        this.newsBar = newsBar;
    }

    public Screen getIndexBar() {
        return indexBar;
    }

    public void setIndexBar(Screen indexBar) {
        this.indexBar = indexBar;
    }

    public void displayFunctionView(FunctionView nextFuncView) {
        cardLayout.show(contentArea, nextFuncView.getFunctionViewID().toString());
    }

    public void addFunctionView(FunctionView funcView) {
        contentArea.add(funcView.getContentAreaPanel(), funcView.getFunctionViewID().toString());
    }

    public void setHighlightMenu(Integer functionViewID) {
        menuBar.setHighlightMenu(functionViewID);
    }

    public void changelanguage() {
        this.setFont();
        this.setText();
    }

    public void setColor() {
        this.getIndexBar().setColor();
        this.getNewsBar().setColor();
        this.menuBar.setColor();
        contentArea.setBackground(Color.WHITE);
    }

    private void setText() {
        this.getIndexBar().setText();
        this.getNewsBar().setText();
        this.menuBar.setText();
    }

    private void setFont() {
        this.menuBar.setFont();
        this.getIndexBar().setFont();
        this.getNewsBar().setFont();
    }
}
