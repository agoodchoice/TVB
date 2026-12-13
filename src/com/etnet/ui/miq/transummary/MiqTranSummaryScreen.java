package com.etnet.ui.miq.transummary;

import info.clearthought.layout.TableLayout;

//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.transstruct.TransQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.miq.medsinglequote.MedHeaderPanel;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.translog.TransAnalysisPanel;
import com.etnet.ui.translog.TransChartPanel;
import com.etnet.ui.translog.WholeDayPanel;

public class MiqTranSummaryScreen extends Screen {
    UpdateScreen updateScreen = new UpdateScreen();
    MedHeaderPanel headerPanel = new MedHeaderPanel(updateScreen, true, CodeSearchJPanel.SCREEN_TYPE_MED_NORMAL);
    TransAnalysisPanel transAnalysisPanel;
    WholeDayPanel wholeDayPanel;
    TransChartPanel transChartPanel;
    // Top20PriceChart top20PriceChart;
    JPanel dataPanel1 = new JPanel();

    // ImagePanel switchBtn = new ImagePanel();
    Icon top20ChartIcon = new ImageIcon(this.getClass().getClassLoader()
            .getResource("resource/images/miq/Top20Chart.gif"));
    Icon tranChartIcon = new ImageIcon(this.getClass().getClassLoader()
            .getResource("resource/images/miq/TranChart.gif"));
    public static final int TOP20_CHART = 0;
    public static final int TRAN_CHART = 1;
    int contentType = TOP20_CHART;
    private String code;

    private CommandController quoteCommandController;
    private String currHCode = "";
    private Set<String> fieldSet = new HashSet<String>();

//    long upateTimeStamp = 0;
//    DataStruct obj4update = null;
//    boolean isHaveNewData = false;
//    boolean isUpdateDone = false;
//    
//    ActionListener timerAction = new ActionListener() {
//        public void actionPerformed(ActionEvent e) {
//        	if(obj4update != null && isHaveNewData && isUpdateDone) {
//        		update(obj4update);
//        	}
//        }
//    };
//    private javax.swing.Timer updateTimer = new javax.swing.Timer(1000, timerAction);
//
//    
//    public void setActive(boolean isActive) {
//    	super.setActive(isActive);
//    	
//        if(isActive) {
//        	if(!updateTimer.isRunning()){
//        		updateTimer.start();
//        	}
//        }else {
//        	if(updateTimer.isRunning()){
//        		updateTimer.stop();
//        	}
//        }
//    	
//    }
    
    public MiqTranSummaryScreen(Integer ID) {
        super(ID);
        screenType = StaticConst.SCREEN_TYPE_TRANSACTION;
        this.setScreenViewType(ScreenViewType.MIQ);
        this.createGUI();
        setCdSearchJPanel(headerPanel.cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
        headerPanel.setTransactionScreen(this);
    }

    public void createGUI() {
        final double BW = 580D;
        final double BH = 310D;
        final double adj = 20D;
        double size[][] = { { (315 - adj) / BW, 2, TableLayout.FILL }, { 20 / BH, 80 / BH, 2, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        // switchBtn.setOpaque(false);
        // switchBtn.setBaseSize(24, 18);
        // switchBtn.addMouseListener(new MouseAdapter() {
        // @Override
        // public void mouseClicked(MouseEvent e) {
        // changeContent();
        // }
        // });
        // headerPanel.setButton(switchBtn);
        updateScreen.setHeaderPanel(headerPanel);
        updateScreen.setOutterScreen(this);

        wholeDayPanel = new WholeDayPanel(this);
        transAnalysisPanel = new TransAnalysisPanel(this.getScreenViewType(), this);
        // top20PriceChart = new Top20PriceChart(this);
        transChartPanel = new TransChartPanel(this);

        dataPanel1.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        dataPanel1.add(transChartPanel, "0,0");
        // this.changeContent();

        this.add(headerPanel, "0, 0, 2, 0");
        this.add(transAnalysisPanel, "0, 1");
        this.add(dataPanel1, "0, 3");
        this.add(wholeDayPanel, "2, 1, 2, 3");
        // refreshTop20();
    }

    // boolean isActive = false;

    public void active(String code) {
        if (updateScreen.getCommandController() == null)
            updateScreen.setCommandController(this.getCommandController());
        if (!isActive()) {
            changeCode(code);
            updateScreen.active(code);
            this.setFocus();
            // isActive = true;
            setActive(true);
        }
    }

    public void active(Map<Object, Object> linkInfoMap) {
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        if (code == null)
            code = currHCode;
        if (code == null || code.equals(""))
            code = StaticConst.DEFAULTCODE_HK;
        active(code);
    }

    /**
     * to show another stock data,if the stock code is same with current,the change action will not happen
     * 
     * @param code
     */
    public void changeCode(final String code) {
        if ((code == null || code.equals(""))) {
            return;
        }
        this.code = code;
        clearData();

        updateScreen.changeCode(code);

        // filterPanel.addField(this.fieldSet);
        if (fieldSet != null) {
            fieldSet.add(ResManager.getFieldID("transQueue_1"));
            fieldSet.add(ResManager.getFieldID("buySellTurnoverRatioBar"));
        }

        wholeDayPanel.addField(this.fieldSet);
        transChartPanel.addField(this.fieldSet);

        Thread t = new Thread(new Runnable() {
            public void run() {
                quoteCommandController
                        .subscribeCodeTrans(code, new Vector<String>(fieldSet), MiqTranSummaryScreen.this);
            }
        });
        t.start();
        currHCode = code;
        headerPanel.addHistory(code);
    }

    public void changeSecCode(String code) {
        changeCode(code);
    }

    /**
     * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has been
     * done in Data process layer.
     */
    public void reconnect() {

        quoteCommandController.unSubscribeCode(currHCode, new Vector<String>(fieldSet), MiqTranSummaryScreen.this);

        quoteCommandController.subscribeCodeTrans(currHCode, new Vector<String>(fieldSet), MiqTranSummaryScreen.this);

    }

    @Override
    public String getCodeForController() {
        return currHCode;
    }

    /**
     * this method will unsubscribe fieldid of the screen
     */
    public void clearData() {
        if (fieldSet != null && fieldSet.size() > 0)
            quoteCommandController.unSubscribeCode(currHCode, new Vector(fieldSet), this);
        fieldSet = new HashSet();
        headerPanel.clearData();
        transAnalysisPanel.clearData();
        transChartPanel.clearData();
        // top20PriceChart.clearData();
        currentTransQueue = null;
        wholeDayPanel.clearData();
    }

    /**
     * set the screen state to be inactive
     */
    public void inactive() {
        clearData();
        // isActive = false;
        setActive(false);
        // filterPanel.resetFilter();
        // this.changeContent();
        updateScreen.inactive();
    }

    
    /**
     * Server data received and processed, then display to the interface
     */
    public synchronized void update(final DataStruct obj) {
//    	long currentTimeStamp = System.currentTimeMillis();
//    	obj4update = obj;
//    	isHaveNewData = true;
//    	
//        if (obj != null && obj instanceof QuoteQueue) {
//        	QuoteQueue tempqueue = (QuoteQueue) obj;
//        	if(!tempqueue.isHttpData() && !tempqueue.isSnapShot()) {
//        	   	if(currentTimeStamp - upateTimeStamp < 1 * 1000) {
//        	    	return;
//        	    }
//        	 }
//        }
//    	
//    	upateTimeStamp = currentTimeStamp;

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
            	// isHaveNewData = false;
            	
                if (obj != null && obj instanceof QuoteQueue) {
                    QuoteQueue queue = (QuoteQueue) obj;
                    QuoteStruct struct = queue.getStruct(0);
                    MiqTranSummaryScreen.this.wholeDayPanel.refresh(struct);
                    transAnalysisPanel.refresh(struct);
                    transChartPanel.refresh(struct);
                    Map fieldValueMap = struct.getFieldValueMap();
                    TransQueue tempQueue = (TransQueue) fieldValueMap.get(ResManager.getFieldID("transQueue_1"));
                    if (tempQueue != null) {
                        // if (currentTransQueue == null
                        // || (currentTransQueue == tempQueue && Util.tolong(currentTransQueue.getAllTurnover()) == 0))
                        // top20PriceChart.refresh(tempQueue);
                        if (currentTransQueue != tempQueue) {
                            currentTransQueue = tempQueue;
                        }
                    }
                }
                
               // isUpdateDone = true;
            }
        });
    }

    TransQueue currentTransQueue;

    Thread currentThread;

    // public void refreshTop20() {
    // if (currentThread == null) {
    // Thread t = new Thread(new Runnable() {
    // public void run() {
    // while (true) {
    // try {
    // SwingUtilities.invokeLater(new Runnable() {
    // public void run() {
    // top20PriceChart.refresh(currentTransQueue);
    // }
    // });
    // Thread.sleep(15000);
    // } catch (InterruptedException e) {
    // e.printStackTrace();
    // }
    // }
    // }
    // });
    // currentThread = t;
    // t.start();
    // }
    // }

    /**
     * the quoteCommandController to set
     * 
     * @param quoteCommandController
     */
    public void setCommandController(CommandController quoteCommandController) {
        this.quoteCommandController = quoteCommandController;
    }

    /**
     * @return the quoteCommandController
     */
    public CommandController getCommandController() {
        return this.quoteCommandController;
    }

    @Override
    public void setColor() {
        headerPanel.setColor();
        transAnalysisPanel.setColor();
        transChartPanel.setColor();
        // top20PriceChart.setColor();
        wholeDayPanel.setColor();
        this.setBackground(ResManager.getColor("BG"));
    }

    @Override
    public void setFont() {
        headerPanel.setFont();
        transAnalysisPanel.setFont();
        // top20PriceChart.setFont();
        transChartPanel.setFont();
        wholeDayPanel.setFont();
    }

    @Override
    public void setText() {
        headerPanel.setText();
        transAnalysisPanel.setText();
        // top20PriceChart.setText();
        transChartPanel.setText();
        wholeDayPanel.setText();
    }

    public JPanel getDataPanel1() {
        return dataPanel1;
    }

    public void setDataPanel1(JPanel dataPanel1) {
        this.dataPanel1 = dataPanel1;
    }

    // public Top20PriceChart getTop20PriceChart() {
    // return top20PriceChart;
    // }

    public WholeDayPanel getWholeDayPanel() {
        return wholeDayPanel;
    }

    public MedHeaderPanel getTopPanel() {
        return headerPanel;
    }

    /** Key action */
    // public void keyPressed(int key)
    // {
    // switch (key)
    // {
    // case ScreenAction.KEY_DECIMAL:
    // deciPressed();
    // break;
    // case ScreenAction.KEY_ADD:
    // addPressed();
    // break;
    // case ScreenAction.KEY_SUBTRANT:
    // suntraitPressed();
    // break;
    // case ScreenAction.KEY_DIVIDE:
    // dividPressed();
    // break;
    // default:
    // break;
    // }
    // }
    //
    // public void deciPressed()
    // {
    // // switch (this.selectedIndex) {
    // // case 0:
    // // topFiftySecPanel.changeTypeInFifty();
    // // break;
    // //
    // // default:
    // // break;
    // // }
    // }
    //
    // public void dividPressed()
    // {
    // int totalTape = 3;
    // int tapeIndexSelected = filterPanel.tpanel.getSelectedIndex();
    // tapeIndexSelected = (tapeIndexSelected + 1) % totalTape;
    // filterPanel.changeTape(tapeIndexSelected);
    // }
    //
    // public void addPressed()
    // {
    // wholeDayPanel.scrollpane.scroll(SwingConstants.VERTICAL, 1);
    // // topFiftySecPanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
    // // switch (this.selectedIndex) {
    // // case 0:
    // // topFiftySecPanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
    // // break;
    // //
    // // default:
    // // break;
    // // }
    // }
    //
    // public void suntraitPressed()
    // {
    // wholeDayPanel.scrollpane.scroll(SwingConstants.VERTICAL, -1);
    // // switch (this.selectedIndex) {
    // // case 0:
    // // topFiftySecPanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
    // // break;
    // //
    // // default:
    // // break;
    // // }
    // }
    public void setFocus() {
        headerPanel.setFocus();
    }

    /**************************************************************************/
    @Override
    public boolean isBelongToFIQ() {
        return false;
    }

    // private void changeContent() {
    // contentType = (contentType + 1) % 2;
    // if (contentType == MiqTranSummaryScreen.TOP20_CHART) {
    // dataPanel1.removeAll();
    // dataPanel1.add(top20PriceChart, "0,0");
    // switchBtn.setIcon(tranChartIcon);
    // } else if (contentType == MiqTranSummaryScreen.TRAN_CHART) {
    // dataPanel1.removeAll();
    // dataPanel1.add(transChartPanel, "0,0");
    // switchBtn.setIcon(top20ChartIcon);
    // }
    //
    // // dataPanel1.validate();
    // dataPanel1.revalidate();
    // dataPanel1.repaint();
    // }

    /**************************************************************************/
    @Override
    public boolean needTransCode() {
        return true;
    }

    public String getCode() {
        return code;
    }

    public JTextField getTextField() {
        return getTopPanel().getTextField();
    };
}
