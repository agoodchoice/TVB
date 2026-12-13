package com.etnet.ui.mutiquote;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.SteppedComboBox;
import com.etnet.ui.mutiquote.temp.NewsScreenBuilder;

import info.clearthought.layout.TableLayout;

public class IQViewPortControlBar extends JPanel {
    private PluginScreen screen;
    private MutiQuoteScreen mutiQuoteScreen;
    private IQViewPort viewPort;

    private JButton lockButton;
    // private IQComboBox featureComboBox;
    private SteppedComboBox featureComboBox;

    private ImageIcon lockOnIcon;
    private ImageIcon lockOffIcon;
    private boolean isLocked = false;

    private String unlockTooltipText;
    private String lockTooltipText;

    private int viewType = IQViewPort.UNKONWN_VIEW_PORT;
    private List<String> featureNameList = new ArrayList<String>();
    private boolean isUserAction = false;

    public IQViewPortControlBar(MutiQuoteScreen mutiQuoteScreen, IQViewPort viewPort) {
        this.mutiQuoteScreen = mutiQuoteScreen;
        this.viewPort = viewPort;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private void setLockButtonStatus(boolean isLocked) {
        lockButton.setIcon(isLocked ? lockOnIcon : lockOffIcon);
        lockButton.setToolTipText(isLocked ? lockTooltipText : unlockTooltipText);
    }

    private void createGUI() {
        lockOnIcon = ResManager.getIcon(StaticConst.ICON_LOCK_ON);
        lockOffIcon = ResManager.getIcon(StaticConst.ICON_LOCK_OFF);
        lockButton = new JButton(lockOffIcon);

        lockButton.setFocusPainted(false);
        lockButton.setOpaque(false);
        lockButton.setBorderPainted(false);
        lockButton.setContentAreaFilled(false);

        lockButton.setToolTipText(unlockTooltipText);
        // lockButton.addMouseListener(new HandCursorLabelMouseListener()
        lockButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isLocked) {
                    isLocked = false;
                    setLockButtonStatus(isLocked);
                    screen.setLocked(isLocked);

                    mutiQuoteScreen.removeLockedScreen((PluginScreen) screen);
                    mutiQuoteScreen.changeLock(viewPort, isLocked);
                } else {
                    isLocked = true;
                    setLockButtonStatus(isLocked);
                    screen.setLocked(isLocked);

                    mutiQuoteScreen.addLockedScreen((PluginScreen) screen);
                    mutiQuoteScreen.changeLock(viewPort, isLocked);
                }
            }
        });

        // featureComboBox = new IQComboBox();

        featureComboBox = new SteppedComboBox() {
            {
                // setUI(new SteppedComboBoxUI()
                setUI(new ExSteppedComboBoxUI() {
                    public void installUI(JComponent c) {
                        super.installUI(c);
                        this.popup.getList().setBackground(Color.white);
                    }
                });
            }
            
            double imageRatio = 1.0;
//            public void setRatio(double ratio) {
//            	//super.setRatio(ratio);
//        		//this.ratio = ratio;
//            	double tempRatio = ratio;
//            	
////            	double xRatio = TableLayout.isMIQ()? TableLayout.miqXRatio:TableLayout.xRatio;
////            	double yRatio = TableLayout.isMIQ()? TableLayout.miqYRatio:TableLayout.yRatio;
////            	
////            	double ratio_prefer = xRatio; 
////            	if(yRatio > xRatio){
////            		ratio_prefer = yRatio;
////            	}
//            	
////            	if(tempRatio <= 1.5){
////            		tempRatio = 1.0;
////            	}else if(tempRatio < 2.0){
////            		tempRatio = 1.5;
////            	}else {
////            		tempRatio = 2.0;
////            	} 
////                if (tempRatio < 1.5) {
////                    tempRatio = 1.0;
////                } else if (tempRatio >=1.5 && tempRatio < 2.0) {
////                    tempRatio = 1.5;
////                } else {
////                    tempRatio = 2.0;
////                }
//            	
//            	//tempRatio = ratio_prefer;
//                tempRatio = IQController.embedIQRatio;
//
//            	// System.err.println("--- xRatio=" + xRatio  +"\t yRatio=" + yRatio +"\t tempRatio=" + tempRatio);
//            	if(tempRatio != this.imageRatio ){
//            		this.imageRatio = tempRatio;	
//            		setImage4FeatureComboBox(this.imageRatio);
//            	}
//        	}
            
            
            public Dimension getPreferredSize() {
//            	double xRatio = TableLayout.isMIQ()? TableLayout.miqXRatio:TableLayout.xRatio;
//            	double yRatio = TableLayout.isMIQ()? TableLayout.miqYRatio:TableLayout.yRatio;
//            	
//            	double ratio = xRatio; 
//            	if(yRatio > xRatio){
//            	    ratio = xRatio;
//            	}else{
//            	    ratio = yRatio;
//            	}
                double ratio = TableLayout.ratio;
//            	System.err.println("in IQViewPortControlBar,  at featureComboBox getPreferredSize(), ratio = "+ratio);
                int width = (int)(MutiQuoteScreen.CONTROLL_BAR_WIDTH_BASE * ratio);
//                System.err.println("in IQViewPortControlBar, at featureComboBox getPreferredSize(), width = "+width);

            	return new Dimension(width, width);
            }
            
        };
        featureComboBox.setResize(true);
        featureComboBox.setPopupWidth(80 + 20 + 30, 2);
        // featureComboBox.setPopupLeftAlign(true);

        // add
        // featureComboBox.setUI(new ExSteppedComboBoxUI());
        featureComboBox.setRenderer(new ComboBoxRenderer());

        featureComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    if (isUserAction) {
                        /*
                         * if (isLocked) { lockButton.setIcon(lockOffIcon);
                         * lockButton.setToolTipText(unlockTooltipText);
                         * mutiQuoteScreen.removeLockedScreen((PluginScreen) screen); isLocked = false;
                         * mutiQuoteScreen.changeLock(viewPort, isLocked); }
                         */
                        // System.out.println("IQViewPortControlBar's itemChanged Event!");
                        String featureName = ((JLabel) featureComboBox.getSelectedItem()).getText();
                        //System.out.println("feature name = " + featureName);
                        mutiQuoteScreen.changeFeature(viewPort, featureName);

                        if (screen instanceof com.etnet.newsscreen.mutinews.MutiNewsScreen) {
                            isLocked = false;
                            setLockButtonStatus(isLocked);
                            ((com.etnet.newsscreen.mutinews.MutiNewsScreen) screen).setLocked(isLocked);

                            String indexString = NewsScreenBuilder.mutiNewsMap
                                    .get(((com.etnet.newsscreen.mutinews.MutiNewsScreen) screen).getPosViewTarget());
                            // System.out.println("In IQViewPortControlBar's News indexString=" + indexString);

                            if (indexString == null || indexString.equals("")) {
                                // isLocked = false;
                                // setLockButtonStatus(isLocked);
                                // ((com.etnet.newsscreen.mutinews.MutiNewsScreen)screen).setLocked(isLocked);

                                NewsScreenBuilder
                                        .updateMutiFutMap(((com.etnet.newsscreen.mutinews.MutiNewsScreen) screen)
                                                .getPosViewTarget(), String
                                                .valueOf(((com.etnet.newsscreen.mutinews.MutiNewsScreen) screen)
                                                        .getState()));

                                // mutiQuoteScreen.changeFeature(viewPort, featureName);
                            }
                        }
                        // else {
                        // mutiQuoteScreen.changeFeature(viewPort, featureName);
                        // }
                        //featureComboBox.setRatio(1.0);
                    }
                }
            }
        });
        
        featureComboBox.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                int size = (int)(MutiQuoteScreen.CONTROLL_BAR_WIDTH_BASE * TableLayout.ratio);
                featureComboBox.setSize(new Dimension(size, size));
                
//                System.err.println("in IQViewPortControlBar, at coponentResize event, featureComboBox new width="+size);

            }
        });

        // setLayout(new TableLayout(new double[][] { { 0.3, TableLayout.FILL }, { TableLayout.FILL } }));
        // this.add(lockButton, "0, 0");
        // this.add(featureComboBox, "1, 0");
        // this.setOpaque(false);

        setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(featureComboBox, "0, 0");
        this.setOpaque(false);
    }

    public void setScreen(PluginScreen screen) {
        this.screen = screen;
    }

//    public void setImage4FeatureComboBox(double ratio){
//    
//    	List<Integer> featureIDList = ContentInfo.getViewTypeFeatureListMap().get(viewType);
//    	
//    	JLabel[]  featureItems = new JLabel[featureIDList.size()];
//    	
//    	// System.err.println("=======================================================");
//    	
//        for (int i = 0; i < featureIDList.size(); i++) {
//            featureNameList.add(ContentInfo.getFeatureIdNameMap().get(featureIDList.get(i)));
//
//            Icon icon= ContentInfo.getFeatureIcon(featureIDList.get(i));
//            
//            if ( icon instanceof ImageIcon){
//            	ImageIcon image = (ImageIcon)icon;
//            	
//            	ImageIcon newImage = new ImageIcon();
//            	// if(i==1)
//            	// System.err.println("Step 01------ ImageIcon.Size() ---" + image.getIconHeight());
//            	
//            	newImage.setImage(image.getImage()
//                        .getScaledInstance((int) (image.getIconWidth() * ratio),
//                                           (int) (image.getIconHeight() * ratio),
//                                           Image.SCALE_DEFAULT));
//            	// if(i==1)
//            	// System.err.println("Step 02------ ImageIcon.Size() ---" + newImage.getIconHeight());
//            	
//                JLabel lb = new JLabel();
//                lb.setIcon(newImage);
//                lb.setText(ContentInfo.getFeatureIdNameMap().get(featureIDList.get(i)));
//                lb.setIconTextGap(10);
//                featureItems[i] = lb;
//            }
//        }
//		featureComboBox.setModel(new DefaultComboBoxModel(featureItems));
//		
//		this.invalidate();
//		this.repaint();
//    }
    		
    public void setViewType(int viewType, Integer currFeatureID) {
        // if (this.viewType != viewType)
        {
            this.viewType = viewType;
            featureNameList.clear();
            List<Integer> featureIDList = ContentInfo.getViewTypeFeatureListMap().get(viewType);

            if ((featureIDList == null) || (featureIDList.size() <= 0)) {
                return;
            }

            JLabel[] featureItems = new JLabel[featureIDList.size()];
            for (int i = 0; i < featureIDList.size(); i++) {
                featureNameList.add(ContentInfo.getFeatureIdNameMap().get(featureIDList.get(i)));

                JLabel lb = new JLabel();
                lb.setIcon(ContentInfo.getFeatureIcon(featureIDList.get(i)));
                lb.setText(ContentInfo.getFeatureIdNameMap().get(featureIDList.get(i)));
                lb.setIconTextGap(10);
                featureItems[i] = lb;
            }
            // featureComboBox.setModel(new DefaultComboBoxModel(featureNameList.toArray()));
            // featureComboBox.setBaseFont(ResManager.getFont("TabTitleFont"));
            // String featureName = ContentInfo.getFeatureIdNameMap().get(currFeatureID);
            // isUserAction = false;
            // featureComboBox.setSelectedItem(featureName);
            // isUserAction = true;

            featureComboBox.setModel(new DefaultComboBoxModel(featureItems));
            
            // featureComboBox.setRatio(1.0);
            
            if (featureIDList.size() > featureComboBox.getMaximumRowCount()) {
                featureComboBox.setMaximumRowCount(featureItems.length);
            }
            featureComboBox.setBaseFont(ResManager.getFont("TabTitleFont"));

            isUserAction = false;
            String featureName = ContentInfo.getFeatureIdNameMap().get(currFeatureID);
            for (JLabel lb : featureItems) {
                if (featureName.equals(lb.getText())) {
                    featureComboBox.setSelectedItem(lb);
                }
            }
            isUserAction = true;
        }
    }

    public void setLock(boolean isLocked) {
        // if (this.isLocked != isLocked)
        {
            this.isLocked = isLocked;
            if (isLocked) {

                // if (screen instanceof com.etnet.newsscreen.mutinews.MutiNewsScreen) {
                // isLocked = false;
                // }

                setLockButtonStatus(isLocked);
                screen.setLocked(isLocked);

                mutiQuoteScreen.addLockedScreen((PluginScreen) screen);
            } else {
                setLockButtonStatus(isLocked);
                screen.setLocked(isLocked);
                mutiQuoteScreen.removeLockedScreen((PluginScreen) screen);
            }
        }
    }

    public void setLockIconOnly(boolean isLocked) {
        // if (this.isLocked != isLocked)
        {
            this.isLocked = isLocked;
            if (isLocked) {
                setLockButtonStatus(isLocked);
                // screen.setLocked(isLocked);
                mutiQuoteScreen.addLockedScreen((PluginScreen) screen);
            } else {
                setLockButtonStatus(isLocked);
                // screen.setLocked(isLocked);
                mutiQuoteScreen.removeLockedScreen((PluginScreen) screen);
            }
        }
    }

    public void setLockIconVisible(boolean isVisible) {
        lockButton.setVisible(isVisible);
    }

    public void setFeatureComboBoxVisible(boolean isVisible) {
        if (featureComboBox.isVisible() != isVisible) {
            featureComboBox.setVisible(isVisible);
        }
    }

    public JButton getLockButton() {
        return lockButton;
    }

    public JButton getUnLockButton() {
        setLockButtonStatus(isLocked);
        return lockButton;
    }

    public void setColor() {
        // featureComboBox.setForeground(ResManager.getColor("SplitFgColor"));
    }

    public void setFont() {
        featureComboBox.setFont(new Font("PMingLiU", Font.PLAIN, 16));
    }

    public void setText() {
        unlockTooltipText = ResManager.getText("MutiQuoteScreen.UnlockTooltip");
        lockTooltipText = ResManager.getText("MutiQuoteScreen.LockTooltip");
        setLockButtonStatus(isLocked);
    }

    /*****************************************************/
    private class ComboBoxRenderer extends JLabel implements ListCellRenderer {
        public ComboBoxRenderer() {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.LEFT);
            setVerticalAlignment(SwingConstants.CENTER);
        }

        public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
                boolean cellHasFocus) {
        	
        	if(value == null) return this;
        	
            if (isSelected) {
                setBackground(list.getSelectionBackground());
                setForeground(list.getSelectionForeground());
            } else {
                setBackground(list.getBackground());
                setForeground(list.getForeground());
            }
            // ImageIcon icon = (ImageIcon) value;
            // setIcon(icon);
            this.setText(((JLabel) value).getText());
            //this.setIcon(((JLabel) value).getIcon());
            ImageIcon iconImage =  (ImageIcon)((JLabel) value).getIcon();
            Image image = iconImage.getImage()
                    .getScaledInstance(Math.max((int) (iconImage.getIconWidth() * IQController.embedIQRatio), 1),
                            Math.max((int) (iconImage.getIconHeight() * IQController.embedIQRatio), 1),
                            Image.SCALE_DEFAULT);
            
            ImageIcon newImage = new ImageIcon(image);
            this.setIcon(newImage); 
            
            return this;
        }
    }
    /*****************************************************/
}
