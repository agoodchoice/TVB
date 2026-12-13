package com.etnet.ui.chartquote;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.Component;
import java.awt.Container;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.KeyEvent;

import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.ui.ResManager;
import com.etnet.ui.inputable.action.NoneAction;
import com.etnet.ui.inputable.bean.HisStack;
import com.etnet.ui.singlequote.HeaderPanel;

public class ChartQuoteHeaderPanel extends HeaderPanel {
    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;

    public ChartQuoteHeaderPanel(ChartQuoteScreen chartQuoteScreen, boolean b) {
        super(chartQuoteScreen, b);
    }

    protected void createGUI() {
        super.createGUI();
        textField.addKeyListener(new java.awt.event.KeyAdapter() {

            public void keyPressed(KeyEvent e) {
                ignoredFourDirectionKeyAction(e);
                if (cdSearchJPanel.isVisible()) {
                    ignoredPageDowAndUpKeyAction(e);
                } else {
                    recoverPageDowAndUpKeyAction();
                }
            }

            public void keyReleased(KeyEvent e) {
                if (textCombobox.isPopupVisible()) {
                    ignoredFourDirectionKeyAction(e);
                }
                if (cdSearchJPanel.isVisible()) {
                    ignoredPageDowAndUpKeyAction(e);
                } else {
                    recoverPageDowAndUpKeyAction();
                }
                if (isNum(textField.getText()))
                    return;
                topContainer = getTopContainer(screen);
                if (topContainer == null) {
                    return;
                }
                initPinYinShowPanel();
                pinYinSearchKeyAction(e);
                if ("".equals(textField.getText())) {
                    setCodeSearchVisible(false);
                }
            }
        });
    }

    private void initPinYinShowPanel() {
        layeredPane = topContainer.getLayeredPane();
        Point p = ResManager.getRBPoint(topContainer, screen);
        if (layeredPane != null) {
            int x = (int) p.getX() - getWidth() + textField.getX() - 4;
            int y = (int) p.getY() + textField.getHeight() - 25;
            if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                cdSearchJPanel.setBounds(x, y, (int) (370 * ((TableLayout) getLayout()).ratio),
                                         (int) (IQClient.HEIGHT / 2.75D * ((TableLayout) getLayout()).ratio));
            } else {
                cdSearchJPanel.setBounds(x, y, (int) (370 * ((TableLayout) getLayout()).ratio),
                                         (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
            }

            cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
            cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
            layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);

        }
    }

    private void pinYinSearchKeyAction(KeyEvent e) {
        switch (e.getKeyCode()) {
        case KeyEvent.VK_ENTER:
        case KeyEvent.VK_ESCAPE:
            setCodeSearchVisible(false);
            textField.requestFocusInWindow();
            textField.setText("");
            break;
        case KeyEvent.VK_SPACE:
            break;
        case KeyEvent.VK_DOWN:
            cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true);
            cdSearchJPanel.getCurrSelectedTab().getCodeSearchTable().requestFocusInWindow();
            break;
        case KeyEvent.VK_UP:
            cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
            break;
        case KeyEvent.VK_PAGE_DOWN:
            cdSearchJPanel.getCurrSelectedTab().setCurrPage(0);
            break;
        case KeyEvent.VK_PAGE_UP:
            cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
            break;
        default:
            textCombobox.setPopupVisible(false);
            setCodeSearchVisible(true);
            break;
        }
    }

    public HisStack getHisStock() {
        return hisStack;
    }

    private static RootPaneContainer getTopContainer(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
            parent = parent.getParent();
        }
        return (RootPaneContainer) parent;
    }

    private void ignoredFourDirectionKeyAction(KeyEvent e) {
        switch (e.getKeyCode()) {
        case ScreenAction.KEY_UP:
        case ScreenAction.KEY_DOWN:
        case ScreenAction.KEY_LEFT:
        case ScreenAction.KEY_RIGHT: {
            KeyStroke down = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
            textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(down, "down");
            textCombobox.getActionMap().put("down", new NoneAction());

            KeyStroke up = KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0);
            textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(up, "up");
            textCombobox.getActionMap().put("up", new NoneAction());

            KeyStroke left = KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0);
            textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(left, "left");
            textCombobox.getActionMap().put("left", new NoneAction());

            KeyStroke right = KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0);
            textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(right, "right");
            textCombobox.getActionMap().put("right", new NoneAction());
            break;
        }
        default:
            break;
        }
    }

    private void ignoredPageDowAndUpKeyAction(KeyEvent e) {
        switch (e.getKeyCode()) {
        case KeyEvent.VK_PAGE_DOWN:
            KeyStroke pagedown = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0);
            textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(pagedown, "pagedown");
            textCombobox.getActionMap().put("pagedown", new NoneAction());
            break;
        case KeyEvent.VK_PAGE_UP:
            KeyStroke pageUp = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_UP, 0);
            textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(pageUp, "pageup");
            textCombobox.getActionMap().put("pageup", new NoneAction());
            break;
        }
    }

    public void recoverPageDowAndUpKeyAction() {
        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0);
        pageDownAction = textCombobox.getActionMap()
                .get(textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).get(ks));
        textCombobox.getActionMap().put("pagedown", pageDownAction);

        KeyStroke ks1 = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_UP, 0);
        pageUpAction = textCombobox.getActionMap()
                .get(textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).get(ks1));
        textCombobox.getActionMap().put("pageup", pageUpAction);
    }
}
