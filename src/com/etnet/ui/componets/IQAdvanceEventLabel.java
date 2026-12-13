package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import com.etnet.ui.ResManager;
import com.etnet.ui.chart.commchart.panel.ResizeInterface;
import com.etnet.utilities.SwingUtil;

public class IQAdvanceEventLabel extends IQLabel implements ResizeInterface {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    public static enum EventType {
        suspended, VCM, CAS , CAS_GRAY, POS, POS_GRAY, other, HK_A_COMMON, HK_SZ, ETF, AH, DTDC, delisting, riskAlert;

        private int type;

        public void setType(int type) {
            this.type = type;
        }

        public int getType() {
            return type;
        }
    }

    private LinkedHashMap<EventType, Object> ordersMap = new LinkedHashMap<EventType, Object>();
    private Map<EventType, String> toolTipsMap = new HashMap<EventType, String>();
    private String splitStr = "|";
    private int gap = 3;
    private String triggerStr = ">>";
    private PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
    private Map<EventType, Color> fgColorMap = new HashMap<EventType, Color>();
    {
        fgColorMap.put(EventType.suspended, ResManager.getColor("Suspend_EventAlertHyperlinkColor"));
        fgColorMap.put(EventType.CAS_GRAY, ResManager.getColor("CAS_POS_GRAY_EventAlertHyperlinkColor"));
        fgColorMap.put(EventType.POS_GRAY, ResManager.getColor("CAS_POS_GRAY_EventAlertHyperlinkColor"));
    }

    public void setColor() {
        fgColorMap.put(EventType.suspended, ResManager.getColor("Suspend_EventAlertHyperlinkColor"));
        fgColorMap.put(EventType.CAS_GRAY, ResManager.getColor("CAS_POS_GRAY_EventAlertHyperlinkColor"));
        fgColorMap.put(EventType.POS_GRAY, ResManager.getColor("CAS_POS_GRAY_EventAlertHyperlinkColor"));
    }
    
    private class Range {
        private int lower;
        private int upper;
    }

    private Range triggerRange = new Range();
    private Map<EventType, Range> eventRangeMap = new HashMap<EventType, Range>();
    private JPopupMenu popupMenu = new JPopupMenu();
    private double ratio = 1.0;
    private Color popupBgColor;
    private boolean isListnerAllAction;
    private boolean isApplyDefautOrder;

    public IQAdvanceEventLabel() {
        ordersMap.clear();
        setPopupBgColor(new Color(10, 50, 95));
        this.addMouseListener(new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {
                Point point = e.getPoint();
                boolean isFond = false;
                Iterator<EventType> iterator = eventRangeMap.keySet().iterator();
                while (iterator.hasNext()) {
                    EventType key = iterator.next();
                    Range range = eventRangeMap.get(key);
                    if (point.x >= range.lower && point.x <= range.upper) {
                        propertyChangeSupport.firePropertyChange(key.name(), null, key.getType());
                        isFond = true;
                        break;
                    }
                }
                if (!isFond) {
                    if (point.x >= triggerRange.lower && point.x <= triggerRange.upper) {
                    	// At this time, we set the height. 
                        popupMenu.show(IQAdvanceEventLabel.this, triggerRange.lower, getSize().height);
                    }
                }
            }
        });
        
        this.addMouseMotionListener(new MouseMotionListener() {

            public void mouseDragged(MouseEvent e) {
            }

            public void mouseMoved(MouseEvent e) {
                Point point = e.getPoint();
                boolean isFond = false;
                Iterator<EventType> iterator = eventRangeMap.keySet().iterator();
                while (iterator.hasNext()) {
                    EventType key = iterator.next();
                    Range range = eventRangeMap.get(key);
                    if (point.x >= range.lower && point.x <= range.upper) {
                        PropertyChangeListener[] listeners = propertyChangeSupport.getPropertyChangeListeners(key
                                .name());
                        if (listeners.length > 0) {
                            IQAdvanceEventLabel.this.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                        } else if (!isListnerAllAction) {
                            IQAdvanceEventLabel.this.setCursor(Cursor.getDefaultCursor());
                        }
                        if (toolTipsMap.get(key) != null) {
                            IQAdvanceEventLabel.this.setToolTipText(toolTipsMap.get(key).toString());
                        } else {
                            IQAdvanceEventLabel.this.setToolTipText(null);
                        }
                        isFond = true;
                        break;
                    } else {
                        IQAdvanceEventLabel.this.setToolTipText(null);
                    }
                }
                if (isListnerAllAction) {
                    IQAdvanceEventLabel.this.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else if (!isFond) {
                    IQAdvanceEventLabel.this.setCursor(Cursor.getDefaultCursor());
                }
            }
        });
    }

    public void setEventFgColor(EventType type, Color color) {
        this.fgColorMap.put(type, color);
    }

    public void clearData() {
        Iterator<EventType> iterator = ordersMap.keySet().iterator();
        while (iterator.hasNext()) {
            EventType key = iterator.next();
            Object value = ordersMap.get(key);
            if (value != null) {
                ordersMap.put(key, null);
            }
        }
        clearDataRange();
        toolTipsMap.clear();
        this.repaint();
        this.popupMenu.setVisible(false);
    }

    public void applyDefaultOrder() {
        this.addOrder(EventType.suspended).addOrder(EventType.VCM).addOrder(EventType.CAS)
        		.addOrder(EventType.POS_GRAY).addOrder(EventType.CAS_GRAY)
        		.addOrder(EventType.POS).addOrder(EventType.ETF)
                .addOrder(EventType.delisting).addOrder(EventType.riskAlert).addOrder(EventType.other)
                .addOrder(EventType.HK_A_COMMON).addOrder(EventType.HK_SZ).addOrder(EventType.AH)
                .addOrder(EventType.DTDC);
        isApplyDefautOrder = true;
    }

    private void clearDataRange() {
        Iterator<EventType> iterator = eventRangeMap.keySet().iterator();
        while (iterator.hasNext()) {
            EventType key = iterator.next();
            Range range = eventRangeMap.get(key);
            range.lower = 0;
            range.upper = 0;
        }
        triggerRange.lower = 0;
        triggerRange.upper = 0;
    }

    
    public void setText(String text) {
    }

    
    protected synchronized void paintComponent(Graphics g) {
        super.paintComponent(g);
        clearDataRange();
        int drawNum = computeDrawNum();
        int x = 0;
        int currNum = 0;
        int splitLenght = g.getFontMetrics().stringWidth(splitStr);
        int triggerLength = g.getFontMetrics().stringWidth(triggerStr);
        Iterator<EventType> iterator = ordersMap.keySet().iterator();
        boolean isAddToPopup = false;
        popupMenu.removeAll();
        int gap = (int) Math.ceil(this.gap * ratio);
        while (iterator.hasNext()) {
            EventType key = iterator.next();
            Object value = this.ordersMap.get(key);
            Range range = eventRangeMap.get(key);
            if (value != null) {
                if (isAddToPopup) {
                    addItemToPopup(value, key);
                    continue;
                }
                currNum++;
                if (value instanceof ImageIcon) {
                    ImageIcon icon = (ImageIcon) value;
                    int resizeWidth = (int) (icon.getIconWidth() * ratio);
                    if (currNum < drawNum) {
                        if (x + resizeWidth + splitLenght + 2 * gap > this.getSize().width - triggerLength) {
                            drawTrigger(g, x, currNum);
                            isAddToPopup = true;
                            triggerRange.lower = x - gap;
                            triggerRange.upper = x + triggerLength + 5;
                            addItemToPopup(value, key);
                        } else {
                            range.lower = x - gap;
                            drawIcon(g, x, icon, resizeWidth);
                            x = x + resizeWidth + gap;
                            range.upper = x;
                            drawSplitLine(g, x);
                            x = x + splitLenght + gap;
                        }
                    } else if (currNum == drawNum) {
                        if (x + resizeWidth > this.getSize().width) {
                            drawTrigger(g, x, currNum);
                            isAddToPopup = true;
                            triggerRange.lower = x - gap;
                            triggerRange.upper = x + triggerLength + 5;
                            addItemToPopup(value, key);
                        } else {
                            range.lower = x - gap;
                            drawIcon(g, x, icon, resizeWidth);
                            x = x + resizeWidth + gap;
                            range.upper = x;
                        }
                    }

                } else if (value instanceof String) {
                    String text = (String) value;
                    int textLength = g.getFontMetrics().stringWidth(text);
                    if (currNum < drawNum) {
                        if (x + textLength + splitLenght + gap * 2 > this.getSize().width - triggerLength) {
                            drawTrigger(g, x, currNum);
                            isAddToPopup = true;
                            triggerRange.lower = x - gap;
                            triggerRange.upper = x + triggerLength + 5;
                            addItemToPopup(value, key);
                        } else {
                            range.lower = x - gap;
                            drawText(g, x, text, key);
                            x = x + textLength + gap;
                            range.upper = x;
                            drawSplitLine(g, x);
                            x = x + splitLenght + gap;
                        }
                    } else if (currNum == drawNum) {
                        if (x + textLength > this.getSize().width) {
                            drawTrigger(g, x, currNum);
                            isAddToPopup = true;
                            triggerRange.lower = x - gap;
                            triggerRange.upper = x + triggerLength + 5;
                            addItemToPopup(value, key);
                        } else {
                            range.lower = x - gap;
                            drawText(g, x, text, key);
                            x = x + textLength + gap;
                            range.upper = x;
                        }
                    }
                }
            }
        }
        if (isAddToPopup) {
            popupMenu.setPopupSize((int) (150 * ratio), (int) (25 * popupMenu.getSubElements().length * ratio));
            popupMenu.setBorder(BorderFactory.createLineBorder(super.getForeground()));
            popupMenu.revalidate();
            popupMenu.repaint();
        }
    }

    private void addItemToPopup(Object value, final EventType eventType) {
        JMenuItem item = null;
        if (value instanceof ImageIcon) {
        	ImageIcon icon = (ImageIcon) value;
        	ResizableIcon resizableIcon =  new ResizableIcon(icon.getImage());
        	resizableIcon.setRatio(this.ratio);
        	// System.err.println("--In  addItemToPopup() this.ratio=" + this.ratio);
            item = new JMenuItem(resizableIcon);
        } else if (value instanceof String) {
            item = new JMenuItem(new TextWrapperIcon((String) value, eventType));
        }
        if (item != null) {
            item.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    propertyChangeSupport.firePropertyChange(eventType.name(), null, eventType.getType());
                }
            });
            item.addMouseMotionListener(new MouseMotionListener() {
                public void mouseMoved(MouseEvent e) {
                    JMenuItem item = ((JMenuItem) e.getSource());
                    IQAdvanceEventLabel.this.setToolTipText(null);
                    item.setToolTipText(toolTipsMap.get(eventType));
                    PropertyChangeListener[] listeners = propertyChangeSupport.getPropertyChangeListeners(eventType
                            .name());
                    if (listeners.length > 0) {
                        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    } else if (!isListnerAllAction) {
                        item.setCursor(Cursor.getDefaultCursor());
                    }
                }

                public void mouseDragged(MouseEvent e) {
                    // TODO Auto-generated method stub
                    
                }
            });
            item.setFont(super.getFont());
            item.setBackground(popupBgColor);
            item.setForeground(super.getForeground());
            item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            item.setBorder(BorderFactory.createEmptyBorder());
            popupMenu.add(item);
        }
    }

    // wrapper to icon, to fix the alignment of text and icon, jdk1.5 and more jdk1.5
    public class TextWrapperIcon implements Icon {

        private String text;
        private Graphics g;
        private EventType eventType;

        public TextWrapperIcon(String text, EventType eventType) {
            this.text = text;
            this.eventType = eventType;
        }

        public int getIconHeight() {
            if (g != null) {
//    			System.err.println("--TextWrapperIcon.getIconHeight()="
//    					+ g.getFontMetrics().getHeight());
//    			
                return g.getFontMetrics().getHeight();
            }
			

            return 0;
        }

        public int getIconWidth() {
            if (g != null) {

                return g.getFontMetrics().stringWidth(text);
            }
            return 0;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
        	
        	// System.err.println("---In TextWrapperIcon.paintIcon(), font =" +  g.getFont());
        	
            this.g = g;
            y = c.getSize().height / 2 + g.getFontMetrics().getAscent()
                    - (g.getFontMetrics().getAscent() + g.getFontMetrics().getDescent()) / 2;
            Color fgColor = fgColorMap.get(eventType);
            fgColor = fgColor == null ? IQAdvanceEventLabel.this.getForeground() : fgColor;
            g.setColor(fgColor);
            SwingUtil.drawString(g, text, x, y);
            g.dispose();
        }
    }

    public void setPopupBgColor(Color popupBgColor) {
        this.popupBgColor = popupBgColor;
        this.popupMenu.setBackground(popupBgColor);
    }

    private void drawText(Graphics g, int x, String text, EventType key) {
    	
    	// System.err.println("---In IQAdvanceEventLabel.drawText(), font =" +  g.getFont());
    	
        int y = this.getSize().height / 2 + g.getFontMetrics().getAscent()
                - (g.getFontMetrics().getAscent() + g.getFontMetrics().getDescent()) / 2;
        Color tempColor = g.getColor();
        Color fgColor = this.fgColorMap.get(key);
        fgColor = fgColor == null ? this.getForeground() : fgColor;
        g.setColor(fgColor);
        SwingUtil.drawString(g, text, x, y);
        g.setColor(tempColor);
    }

    private void drawTrigger(Graphics g, int x, int currNum) {
        int y = this.getSize().height / 2 + g.getFontMetrics().getAscent()
                - (g.getFontMetrics().getAscent() + g.getFontMetrics().getDescent()) / 2;
        SwingUtil.drawString(g, triggerStr, x, y);
    }

    private void drawSplitLine(Graphics g, int x) {
        int y = this.getSize().height / 2 + g.getFontMetrics().getAscent()
                - (g.getFontMetrics().getAscent() + g.getFontMetrics().getDescent()) / 2;
        SwingUtil.drawString(g, splitStr, x, y);
    }

    private void drawIcon(Graphics g, int x, ImageIcon icon, int resizeWidth) {
        int resizeHeight = (int) (icon.getIconHeight() * ratio);
        ImageIcon imageIcon = new ImageIcon();
        imageIcon.setImage(icon.getImage().getScaledInstance(resizeWidth, resizeHeight, Image.SCALE_SMOOTH));
        int y = (this.getSize().height - resizeHeight) / 2;
        g.drawImage(imageIcon.getImage(), x, y, this);
    }

    private int computeDrawNum() {
        int totalNum = 0;
        Iterator<EventType> iterator = ordersMap.keySet().iterator();
        while (iterator.hasNext()) {
            EventType key = iterator.next();
            Object value = this.ordersMap.get(key);
            if (value != null) {
                totalNum++;
            }
        }
        return totalNum;
    }

    
    public void setBaseFont(Font baseFont) {
        super.setBaseFont(baseFont);
        this.revalidate();
        this.repaint();
    }

    /**
     * order by field refresh value
     * 
     * @param field
     */
    public IQAdvanceEventLabel addOrder(EventType eventType) {
        if (isApplyDefautOrder) {
            ordersMap.clear();
            eventRangeMap.clear();
            isApplyDefautOrder = false;
        }
        ordersMap.put(eventType, null);
        eventRangeMap.put(eventType, new Range());
        return this;
    }

    public synchronized void refreshValue(EventType eventType, Object value) {
        if (ordersMap.containsKey(eventType)) {
        	if(value instanceof ImageIcon){
        		ImageIcon icon = (ImageIcon) value;
        		ordersMap.put(eventType, new ResizableIcon(icon.getImage()));
        	}else{
        		ordersMap.put(eventType, value);
        	}
            this.repaint();
        }
    }
	
    public synchronized void refreshValue_bak(EventType eventType, Object value) {
        if (ordersMap.containsKey(eventType)) {
            ordersMap.put(eventType, value);
            this.repaint();
        }
    }

    public void refreshToolTips(EventType eventType, String value) {
        this.toolTipsMap.put(eventType, value);
    }

    public void addEventListener(PropertyChangeListener listener, EventType... types) {
        for (EventType type : types) {
            this.propertyChangeSupport.addPropertyChangeListener(type.name(), listener);
        }
    }

    public void removeEventListener(PropertyChangeListener listener, EventType type) {
        this.propertyChangeSupport.removePropertyChangeListener(type.name(), listener);
    }

    public void addEventListener(PropertyChangeListener listener) {
        this.isListnerAllAction = true;
        this.propertyChangeSupport.addPropertyChangeListener(listener);
    }

    public void removeEventListener(PropertyChangeListener listener) {
        this.propertyChangeSupport.removePropertyChangeListener(listener);
    }

    public void setRatio(double ratio, double ratio2, double ratio3) {
        this.ratio = ratio;
    }

    public Object getEventValueByType(EventType eventType) {
        return ordersMap.get(eventType);
    }
}
