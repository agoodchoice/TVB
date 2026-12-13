package com.etnet.ui.menubar;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.MalformedURLException;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.HTMLEditorKit.ParserCallback;
import javax.swing.text.html.parser.ParserDelegator;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.IEInfoStruct;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.WebFunctionView;
import com.etnet.ui.componets.ImagePanel;
import com.etnet.ui.componets.ScalePanel;

public class IQMenuBar extends ImagePanel {
    private CommonMenuPanel commonMenuPanel;
    private static JLabel logADLabel;
    private static String linkToADWebit;
    private ToolMenuPanel toolMenuPanel;
    private static final double BGIMAGEBW = 139d;
    private static final double BGIMAGEBH = 896d;
    private static final double BW = 100d;
    private static final double BH = 645d;
    private ImageIcon bgImage = ResManager.getIcon(StaticConst.ICON_MENU_BAR);

    public IQMenuBar() {
        this.setIcon(bgImage);
        this.setBaseSize((int) IQMenuBar.BGIMAGEBW, (int) IQMenuBar.BGIMAGEBH);

        commonMenuPanel = new CommonMenuPanel();
        toolMenuPanel = new ToolMenuPanel();

//        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
//                { 10 / BH, 480 / BH, 25 / BH, TableLayout.FILL } }));
        
        if (AccessRightController.getInstance().isChartGenie()) {
            this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
                    { 10 / BH, 505 / BH, 25 / BH, TableLayout.FILL } })); // 480+25 for ChartGenie
        } else {
            this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
                    { 10 / BH, 480 / BH, 25 / BH, TableLayout.FILL } }));
        }
        
        this.add(commonMenuPanel, "0, 1");
        // if (!IQClient.disclaimerMenu) {
        if (!IQClient.disclaimerMenu) {
            // if (!Parameters.disableLogout) {
            this.add(toolMenuPanel, "0, 2");
            // }
        }
        this.add(this.createLogoPanel(), "0, 3");
    }

    private JPanel createLogoPanel() {
        JLabel logoLabel = new JLabel("");
        logoLabel.setToolTipText(IQClient.APP_VERSION);
        double w = 100D;
        double h = 140D;
        JPanel logoPanel = new JPanel(new TableLayout(new double[][] { { 5 / w, TableLayout.FILL, 5 / w },
                { 57 / h, TableLayout.FILL, 5 / h } }));

        logoPanel.setOpaque(false);
        if (Parameters.isAD) {
            createAdLogoPanel();
            logoPanel.add(logADLabel, "1,0");
        }
        logoPanel.add(logoLabel, "1, 1");
        return logoPanel;
    }

    private void createAdLogoPanel() {
        logADLabel = new JLabel() {
            public void paintComponent(Graphics g) {
                ImageIcon icon = (ImageIcon) this.getIcon();
                if (icon == null) {
                    return;
                }
                g.drawImage(((ImageIcon) getIcon()).getImage(), 0, 3, this.getSize().width - 3,
                            this.getSize().height - 10, this);
            }
        };
        IEInfoStruct struct = StaticDataController.getIEInfoStruct(StaticConst.URL_AD_LOGO);
        String url = null;
        if (struct != null) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                url = struct.getEn_Url();
            } else if (ResManager.getLanguage() == ResManager.SC) {
                url = struct.getSc_Url();
            } else {
                url = struct.getTc_Url();
            }
        }
        if (url == null || url.equals("")) {
            url = Parameters.adLogoUrl;
        }
        analyseAttributeFromHTML(url);
        MouseListener listener = new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                try {
                	if(linkToADWebit != null && linkToADWebit.length() > 0) {
                		WebFunctionView.openBrowserWindow(IQClient.getInstance(), linkToADWebit, "common", 823, 580);
                	}
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            public void mouseEntered(MouseEvent e) {
                JLabel lab = (JLabel) e.getSource();
                lab.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                JLabel lab = (JLabel) e.getSource();
                lab.setCursor(null);
            }
        };
        logADLabel.addMouseListener(listener);
    }

    public void setColor() {
        commonMenuPanel.setColor();
        toolMenuPanel.setColor();
        this.setBackground(ResManager.getColor("IQMenuBar.MenuBgColor"));
        this.setIcon();
    }

    private void setIcon() {
        bgImage = ResManager.getIcon(StaticConst.ICON_MENU_BAR);
        this.setIcon(bgImage);
    }

    public void setFont() {
        commonMenuPanel.setFont();
        toolMenuPanel.setFont();
    }

    public void setText() {
        commonMenuPanel.setText();
        toolMenuPanel.setText();
    }

    public static void main(String[] args) {
        JPanel indexBar = new JPanel();
        JPanel newsBar = new JPanel();
        JPanel menuBar = new IQMenuBar();
        JPanel contentArea = new JPanel();
        CardLayout cardLayout = new CardLayout();
        contentArea.setLayout(cardLayout);

        indexBar.setBackground(Color.BLACK);
        newsBar.setBackground(Color.BLUE);
        contentArea.setBackground(Color.WHITE);
        menuBar.setBackground(new Color(50, 100, 150));

        ScalePanel sp = new ScalePanel();
        double[][] layoutSize = { { 100D / 990, 1, TableLayoutConstants.FILL },
                { 46D / 690, 1, TableLayoutConstants.FILL, 55D / 690 } };
        sp.setLayout(new TableLayout(layoutSize));
        sp.add(indexBar, "0, 0, 2, 0");
        sp.add(menuBar, "0, 2, 0, 3");
        sp.add(contentArea, "2, 2");
        sp.add(newsBar, "2, 3");

        JFrame frame = new JFrame("IQMenuBar Test");
        frame.setSize(0, 0);
        frame.setVisible(true);

        int w = frame.getInsets().left + frame.getInsets().right;
        int h = frame.getInsets().top + frame.getInsets().bottom;

        IQClient.H_INSET_WIDTH = w;
        IQClient.V_INSET_HEIGHT = h;

        int width = IQClient.WIDTH + w;
        int height = IQClient.HEIGHT + h;

        frame.setVisible(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(width, height);
        frame.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        frame.add(sp, "0, 0");
        frame.setVisible(true);
    }

    public void setHighlightMenu(Integer functionViewID) {
        commonMenuPanel.setHighlightMenu(functionViewID);
    }

    public void analyseAttributeFromHTML(final String url) {
        new Thread(new Runnable() {
            public void run() {
                String html = readHTMLFromServer(url);
                Parser.startParse(html);

            }
        }).start();

    }

    public synchronized String readHTMLFromServer(final String url) {

        String strRecieveLine = "";
        String strRecieveTotal = "";
        InputStream in = null;
        InputStreamReader isr = null;
        try {
            URL netUrl = new URL(url);

            in = netUrl.openStream();
            isr = new InputStreamReader(in, "UTF-8");
            BufferedReader buf = new BufferedReader(isr);
            while ((strRecieveLine = buf.readLine()) != null) {
                strRecieveTotal = strRecieveTotal + strRecieveLine;
            }
            in.close();

        } catch (MalformedURLException e2) {
            System.err.println("AD's logo URL is Malformed error.");
        } catch (IOException e) {
            System.err.println("Fail to read AD's logo URL.");
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        }

        return strRecieveTotal;
    }

    public CommonMenuPanel getCommonMenuPanel() {
        return commonMenuPanel;
    }

    public static class Parser extends ParserCallback {
        private Parser() {
        }

        public void handleStartTag(HTML.Tag tag, MutableAttributeSet attributeSet, int pos) {
            if ((tag == HTML.Tag.A)) {
                linkToADWebit = (String) attributeSet.getAttribute(HTML.Attribute.HREF);
            }

        }

        public void handleSimpleTag(HTML.Tag t, MutableAttributeSet a, int pos) {
            if ((t == HTML.Tag.IMG)) {
                String logoUrl = (String) a.getAttribute(HTML.Attribute.SRC);
                try {
                    ImageIcon adLogoIcon = new ImageIcon(new URL(logoUrl));
                    logADLabel.setIcon(adLogoIcon);
                } catch (MalformedURLException e) {
                    System.err.println("AD's logo URL is Malformed error.");
                }
            }

        }

        public static void startParse(String sHtml) {
            try {
                ParserDelegator ps = new ParserDelegator();
                HTMLEditorKit.ParserCallback parser = new Parser();
                ps.parse(new StringReader(sHtml), parser, true);
            } catch (Exception e) {
                System.err.println("Fail to parse AD logo's html content.");
            }
        }
    }
}
