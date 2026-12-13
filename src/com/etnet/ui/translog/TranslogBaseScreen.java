package com.etnet.ui.translog;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.Top5TransMap;
import com.etnet.storage.struct.fieldstruct.transstruct.TransQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.singlequote.HeaderPanel;

/**
 * transaction screen
 * 
 * @author larry
 */
public abstract class TranslogBaseScreen extends Screen {

    protected UpdateScreen updateScreen;
    protected HeaderPanel headerPanel;
    protected FilterPanel filterPanel;
    protected JPanel dataPanel1;
    protected JPanel divPanel;
    protected WholeDayPanel wholeDayPanel;
    protected SummaryPanel summaryPanel;
    protected TransChartPanel transChartPanel;

    protected boolean isTop20Chart = true;

    protected TransChartPanel top20PriceChart;

    protected CommandController quoteCommandController;

    protected TransQueue currentTransQueue;
    protected Timer timer;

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
//	
//    private javax.swing.Timer updateTimer = new javax.swing.Timer(1000, timerAction);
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
    
    public TranslogBaseScreen(Integer ID) {
        super(ID);
        screenType = StaticConst.SCREEN_TYPE_TRANSACTION;
    }

    /**
     * init panel
     */
    public void layoutComponent() {
        final double BH = 590d;
        double size[][] = { { 0.60, 5, TableLayout.FILL }, { 40 / BH, 130 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        dataPanel1.setLayout(new TableLayout(Util.FILLSIZE));
        dataPanel1.add(top20PriceChart, "0,0");

        updateScreen.setHeaderPanel(headerPanel);
        updateScreen.setOutterScreen(this);

        headerPanel.setTransactionScreen(this);

        this.add(headerPanel, "0, 0, 2, 0");
        this.add(filterPanel, "0, 1, 2, 1");
        this.add(dataPanel1, "0,2");
        this.add(divPanel, "1,2");
        this.add(wholeDayPanel, "2, 2");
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
//        	 if (!tempqueue.isHttpData() && !tempqueue.isSnapShot()) {
//        	    	if(currentTimeStamp - upateTimeStamp < 1 *1000) {
//        	    		return;
//        	    	}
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

                    TranslogBaseScreen.this.wholeDayPanel.refresh(struct);
                    TranslogBaseScreen.this.filterPanel.refresh(struct);

                    summaryPanel.refresh(struct);

                    transChartPanel.refresh(struct);
                    Map fieldValueMap = struct.getFieldValueMap();
                    TransQueue tempQueue = (TransQueue) fieldValueMap.get(ResManager.getFieldID("transQueue_1"));
                    String currencyType = (String) fieldValueMap.get(ResManager.getFieldID("currency"));
                    Top5TransMap top5TranMap = (Top5TransMap) fieldValueMap.get(ResManager.getFieldID("Top5TranPrice"));
                    if (currencyType != null) {
                        top20PriceChart.refresh(currencyType);
                    }

                    if (getFunctionViewID() == IQClient.SH_ASHARES_TRANS_ID) {
                        if (top5TranMap != null) {
                            top20PriceChart.refresh(top5TranMap);
                        }
                    } else {
                        // Only after HTTP Data and snapshot data comes, Top20 will show.
                    	//System.err.println("---");
                        if (queue.isHttpData()) {
                        	
                            currentTransQueue = tempQueue;
                            top20PriceChart.refresh(currentTransQueue);
                            // refreshTop20();
                        }
                        if (currentTransQueue != null) {
                            currentTransQueue = tempQueue;
                            if (queue.isSnapShot()) {
                                top20PriceChart.refresh(currentTransQueue);
                            }
                        }
                    }
                }
                
                // isUpdateDone = true;
            }
        });
    }

    // Thread currentThread;

    public void refreshTop20(int delay) {
        timer = new Timer(delay, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        top20PriceChart.refresh(currentTransQueue);
                    }
                });
            }
        });
        timer.start();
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
    }

    public void restartTimer() {
        if (!timer.isRunning()) {
            timer.start();
        } else {
            timer.stop();
            timer.start();
        }
    }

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
        wholeDayPanel.setColor();
        transChartPanel.setColor();
        summaryPanel.setColor();
        filterPanel.setColor();
        top20PriceChart.setColor();
        Color bgColor = ResManager.getColor("BG");
        divPanel.setBackground(bgColor);
    }

    @Override
    public void setFont() {
        headerPanel.setFont();
        wholeDayPanel.setFont();
        transChartPanel.setFont();
        summaryPanel.setFont();
        filterPanel.setFont();
        top20PriceChart.setFont();
    }

    @Override
    public void setText() {
        wholeDayPanel.setText();
        transChartPanel.setText();
        summaryPanel.setText();
        filterPanel.setText();
        top20PriceChart.setText();
        headerPanel.setText();
    }

    public boolean needTransCode() {
        return true;
    }

    public JPanel getDataPanel1() {
        return dataPanel1;
    }

    public void setDataPanel1(JPanel dataPanel1) {
        this.dataPanel1 = dataPanel1;
    }

    public TransChartPanel getTop20PriceChart() {
        return top20PriceChart;
    }

    public SummaryPanel getSummaryPanel() {
        return summaryPanel;
    }

    public WholeDayPanel getWholeDayPanel() {
        return wholeDayPanel;
    }

    static boolean DEBUGMODE = false;

    /** Key action */
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DECIMAL:
            deciPressed();
            break;
        case ScreenAction.KEY_ADD:
            addPressed();
            break;
        case ScreenAction.KEY_SUBTRANT:
            suntraitPressed();
            break;
        case ScreenAction.KEY_DIVIDE:
            dividPressed();
            break;
        default:
            break;
        }
    }

    public void deciPressed() {
    }

    public void dividPressed() {
        if (getFunctionViewID() == IQClient.SH_ASHARES_TRANS_ID) {
            return;
        }
        int totalTape = 3;
        int tapeIndexSelected = filterPanel.tpanel.getSelectedIndex();
        tapeIndexSelected = (tapeIndexSelected + 1) % totalTape;
        filterPanel.changeTape(tapeIndexSelected);
    }

    public void addPressed() {
        wholeDayPanel.scrollpane.scroll(SwingConstants.VERTICAL, 1);
    }

    public void suntraitPressed() {
        wholeDayPanel.scrollpane.scroll(SwingConstants.VERTICAL, -1);
    }

    public void setFocus() {
        super.setFocus();
    }

    public HeaderPanel getHeaderPanel() {
        return headerPanel;
    }
}
