package com.etnet.ui.comm;

import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.BrokerSearchJPanel;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.singlequote.InlineWarrantPopup;

/**
 * A function view of IQ.
 * 
 * @author IQ team
 */
public abstract class Screen extends JPanel implements FunctionView, CodeSearchable {
    private boolean isActive = false;
    protected String screenType = StaticConst.SCREEN_TYPE_DEFAULT;

    protected int TV_Mode = Mode_NORMAL;
    
    public static final int Mode_NORMAL = 0;
    public static final int Mode_TV1 = 1;
    public static final int Mode_TV2 = 2;
    public static final int Mode_TV3 = 3;
    
    public int getTVMode() {
    	return this.TV_Mode;
    }
    
    public boolean isTV3_Mode() {
    	return this.TV_Mode == Mode_TV3;
    }
    public void setTVMode(int TV_Mode) {
    	 this.TV_Mode = TV_Mode;
    }

    
    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    	InlineWarrantPopup.getInstance().setVisible(false);
    }

    private Integer functionViewID;
    public JFrame frame;
    public JDialog dialog;

    public int getFunctionViewType() {
        return FunctionView.EMBED_SCREEN_FUNCTIONVIEW;
    }

    public void setFrame(JFrame frame) {
        this.frame = frame;
    }
    
    public void destroy() {
    	
    }
    
    public void setDialog(JDialog dialog) {
        this.dialog = dialog;
    }

    public Integer getFunctionViewID() {
        return functionViewID;
    }

    public void setFunctionViewID(Integer functionViewID) {
        this.functionViewID = functionViewID;
    }

    public boolean isBelongToFIQ() {
        return true;
    }

    public JPanel getContentAreaPanel() {
        return this;
    }

    public Screen() {
        this.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                // cdSearchJPanel.codeSearchListTablePanel.setTableInfocus(false);
                IQClient.printFocus("focusGained in " + this.getClass().getSimpleName());
                InlineWarrantPopup.getInstance().setVisible(false);
            }

            public void focusLost(FocusEvent e) {
                IQClient.printFocus("focusLost in " + this.getClass().getSimpleName());
                InlineWarrantPopup.getInstance().setVisible(false);
            }
        });

    }

    public Screen(Integer ID) {
        this();
        this.functionViewID = ID;
    }

    public Screen(Integer ID, int TV_Type) {
    	this(ID);
    	this.TV_Mode = TV_Type;
    }
    
    // store FieldToPanelMap for all security codes of this screen
    protected Map<String, Map<String, List<IQPanel>>> codeToFieldPanelMap = new TreeMap<String, Map<String, List<IQPanel>>>();
    protected CommandController commandController;

    public void active(String code) {
    }

    public void inactive() {
    }

    public void changeSecCode(String newCode) {
    }

    public void active(Map<Object, Object> linkInfoMap) {
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        if (code == null || code.equals(""))
            code = StaticConst.DEFAULTCODE_HK;
        active(code);
    }

    public String getIndustryCode() {
        return null;
    }

    public String getUnderlyingCode() {
        return null;
    }

    public String getRelatedACode() {
        return null;
    }

    public String getCode() {
        return null;
    }

    public void regFields(String code, Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    };

    public void unRegFields(String code, Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    };

    /**
     * Update this screen when client received the data this screen need.
     * 
     * @param obj
     */
    public abstract void update(DataStruct dataStruct);

    /**
     * Clear data for screen.
     */
    public void clearData() {
    }

    /**
     * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has been
     * done in Data process layer.
     */
    public void reconnect() {
    }

    /**
     * Print log info of screen.
     */
    public void printLog() {
        // for temp test, this method should be abstract, and implemented by
        // subclass.
        // TODO
    }

    public void setColor() {
    }

    public void setFont() {
    }

    public void setText() {
    }

    public void changeLanguage() {
        this.setFont();
        this.setText();
    }

    public CommandController getCommandController() {
        return commandController;
    }

    public void setCommandController(CommandController commandController) {
        this.commandController = commandController;
    }

    public void windowDeIconified() {
    }

    public void setFocus() {
        boolean ret = this.requestFocusInWindow();
        if (!ret) {
            this.requestFocus();
        }

        IQClient.printFocus("setFocus in " + this.getClass().getSimpleName());
    }

    public void keyPressed(int key) {
    }

    public String getScreenType() {
        return screenType;
    }

    public void setCdSearchJPanel(CodeSearchJPanel cdSearchJPanel) {
        // new ToolKitMouseEvent(cdSearchJPanel);
    }

    public void setBrokerSearchJPanel(BrokerSearchJPanel brokerSearchJPanel) {
        // new ToolKitMouseEvent(brokerSearchJPanel);
    }

    private ScreenViewType screenViewType = ScreenViewType.FIQ;
    private IQViewPort viewPort;
    private double ratio;
    private double xRatio;
    private double yRatio;
    private JTextField textField;

    public ScreenViewType getScreenViewType() {
        return screenViewType;
    }

    public void setScreenViewType(ScreenViewType screenViewType) {
        this.screenViewType = screenViewType;
    }

    public String getCodeForController() {
        return null;
    }

    public boolean isFromAHScreen() {
        return false;
    }

    public boolean needTransCode() {
        return false;
    }

    public IQViewPort getViewPort1() {
        return viewPort;
    }

    public void setViewPort1(IQViewPort viewPort) {
        this.viewPort = viewPort;
    }

    public JTextField getTextField() {
        return this.textField;
    }

    public void setTextField(JTextField textField) {
        this.textField = textField;
    }

    public String toString() {
        return this.getClass().getSimpleName();
    }

    public boolean isAutoResize() {
        return false;
    }

    public void setRatio(double ratio, double xRatio, double yRatio) {
        this.ratio = ratio;
        this.xRatio = xRatio;
        this.yRatio = yRatio;
    }

    public double getRatio() {
        return ratio;
    }

    public double getXRatio() {
        return xRatio;
    }

    public double getYRatio() {
        return yRatio;
    }

}
