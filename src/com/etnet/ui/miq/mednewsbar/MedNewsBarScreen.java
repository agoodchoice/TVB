package com.etnet.ui.miq.mednewsbar;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.RootPaneContainer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.NewsFilterInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.limitalarm.report.LimitAlarmReportScreen;
import com.etnet.ui.limitalarm.report.ReadedChangeListener;
import com.etnet.ui.mainwindowbar.envinfo.EnvInfoPanel;
import com.etnet.ui.mainwindowbar.envinfo.UpdatableClock;
import com.etnet.ui.miq.CoolButton;
import com.etnet.ui.miq.medalarm.MedAlarmReportPanel;
import com.etnet.ui.miq.mednewsbar.newsticker.MedNewsCombobox;

public class MedNewsBarScreen extends Screen {
    public MedNewsBarScreen() {
        createGUI();
        moreInit();
        setColor();
        setFont();
        setText();
    }

    final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");

    private void moreInit() {
        UpdatableClock.ClockTimeListener listner = new UpdatableClock.ClockTimeListener() {

            public void clockTimeChanged() {
                EnvInfoPanel.getClock();
                clockLabel.setText(timeFormat.format(UpdatableClock.getClockDateTime()));
            }
        };
        EnvInfoPanel.getClock().addClockTimeListener(listner);
        alarmLightLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (MedAlarmReportPanel.getInstance().isShowing()) {
                    hideAlarmReport();
                } else {
                    showAlarmReport();
                }
            }
        });
        ReadedChangeListener readedChangeListener = new ReadedChangeListener() {
            public void readed_changed(boolean hasUnread) {
                if (hasUnread && alarmLightLabel.getIcon() != alarmOnIcon) {
                    alarmLightLabel.setIcon(alarmOnIcon);
                    alarmLightLabel.repaint();
                    return;
                }
                if (!hasUnread && alarmLightLabel.getIcon() != alarmOffIcon) {
                    alarmLightLabel.setIcon(alarmOffIcon);
                    alarmLightLabel.repaint();
                    return;
                }
            }

        };
        LimitAlarmReportScreen.getInstance().getDataAccess().addReadedChangeListener(readedChangeListener);
        if (LimitAlarmReportScreen.getInstance().getDataAccess().hasUnread()) {
            alarmLightLabel.setIcon(alarmOnIcon);
        }
    }

    IQLabel swapLabel;
    IQLabel companyLogoLabel;
    IQLabel clockLabel = new IQLabel("");
    ImageIcon alarmOnIcon = new ImageIcon(this.getClass().getClassLoader().getResource("resource/images/miq_LA_on.gif"));
    ImageIcon alarmOffIcon = new ImageIcon(this.getClass().getClassLoader()
            .getResource("resource/images/miq_LA_off.gif"));
    IQLabel alarmLightLabel = new IQLabel(alarmOffIcon);
    NewsFilterInfo info = new NewsFilterInfo();
    private IQComboBox newsComboBox;

    public static int medNewsType = -1;

    public void changeLanguage(int language) {
        if (language == ResManager.ENG ^ medNewsType == ResManager.ENG) {
            if (info != null) {
                inactive();
            }
            active("");
        }
    }

    @Override
    public void active(String code) {
        medNewsType = ResManager.getLanguage();
        info.setTarget(NewsStorage.TARGET_TOPIC);
        switch (medNewsType) {
        case ResManager.ENG:
            info.setKeyword(NewsStorage.EN_ETNET_NEWS);
            break;
        default:
            info.setKeyword(NewsStorage.MED_ETNETCH_RUMOURS);
            break;
        }
        this.getCommandController().addNewsData(info, this);
    }

    public void inactive() {
        this.getCommandController().removeNewsData(info, this);
        ((MedNewsCombobox) newsComboBox).clearData();
    }

    public void createGUI() {
        swapLabel = new IQLabel(new ImageIcon(this.getClass().getClassLoader()
                .getResource("resource/images/miq/swap.gif")));
        companyLogoLabel = new IQLabel(new ImageIcon(this.getClass().getClassLoader()
                .getResource("resource/images/miq/MIQ_Comp_Info.gif")));
        if (IQClient.getInstance().needPopFIQ()) {
            swapLabel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    TableLayout.setMIQ(false);
                    Container c = IQClient.getInstance().getContentPane();
                    c.remove(IQController.getInstance().getMediumWindow());
                    c.add(createMIQCluePanel(), "0, 0");
                    ((JComponent) c).revalidate();
                    c.repaint();
                    // IQClient.getInstance().getIqController().openFullWindow();
                    hideAlarmReport();
                    IQController.getInstance().switchIQMode(IQClient.FIQ_MODE);
                }
            });
        } else {
            swapLabel.setEnabled(false);
        }

        newsComboBox = new MedNewsCombobox(this);

        final double BW = 598d;
        this.setLayout(new TableLayout(new double[][] { { 1, 460 / BW, 65 / BW, 20 / BW, 25 / BW, TableLayout.FILL },
                { 1, TableLayout.FILL, 1 } }));
        this.add(newsComboBox, "1, 1");
        this.add(companyLogoLabel, "2, 1");
        this.add(alarmLightLabel, "3, 1");
        this.add(swapLabel, "4, 1");
        this.add(clockLabel, "5, 1");
        this.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.gray));
    }

    // only for temp test
    private CoolButton coolButton;
    private IQLabel tipLabel;

    private JPanel createMIQCluePanel() {
        coolButton = new CoolButton(ResManager.getText("MiqWindowSwitchBtnTip"));
        tipLabel = new IQLabel(ResManager.getText("MiqWindowStateTipMsg"));
        tipLabel.setHorizontalAlignment(SwingConstants.CENTER);
        coolButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                IQController.getInstance().switchIQMode(IQClient.MIQ_MODE);
            }
        });

        JPanel p = new JPanel();
        p.setLayout(new TableLayout(new double[][] { { TableLayout.FILL, 305 / 600d, TableLayout.FILL },
                { TableLayout.FILL, 25, 25, 50, TableLayout.FILL } }));
        p.add(tipLabel, "1, 1");
        p.add(coolButton, "1, 3");
        return p;
    }

    final int reportPaneW = 360;
    final int reportPaneH = 160;

    protected void showAlarmReport() {
        if (getLayeredPane() == null) {
            return;
        }
        MedAlarmReportPanel reportPanel = MedAlarmReportPanel.getInstance();
        Rectangle thisBounds = this.getBounds();
        int x = thisBounds.x + thisBounds.width - reportPaneW;
        int y = thisBounds.y - reportPaneH;
        reportPanel.setBounds(x, y, reportPaneW, reportPaneH);
        getLayeredPane().add(reportPanel, JLayeredPane.POPUP_LAYER, 0);
        reportPanel.setActive(true);
    }

    protected void hideAlarmReport() {
        MedAlarmReportPanel.getInstance().hideThis();
    }

    private JLayeredPane layeredPane;

    protected JLayeredPane getLayeredPane() {
        if (layeredPane == null) {
            Container parent = this.getParent();
            while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
                parent = parent.getParent();
            }
            if (parent == null) {
                return null;
            }
            layeredPane = ((RootPaneContainer) parent).getLayeredPane();
        }
        return layeredPane;
    }

    public void update(final DataStruct dataStruct) {
         SwingUtilities.invokeLater(new Runnable() {
	         public void run() {
	        	 ((MedNewsCombobox) newsComboBox).update(dataStruct);
	         }
         });
    }

    public void setColor() {
        // this.setBackground(Color.WHITE);
        this.setBackground(new Color(230, 229, 215));
        MedAlarmReportPanel.getInstance().setColor();
    }

    public void setFont() {
        clockLabel.setBaseFont(new Font("Arial", Font.PLAIN, 11));
        MedAlarmReportPanel.getInstance().setFont();
        ((MedNewsCombobox) newsComboBox).setFont();
    }

    public void setText() {
        companyLogoLabel.setToolTipText(ResManager.getText("Miq.PowerCompanyTip"));
        MedAlarmReportPanel.getInstance().setText();
        if (tipLabel != null) {
            tipLabel.setText(ResManager.getText("MiqWindowStateTipMsg"));
        }
        if (coolButton != null) {
            coolButton.setText(ResManager.getText("MiqWindowSwitchBtnTip"));
        }
        if (!IQClient.getInstance().needPopFIQ()) {
            swapLabel.setToolTipText(ResManager.getText("Miq.NoRightAccessToolTip"));
        } else {
            swapLabel.setToolTipText(ResManager.getText("Miq.swapTip"));
        }
        alarmLightLabel.setToolTipText(ResManager.getText("Miq.limitAlarmMenuTip"));
    }
}
