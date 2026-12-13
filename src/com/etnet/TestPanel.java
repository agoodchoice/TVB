package com.etnet;

import java.awt.Container;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.network.tcp.TCPConnectController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.brokermonitorstruct.BrokerMonitorQueue;
import com.etnet.storage.struct.brokermonitorstruct.BrokerMonitorStruct;
import com.etnet.storage.struct.brokermonitorstruct.CodeInfo;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryMap;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryStruct;
import com.etnet.storage.struct.fieldstruct.BrokerMap;
import com.etnet.storage.struct.fieldstruct.BrokerStruct;
import com.etnet.storage.struct.fieldstruct.DividendListStruct;
import com.etnet.storage.struct.fieldstruct.FieldInfoList;
import com.etnet.storage.struct.fieldstruct.FieldInfoStruct;
import com.etnet.storage.struct.fieldstruct.FieldStruct;
import com.etnet.storage.struct.fieldstruct.OptionMap;
import com.etnet.storage.struct.fieldstruct.OptionStruct;
import com.etnet.storage.struct.fieldstruct.Top5TransMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.ScalePanel;
import com.etnet.ui.sector.SectorScreen;

import info.clearthought.layout.UnResizableTableLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TestPanel extends Screen {
    JTextField jTextField1 = new JTextField();
    JTextArea jTextField2 = new JTextArea();
    JButton jButton = new JButton("SendCommand");
    // String field = "I5";

    String field = "82S1"; // "82";
    String code = "HSIS.HSI";

	public ArrayList list225= new ArrayList<String>();
	public ArrayList list226= new ArrayList<String>();
	
	public HashMap<String, StockInfo>  stockMap = new HashMap<String, StockInfo>();
	
	class StockInfo{
		public String code = "";
		public String name = "";
		
		public double yearlyHigh = 0.00;
		public double yearlyLow = 0.00;

		public double nominal = 0.00;
		public double pe = 0.00;
		public double yield = 0.00;
		
		public double price_3ago = 0.00;
		public double price_1ago = 0.00;
		public double price_6ago = 0.00;
		public double price_12ago = 0.00;
		
		public String toString() {
			return "code="+ code +",name=" + name +",nominal=" +nominal +",yearlyHigh="
						+ yearlyHigh +",yearlyLow=" +yearlyLow;
		}

	}
	
	public long clickTimes = 0;

    public TestPanel() {
        initPanel();
    }

    TCPConnectController tcpconConnectController;
    CommandController commandController;

    public void initPanel() {
        this.setPreferredSize(new Dimension(500, 500));
        JPanel uPanel = new JPanel();
        this.add(uPanel);
        uPanel.setPreferredSize(new Dimension(480, 50));
        JLabel jLabel1 = new JLabel("sendCommand");
        jLabel1.setPreferredSize(new Dimension(100, 20));
        jTextField1.setPreferredSize(new Dimension(300, 20));
        Font engFont = new Font("Arial", Font.PLAIN, 18);
        jTextField1.setFont(engFont);
        
        jButton.setPreferredSize(new Dimension(80, 20));
        jButton.getMargin();
        jButton.setMargin(new Insets(0, 0, 0, 0));
        

        
        jButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                // TODO Auto-generated method stub
                String command = jTextField1.getText();
                // tcpconConnectController.getTCPSender().sendTestCommand(command, TestPanel.this);
                // tcpconConnectController.getTCPSender().sendTestCommand("", TestPanel.this);

                // int warSeqNo = commandController.subscribeCodeSorting("6", -1, "1", "93", "D", 0, 50,
                // TestPanel.this);
                // int cbbcSeqNo = commandController.subscribeCodeSorting("6", -1, "1", "94", "D", 0, 50,
                // TestPanel.this);
                // System.out.println(warSeqNo);
                // System.out.println(cbbcSeqNo);

                // PortfolioCommand.test_changePortName();
                // PortfolioCommand.test_changeFields();
                // PortfolioCommand.test_getPortForlios();
                // PortfolioCommand.test_addStocks();
                // PortfolioCommand.test_changeStocks();

                // PortfolioCommand.test_addStocks_multi();
                // PortfolioCommand.test_changeStocks_multi();
                // PortfolioCommand.test_deleteStocks();
                // PortfolioCommand.test_getAllStocks();

                // commandController.subscribeChart(command, field, TestPanel.this);
                // commandController.subscribeCode(command, "83", TestPanel.this);

                List<String> codesList = new ArrayList<String>();
                // codesList.add("HSI");
                codesList.add(TestPanel.this.code);
                // codesList.add("61921");
                // codesList.add("8424");
                // /** 0 :brokerfirm, 1 : broker */
                // tcpconConnectController.getTCPSender().sendAddBrokerCommand("0", codesList, null, TestPanel.this);
                // System.out.println(StaticDataController.getWarrantType(command));
                // System.out.println(StaticDataController.getSpreadPrice("0", 30d, Integer.parseInt(command)));
                // commandController.subscribeTop5(command, "H1", TestPanel.this);

                List<String> fieldsList = new ArrayList<String>();

                fieldsList.add(TestPanel.this.field);
                // fieldsList.add("52O1");
                // fieldsList.add("53O1");

                //commandController.subscribeCode(codesList, fieldsList, TestPanel.this);
                codesList.clear();
                codesList.add("1398");
                
                fieldsList.clear();
                fieldsList.add("34");
                
                TestPanel.this.clickTimes++;
                
                if(TestPanel.this.clickTimes %1 ==0) {
//                	Set<String> set225 = new HashSet<String>(TestPanel.this.list225);
//                	Set<String> set226 = new HashSet<String>(TestPanel.this.list226);
//                	set225.retainAll(set226);
//                	
//                	System.err.println("TestPanel.this.list225=" +TestPanel.this.list225);
//                	System.err.println("TestPanel.this.list226=" +TestPanel.this.list226);
//                	
//                	System.err.println("retainAll=" +set225);
                	
                	//System.err.println("stockMap=" + stockMap);
                	
                	//return;
                	
                }else {
                    //TestPanel.this.list225.clear();
                    //TestPanel.this.list226.clear();
                //	stockMap.clear();
                }
                
                int codeTotal = 1; 
//                for(String code: DataLoadScreen.getValidSecCodeSet())
//                {
//                	//String code ="700"; 
//                    codesList.clear();
//                    codesList.add(code);
//                    
//                    fieldsList.clear();
//                    
//                    //fieldsList.add(ResManager.getFieldID("DividendAnnouncement"));
//                    
//                    fieldsList.add(ResManager.getFieldID("DisclosureofInterests"));
//                    fieldsList.add(ResManager.getFieldID("FundRaising"));
//                    
//                  //  CommandController.getInstance().unSubscribeCode(codesList, fieldsList, TestPanel.this);
//                    
//                //	CommandController.getInstance().subscribeCode(codesList, fieldsList, TestPanel.this);
//                	
//                    int a =900;
//                    
//                    
//                   // System.err.println("a=" + a);
//                }
                
                // Set<String>  keySet= getSHShareStockInfoMap
                codesList.clear();
                fieldsList.add(ResManager.getFieldID("code"));
                fieldsList.add(ResManager.getFieldID("nameTChi"));
                fieldsList.add(ResManager.getFieldID("52WkHigh"));
                fieldsList.add(ResManager.getFieldID("52WkLow"));
                
                fieldsList.add(ResManager.getFieldID("nominal"));
                fieldsList.add(ResManager.getFieldID("PERatio"));
                fieldsList.add(ResManager.getFieldID("perYield"));
                fieldsList.add(ResManager.getFieldID("S_cCloseAt1MthsAgo"));
                fieldsList.add(ResManager.getFieldID("S_cCloseAt3MthsAgo"));
                fieldsList.add(ResManager.getFieldID("S_cCloseAt6MthsAgo"));
                fieldsList.add(ResManager.getFieldID("S_cCloseAt12MthsAgo"));

                System.err.println("-- DataLoadScreen.getSHShareStockInfoMap().keySet().size()="
                		+DataLoadScreen.getSHShareStockInfoMap().keySet().size());
                codeTotal =1;
                for(String code: DataLoadScreen.getSHShareStockInfoMap().keySet()) {
                    
                    codesList.add(code);
                    //fieldsList.clear();
                    
                    ++codeTotal;
                    if(codeTotal %20 == 0 ){
                    	System.err.println(codesList);
                    	System.err.println(fieldsList);
                    	CommandController.getInstance().subscribeCode(codesList, fieldsList, TestPanel.this,Sender.COMMAND_ADD_SNAPSHOT);
                    	codesList.clear();
                    	
                    	try {
							Thread.sleep(1*1000);
						} catch (InterruptedException e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}
                    	
                    	break;
                    }
                    
                }
                
                codeTotal =1;
                for(String code: DataLoadScreen.getSZShareStockInfoMap().keySet()) {
                    
                    codesList.add(code);
                	
                    
                    
                    if(++codeTotal  %20 ==0 ){
                    	System.err.println(codesList);
                    	System.err.println(fieldsList);

                    	CommandController.getInstance().subscribeCode(codesList, fieldsList, TestPanel.this,Sender.COMMAND_ADD_SNAPSHOT);
                    	codesList.clear();	
                    	
                    	try {
							Thread.sleep(1*1000);
						} catch (InterruptedException e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}
                    	
                    	break;
                    }
                }
                
                System.err.println("---command is sent....");
            }

            
        });
        
        uPanel.add(jLabel1);
        uPanel.add(jTextField1);
        uPanel.add(jButton);

        JPanel dPanel = new JPanel();
        dPanel.setPreferredSize(new Dimension(480, 400));
        JLabel jLabel2 = new JLabel("receive");
        jLabel2.setPreferredSize(new Dimension(100, 48));
        jTextField2.setPreferredSize(new Dimension(300, 350));
        jTextField2.setLineWrap(true);
        dPanel.add(jLabel2);
        dPanel.add(jTextField2);
        this.add(dPanel);
        
        jLabel1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(final MouseEvent e) {
                super.mouseClicked(e);
                
                stockMap.clear();
                System.err.println("--stockMap.clear()");
                //label.setEnabled(false);
                //label.removeMouseListener(this);
            }
         });
        
        jLabel2.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(final MouseEvent e) {
                super.mouseClicked(e);
                
                for(String code: stockMap.keySet()) {
                	StockInfo info = stockMap.get(code);
                	System.err.println("--- code=" + code +", price=" + info.nominal);
                }
            }
         });
        
    }

    @Override
    public void active(String code) {
        // TODO Auto-generated method stub

    }

    @Override
    public void clearData() {
        // TODO Auto-generated method stub

    }

    @Override
    public void inactive() {
        // TODO Auto-generated method stub

    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
        // TODO Auto-generated method stub

    }

    public void unRegfields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
        // TODO Auto-generated method stub

    }

    public synchronized void update(DataStruct obj) {
        // TODO Auto-generated method stub
        StringBuilder sb = new StringBuilder();
        if (obj == null)
            return;

        //System.err.println("obj=" + obj);

        if (obj instanceof SortStruct) {
            SortStruct value = (SortStruct) obj;
            List<String> list = value.getList();
            for (int i = 0; i < list.size(); i++) {
                sb.append(list.get(i));
                sb.append(" ");
            }
        } else if (obj instanceof BrokerMonitorQueue) {
            BrokerMonitorQueue brokerMonitorQueue = (BrokerMonitorQueue) obj;
            Map<String, BrokerMonitorStruct> map = brokerMonitorQueue.getMonitorMap();
            Iterator<String> iterator = map.keySet().iterator();
            for (int i = 0; iterator.hasNext(); i++) {
                String key = iterator.next();
                BrokerMonitorStruct bs = brokerMonitorQueue.getMonitorStruct(key);
                System.out.println("spreadNo : " + bs.getSpreadNo());
                Iterator<Integer> iterator2 = bs.getAskCodeInfo().keySet().iterator();
                for (int j = 0; iterator2.hasNext(); j++) {
                    Integer co = iterator2.next();
                    CodeInfo info = bs.getAskCodeInfo().get(co);
                    System.out.println("AskCode :" + info.getCode());
                    System.out.println("AskCount : " + info.getCount());
                }
                Iterator<Integer> iterator3 = bs.getBidCodeInfo().keySet().iterator();
                for (int j = 0; iterator3.hasNext(); j++) {
                    Integer co = iterator3.next();
                    CodeInfo info = bs.getBidCodeInfo().get(co);
                    System.out.println("BidCode :" + info.getCode());
                    System.out.println("BidCount : " + info.getCount());
                }

            }
        } else if (obj instanceof QuoteQueue) {
            QuoteQueue value = (QuoteQueue) obj;
//            QuoteStruct com.etnet.storage.struct.QuoteQueue.getStruct(int i)

            QuoteStruct quoteStruct = value.getStruct(0);
            String code  = quoteStruct.getCode();
            
            Object obj2 = quoteStruct.getFieldValueMap().get(this.field);
            int a=100;
            //System.err.println("quoteStruct.getFieldValueMap() =" + quoteStruct.getFieldValueMap().keySet());
            for(String DataKey : quoteStruct.getFieldValueMap().keySet()){
            	Object dataValue = quoteStruct.getFieldValueMap().get(DataKey);
            	
            	if(DataKey.equals("458") && dataValue == null) {
            		System.err.println("====code=" + code + "\tFID=" + DataKey + "\t Value=" + dataValue);
            	}
            	
            	System.err.println("====code=" + code + "\tFID=" + DataKey + "\t Value=" + dataValue);
            	
            	if(!DataKey.equalsIgnoreCase("1") && dataValue != null) {
            		System.err.println("---code=" + code + "\tFID=" + DataKey + "\t Value=" + dataValue);
            		
        			StockInfo info  = this.stockMap.get(code);
        			if(info == null) {
        				info = new StockInfo();
        				// this.list225.add(code);
        			}

            		if(DataKey.equals(ResManager.getFieldID("nameTChi"))) {
            			info.name = (String)dataValue;
            		}else if(DataKey.equals("52WkHigh")) {
            			info.yearlyHigh = (Double)dataValue;
            		}else if(DataKey.equals("52WkLow")) {
            			info.yearlyLow = (Double)dataValue;
            		}else if(DataKey.equals("nominal")) {
            			info.nominal = (Double)dataValue;
            		}else if(DataKey.equals("PERatio")) {
            			info.pe = (Double)dataValue;
            		}else if(DataKey.equals("perYield")) {
            			info.yield = (Double)dataValue;
            		}else if(DataKey.equals("S_cCloseAt1MthsAgo")) {
            			info.price_1ago = (Double)dataValue;
            		}else if(DataKey.equals("S_cCloseAt3MthsAgo")) {
            			info.price_3ago = (Double)dataValue;
            		}else if(DataKey.equals("S_cCloseAt6MthsAgo")) {
            			info.price_6ago = (Double)dataValue;
            		}else if(DataKey.equals("S_cCloseAt12MthsAgo")) {
            			info.price_12ago = (Double)dataValue;
            		}
            		
            		
            		this.stockMap.put(code, info);
            	}

//            	if(!DataKey.equalsIgnoreCase("1")) {
//            		System.err.println("---code=" + code + "\tFID=" + DataKey + "\t Value=" + dataValue);
//            	}

            }
            


            FieldStruct fieldStruct = (FieldStruct) value.getStruct(0).getFieldValueMap().get(this.field);
            if (fieldStruct instanceof OptionMap) {
                OptionMap optionMap = (OptionMap) fieldStruct;
                Map<Double, OptionStruct> map = optionMap.getMap();
                Iterator<Double> iterator = map.keySet().iterator();
                for (int i = 0; iterator.hasNext(); i++) {
                    Double key = iterator.next();
                    OptionStruct struct = map.get(key);
                    System.out.println("key : " + key + ", put :" + struct.getPutValue() + ", call :"
                            + struct.getCallValue());
                }
            }
            
            if (fieldStruct instanceof ChartData) {
                ChartData chartData = (ChartData) fieldStruct;
                ChartMainMap chartMainMap = chartData.getMainMap();
                Map<String, ChartMainStruct> map = chartMainMap.getMap();
                Iterator<String> dates = map.keySet().iterator();
                for (int i = 0; dates.hasNext(); i++) {
                    String date = dates.next();
                    ChartMainStruct struct = map.get(date);
                    System.out.println("ChartData-->" + "\tdate : " + date + ",isNewLine:" + struct.isNewLine()
                            + ",open:" + struct.getOpen() + ",high:" + struct.getHigh() + ",low:" + struct.getLow()
                            + ",close:" + struct.getClose() + ",volume:" + struct.getVolume());
                }

                System.out.println("chartQueue size : " + chartMainMap.size());

            }
            if (fieldStruct instanceof Top5TransMap) {
                System.out.println(((Top5TransMap) fieldStruct).size());
            }
            if (fieldStruct instanceof BidAskSummaryMap) {
                Map<Integer, BidAskSummaryStruct> map = ((BidAskSummaryMap) fieldStruct).getMap();
                BidAskSummaryStruct struct = null;
                int spreadNo = 0;
                String txt = "";
                for (Integer key : map.keySet()) {
                    struct = map.get(key);
                    if (struct != null) {
                        spreadNo = struct.getSpreadNo();
                        if ((txt = struct.getBidNumber()) != null) {
                            // bidNo[spreadNo].setText(txt);
                        }
                        if ((txt = struct.getBidVolume()) != null) {
                            // bidVolume[spreadNo].setText(txt);
                        }
                        if ((txt = struct.getAskNumber()) != null) {
                            // askNo[spreadNo].setText(txt);
                        }
                        if ((txt = struct.getAskVolume()) != null) {
                            // askVolume[spreadNo].setText(txt);
                        }
                    }
                }
            }
            if (fieldStruct instanceof BrokerMap) {
                Map<Integer, BrokerStruct> map = ((BrokerMap) fieldStruct).getMap();
                BrokerStruct struct = null;
                int spreadNo = 0;
                String txt = "";
                for (Integer key : map.keySet()) {
                    struct = map.get(key);
                    if (struct != null) {
                        spreadNo = struct.getSpreadNo();
                    }
                }

            }
            if (fieldStruct instanceof OptionMap) {
                Map<Double, OptionStruct> map = ((OptionMap) fieldStruct).getMap();
                Iterator<Double> keyIterator = map.keySet().iterator();
                for (int i = 0; keyIterator.hasNext(); i++) {
                    Double key = keyIterator.next();
                    OptionStruct optionStruct = map.get(key);
                    System.out.println(optionStruct);
                }
            }
        }

        jTextField2.setText(sb.toString());
    }

    public void setTCPConnectController(TCPConnectController tcpconConnectController) {
        this.tcpconConnectController = tcpconConnectController;
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
        // TODO Auto-generated method stub

    }

    public CommandController getCommandController() {
        return null;
    }

    public void setCommandController(CommandController commandController) {
        this.commandController = commandController;

    }

    public void setColor() {

    }

    public void setFont() {

    }

    public void setText() {

    }

    public static void main(String[] args) {
        JFrame f = new JFrame();
        Container c = f.getContentPane();
        double size[][] = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        c.setLayout(new UnResizableTableLayout(size));
        JPanel j1 = new ScalePanel();
        c.add(j1, "0,0");

        j1.setLayout(new UnResizableTableLayout(size));
        
        //j1.add(new SectorScreen(999999), "0,0");
        
        j1.add(new TestPanel(), "0,0"); 
        
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(new Dimension(700 + 8, 700 + 30));
        f.setVisible(true);
    }
    
}
