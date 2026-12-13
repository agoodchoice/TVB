package com.etnet.ui.comm;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseEvent;

import com.etnet.ui.broker.BrokerSearchJPanel;
import com.etnet.ui.monitorlist.CodeSearchJPanel;

/**
 * @classname : ToolKitMouseEvent.java
 * @author : chris
 * @version :
 * @data : 2011-3-25
 */
public class ToolKitMouseEvent {
    CodeSearchJPanel cdSearchJPanel;
    BrokerSearchJPanel brokerSearchJPanel;
    private AWTEventListener l;

    public ToolKitMouseEvent(CodeSearchJPanel cdSearchJPanel) {
        this.cdSearchJPanel = cdSearchJPanel;
        keyinit(cdSearchJPanel);
    }

    public ToolKitMouseEvent(BrokerSearchJPanel brokerSearchJPanel) {
        this.brokerSearchJPanel = brokerSearchJPanel;
        keyinit(brokerSearchJPanel);
    }

    private void keyinit(final Component comp) {
        l = new AWTEventListener() {
            public void eventDispatched(AWTEvent event) {
                if (event instanceof MouseEvent) {
                    if (event.getID() != MouseEvent.MOUSE_PRESSED) {
                        return;
                    }

                    if (comp.isShowing()) {
                        Component source = ((Component) ((MouseEvent) event).getSource());
                        boolean isSearchPanel = false;
                        while (source != null) {
                            source = source.getParent();
                            if (source instanceof CodeSearchJPanel) {
                                isSearchPanel = true;
                                break;
                            }
                        }
                        double x = ((MouseEvent) event).getX();
                        double y = ((MouseEvent) event).getY();
                        if (isSearchPanel && comp.contains((int) x, (int) y)) {
                            comp.setVisible(true);
                            return;
                        }
                        comp.setVisible(false);
                    }
                }
            }
        };
        Toolkit tk = Toolkit.getDefaultToolkit();
        tk.addAWTEventListener(l, AWTEvent.MOUSE_EVENT_MASK);
    }

    public void destory() {
        Toolkit.getDefaultToolkit().removeAWTEventListener(l);
        this.brokerSearchJPanel = null;
        this.cdSearchJPanel = null;
    }
}
