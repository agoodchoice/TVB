package com.etnet.newsscreen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Observer;
import java.util.Scanner;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.mainwindowbar.envinfo.UpdatableClock;

/**
 * <p>
 * Title: Swing日历
 * </p>
 * <p>
 * Description: 操作日期
 * </p>
 * 
 * @author duxu2004
 * @version 1.0.1
 */

public class Calender extends JDialog {

    private boolean isStart = false;
    private boolean isShown = false;
    public static String TODAY = "";
    public static String TODAYOFLASTYEAR = "";
    // public static String LASTMONTH = "";

    SearchBarPanel parent;
    // 动态表示年月日
    private int year = 0;
    private int month = 0;
    private int day = 0;
    private String date;
    private JPanel calender = new JPanel();
    private JPanel centerMain = new JPanel();
    double autoResizeRatio = IQController.monitorRatio;
    // 主面板

    private JPanel Main = new JPanel();
    // 日面板

    private JPanel jPanelDay = new JPanel();
    // // 月面板

    // private JPanel jPanelMonth = new JPanel();
    // 年的输入位置
    private JLabel YearMonth = new JLabel();
    // 月的输入位置
    // private JTextField Month = new JTextField();
    // 减少月份
    private JButton MonthDown = new JButton();
    // 增加月份
    private JButton MonthUp = new JButton();

    private JLabel downLabel = new JLabel();
    private JLabel upLabel = new JLabel();
    // private JPanel jPanelButton = new JPanel();
    // // 减少年份
    // private JButton YearDown = new JButton();
    // // 增加年份
    // private JButton YearUp = new JButton();
    // // 显示日期的位置

    // private JLabel Out = new JLabel();
    // 中国时区，以后可以从这里扩展可以设置时区的功能

    // private Locale l = Locale.CHINESE;
    // 主日历

    private GregorianCalendar cal = new GregorianCalendar(IQClient.timeZone_GMT8);
    // 星期面板
    private JPanel weekPanel = new JPanel();
    // 天按钮组
    // private JToggleButton[] days = new JToggleButton[42];
    private UnderLineLabel[] days = new UnderLineLabel[42];
    // 天面板

    private JPanel Days = new JPanel();
    // 标示
    private JLabel jLabel1 = new JLabel();
    private JLabel jLabel2 = new JLabel();
    private JLabel jLabel3 = new JLabel();
    private JLabel jLabel4 = new JLabel();
    private JLabel jLabel5 = new JLabel();
    private JLabel jLabel6 = new JLabel();
    private JLabel jLabel7 = new JLabel();
    // 当前选择的天数按钮

    private JToggleButton cur = null;
    // 月份天数数组，用来取得当月有多少天

    // 1 2 3 4 5 6 7 8 9 10 11 12
    private int[] mm = { 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31 };
    private SimpleDateFormat dateFomat = new SimpleDateFormat("dd/MM/yyyy");

    private Observer actionListener;

    // 空日期构造函数

    public Calender(SearchBarPanel parent, boolean isStart) {
        // super(parent.parent.newsFrame, "", true);
        this.parent = parent;
        this.isStart = isStart;
        Long longTime = UpdatableClock.getTime();
        Date date = new Date(longTime);
        int year = date.getYear();
        int month = date.getMonth();
        int day = date.getDate();
        cal.setTime(date);
        // cal.set(year, month, day);
        try {
            jbInit();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    // 带日期设置的构造函数

    public Calender(int year, int month, int day) {
        cal.set(year, month, day);
        try {
            jbInit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 带日历输入的构造函数

    public Calender(GregorianCalendar calendar) {
        cal = calendar;
        try {
            jbInit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 带日期输入的构造函数

    public Calender(Date date) {
        cal.setTime(date);
        try {
            jbInit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 初始化组件

    private void jbInit() throws Exception {
        iniCalender();
        dateFomat.setLenient(false);
        // this.setResizable(false);
        centerMain.setLayout(new BorderLayout());
        // this.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
        calender.setLayout(new FlowLayout(FlowLayout.CENTER, 22, 0));
        // calender.setBorder(new LineBorder(Color.BLACK, 1));
        calender.setMaximumSize(new Dimension(200,200));
        calender.setMinimumSize(new Dimension(200,200));
        calender.setPreferredSize(new Dimension(200,200));
        centerMain.setPreferredSize(new Dimension((int)(175*autoResizeRatio), (int)(178*autoResizeRatio)));
        calender.add(centerMain);
        calender.setFocusable(true);
        Main.setLayout(new BorderLayout());
        Main.setBorder(null);
        //
        // Out.setBackground(Color.lightGray);
        // Out.setHorizontalAlignment(SwingConstants.CENTER);
        // Out.setMaximumSize(new Dimension(100, 19));
        // Out.setMinimumSize(new Dimension(100, 19));
        // Out.setPreferredSize(new Dimension(100, 19));

        // jLabel1.setForeground(Color.red);
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setHorizontalTextPosition(SwingConstants.CENTER);

        // jLabel2.setForeground(Color.blue);
        jLabel2.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel2.setHorizontalTextPosition(SwingConstants.CENTER);

        jLabel3.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel3.setHorizontalTextPosition(SwingConstants.CENTER);

        jLabel4.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel4.setHorizontalTextPosition(SwingConstants.CENTER);

        jLabel5.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel5.setHorizontalTextPosition(SwingConstants.CENTER);

        jLabel6.setBorder(null);
        jLabel6.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel6.setHorizontalTextPosition(SwingConstants.CENTER);

        // jLabel7.setBackground(Color.lightGray);
        // jLabel7.setForeground(Color.black);
        jLabel7.setBorder(null);
        jLabel7.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel7.setHorizontalTextPosition(SwingConstants.CENTER);

        // weekPanel.setBorder(BorderFactory.createEtchedBorder());
        weekPanel.setLayout(new GridLayout(1, 7));
        jLabel1.setOpaque(false);
        jLabel7.setOpaque(false);
        jLabel6.setOpaque(false);
        jLabel5.setOpaque(false);
        jLabel4.setOpaque(false);
        jLabel3.setOpaque(false);
        jLabel2.setOpaque(false);
        weekPanel.add(jLabel1, null);
        weekPanel.add(jLabel7, null);
        weekPanel.add(jLabel6, null);
        weekPanel.add(jLabel5, null);
        weekPanel.add(jLabel4, null);
        weekPanel.add(jLabel3, null);
        weekPanel.add(jLabel2, null);

        MonthUp.setAlignmentX((float) 0.0);
        MonthUp.setActionMap(null);

        // jPanelMonth.setBackground(SystemColor.info);
        // jPanelMonth.setLayout(new BorderLayout());
        // jPanelMonth.setBorder(BorderFactory.createEtchedBorder());

        // Month.setBorder(null);
        // Month.setHorizontalAlignment(SwingConstants.CENTER);
        // Month.addMouseListener(new java.awt.event.MouseAdapter() {
        // public void mouseClicked(MouseEvent e) {
        // Month_mouseClicked(e);
        // }
        // });
        // Month.addKeyListener(new java.awt.event.KeyAdapter() {
        // public void keyPressed(KeyEvent e) {
        // Month_keyPressed(e);
        // }
        // });

        // jPanelButton.setLayout(null);
        // jPanelButton.setBorder(null);
        // jPanelButton.addComponentListener(new java.awt.event.ComponentAdapter() {
        // public void componentResized(java.awt.event.ComponentEvent evt) {
        // jPanelButtonComponentResized(evt);
        // }
        // });

        YearMonth.setMaximumSize(new Dimension((int)(80*autoResizeRatio), (int)(25*autoResizeRatio)));
        YearMonth.setMinimumSize(new Dimension((int)(80*autoResizeRatio), (int)(25*autoResizeRatio)));
        YearMonth.setPreferredSize(new Dimension((int)(80*autoResizeRatio), (int)(25*autoResizeRatio)));
        YearMonth.setHorizontalAlignment(SwingConstants.CENTER);
        YearMonth.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                Year_mouseClicked(e);
            }
        });
        YearMonth.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                Year_keyPressed(e);
            }
        });

        jPanelDay.setLayout(new BorderLayout());

        Days.setLayout(new GridLayout(6, 7));

        for (int i = 0; i < 42; i++) {
            days[i] = new UnderLineLabel();
            days[i].setBorder(null);
            days[i].setOpaque(false);
            days[i].setHorizontalAlignment(SwingConstants.CENTER);
            // days[i].setSize(l,l);
            days[i].addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    day = Integer.parseInt(((UnderLineLabel) e.getSource()).getText());
                    showDate();
                    showDays();
                    if (parent != null) {
                        parent.setDate(isStart, date);
                    }
                    if (actionListener != null) {
                        actionListener.update(null, date);
                    }
                    inactive();
                }
            });
            Days.add(days[i]);
            days[i].setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
            
        }

        centerMain.add(Main, BorderLayout.NORTH);
        centerMain.add(jPanelDay, BorderLayout.CENTER);
        // this.add(jPanelMonth, BorderLayout.SOUTH);

        Main.setLayout(null);
        Main.setPreferredSize(new Dimension(140, 25));
        Main.add(YearMonth);
        Main.add(downLabel);
        Main.add(upLabel);
        
        
//        downLabel.setBounds(22,0,30,25);
//        upLabel.setBounds(132,0,30,25);
//        YearMonth.setBounds(52,0,80,25);
        downLabel.setBounds((int)(22*autoResizeRatio), (int)(-5*autoResizeRatio), (int)(30*autoResizeRatio), (int)(25*autoResizeRatio));
        upLabel.setBounds((int)(132*autoResizeRatio), (int)(-5*autoResizeRatio), (int)(30*autoResizeRatio), (int)(25*autoResizeRatio));
        YearMonth.setBounds((int)(52*autoResizeRatio), (int)(-5*autoResizeRatio), (int)(80*autoResizeRatio), (int)(25*autoResizeRatio));

        downLabel.setText("< \u4e00");
        upLabel.setText("\u4e00 >");
        downLabel.addMouseListener(new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {
                MonthDown_actionPerformed(e);
            }

        });

        upLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                MonthUp_actionPerformed(e);
            }

        });

        jPanelDay.add(weekPanel, BorderLayout.NORTH);
        jPanelDay.add(Days, BorderLayout.CENTER);

        showMonth();
        // showYear();
        showDate();
        showDays();
        this.setContentPane(calender);
        this.pack();
        this.setResizable(false);
        this.setVisible(false);
        this.setColor();
        this.setText();
        this.setFont();
        this.addWindowListener(new WindowListener() {

            public void windowActivated(WindowEvent e) {
            }

            public void windowClosed(WindowEvent e) {
            }

            public void windowClosing(WindowEvent e) {
            }

            public void windowDeactivated(WindowEvent e) {
                Calender.this.setVisible(false);
            }

            public void windowDeiconified(WindowEvent e) {
            }

            public void windowIconified(WindowEvent e) {
            }

            public void windowOpened(WindowEvent e) {
            }

        });
    }

    public void addActionListener(Observer actionListener) {
        this.actionListener = actionListener;
    }

    // 测试用

    public static void main(String[] args) {
        Pattern p = Pattern.compile("[0-9]{2}/[0-9]{2}/[0-9]{4}");
        Scanner scanner = new Scanner(System.in);
        String string = null;
        while (!(string = scanner.next()).endsWith("end")) {

            Matcher matcher = p.matcher(string);
            boolean match = matcher.matches();
            System.out.println(match);
        }
    }

    // // 增加年份
    // void YearUp_actionPerformed(ActionEvent e) {
    // year++;
    // showYear();
    // showDate();
    // showDays();
    // }

    // // 减少年份
    // void YearDown_actionPerformed(MouseEvent e) {
    // year--;
    // showYear();
    // showDate();
    // showDays();
    // }

    // 减少月份
    void MonthDown_actionPerformed(MouseEvent e) {
        month--;
        if (month < 0) {
            month = 11;
            year--;
            // showYear();
        }
        showMonth();
        showDate();
        showDays();
    }

    // 增加月份
    void MonthUp_actionPerformed(MouseEvent e) {
        month++;
        if (month == 12) {
            month = 0;
            year++;
            // showYear();
        }
        showMonth();
        showDate();
        showDays();
    }

    public void active(String date) {
        Pattern p = Pattern.compile("[0-9]{2}/[0-9]{2}/[0-9]{4}");
        Matcher matcher = p.matcher(date);
        boolean match = matcher.matches();
        if (!match) {
            date = dateFomat.format(new Date());
        }else{
            try {
                dateFomat.parse(date);
            } catch (ParseException e) {
                date = dateFomat.format(new Date());
            }
        }
        String day = date.substring(0, 2);
        String month = date.substring(3, 5);
        String year = date.substring(6);
        int yearInt = Integer.parseInt(year);
        int monthInt = Integer.parseInt(month);
        int dayInt = Integer.parseInt(day);
        this.setYear(yearInt);
        this.setMonth(monthInt - 1);
        this.setDay(dayInt);
        this.setVisible(true);
        repaint();
    }

    public void inactive() {
        this.setVisible(false);
    }

    int toYear;
    int toMonth;
    int toDay;
    int maxDay;

    // 初始化年月日
    void iniCalender() {
        year = cal.get(Calendar.YEAR);
        month = cal.get(Calendar.MONTH);
        day = cal.get(Calendar.DAY_OF_MONTH);
        // year = 2010;
        // month = 8;
        // day = 31;
        toYear = year;
        toMonth = month;
        toDay = day;
        TODAY = orgDate(year, month, day);
        TODAYOFLASTYEAR = orgDate(year - 1, month, day);
    }

    // 刷新月份
    void showMonth() {
        // YearMonth.setText(Integer.toString(year) + "年" + Integer.toString(month + 1) + "月");
        YearMonth.setText(Integer.toString(month + 1) + "/" + Integer.toString(year));
    }

    // 刷新年份
    // void showYear() {
    // YearMonth.setText(Integer.toString(year) + "年" + Integer.toString(month) + "月");
    // }

    // 刷新日期
    void showDate() {
        date = orgDate(year, month, day);
    }

    String orgDate(int year, int month, int day) {
        String s = "";
        DecimalFormat format = new DecimalFormat("00");
        String m = format.format(month + 1);
        String d = format.format(day);
        // s = Integer.toString(year) + m + d;
        if (m != null && !m.trim().equals("")) {
            s = d + "/" + m + "/" + Integer.toString(year);
        }
        return s;
    }

    // 重画天数选择面板
    void showDays() {
        cal.set(year, month, day);
        GregorianCalendar firstCalendar = new GregorianCalendar(year, month, 1);
        int firstDayOfWeek = firstCalendar.get(Calendar.DAY_OF_WEEK);
        int n = mm[month];
        if (cal.isLeapYear(year) && month == 1)
            n++;
        maxDay = n;
        int i = 0;
        for (; i < firstDayOfWeek - 1; i++) {
            days[i].setEnabled(false);
            // days[i].setSelected(false);
            days[i].setText("");
        }
        int d = 1;
        for (; d <= n; d++) {
            days[i].setText(Integer.toString(d));
            days[i].setEnabled(true);
            long ymd = (long) year * 10000 + month * 100 + d;
            long toymd = (long) toYear * 10000 + toMonth * 100 + toDay;
            // if (d == day) {
            //
            // days[i].setNeedUnder(true);
            // }

            if (ymd > toymd) {
                days[i].setNeedUnder(false);
                if (d == day) {

                    days[i].setNeedUnder(true);
                }
                days[i].setForeground(enableTexColor);
                days[i].setName("enable");
            } else {
                days[i].setNeedUnder(false);
                if (d == day || (maxDay < day && d == maxDay)) {

                    days[i].setNeedUnder(true);
                }
                days[i].setForeground(calTextColor);
                days[i].setName("able");
            }
            i++;
        }
        for (; i < 42; i++) {
            days[i].setEnabled(false);
            days[i].setNeedUnder(false);
            days[i].setText("");
            
        }
    
    }


    // 单击年份面板选择整个年份字符串

    // void SelectionYear() {
    // YearMonth.setSelectionStart(0);
    // YearMonth.setSelectionEnd(YearMonth.getText().length());
    // }

    // // 月份面板响应鼠标单击事件
    // void Month_mouseClicked(MouseEvent e) {
    // // SelectionMonth();
    // inputMonth();
    // }
    //
    // // 检验输入的月份
    // void inputMonth() {
    // String s;
    // if (Month.getText().endsWith("月")) {
    // s = Month.getText().substring(0, Month.getText().length() - 1);
    // } else
    // s = Month.getText();
    // month = Integer.parseInt(s) - 1;
    // this.showMe();
    // }
    //
    // // 月份面板键盘敲击事件响应
    // void Month_keyPressed(KeyEvent e) {
    // if (e.getKeyChar() == 10)
    // inputMonth();
    // }

    // 年份面板响应鼠标单击事件
    void Year_mouseClicked(MouseEvent e) {
        // SelectionYear();
        inputYear();
    }

    // 年份键盘敲击事件响应
    void Year_keyPressed(KeyEvent e) {
        // System.out.print(new Integer(e.getKeyChar()).byteValue());
        if (e.getKeyChar() == 10)
            inputYear();
    }

    // 检验输入的年份字符串

    void inputYear() {
        // String s;
        // if (Year.getText().endsWith("年")) {
        // s = Year.getText().substring(0, Year.getText().length() - 1);
        // } else
        // s = Year.getText();
        // year = Integer.parseInt(s);
        // this.showMe();
    }

    // 以字符串形式输入日期,dd-mm-yyyy
    public void setDate(String date) {
        if (date != null) {
            StringTokenizer f = new StringTokenizer(date, "-");
            if (f.hasMoreTokens())
                day = Integer.parseInt(f.nextToken());
            if (f.hasMoreTokens())
                month = Integer.parseInt(f.nextToken());
            if (f.hasMoreTokens())
                year = Integer.parseInt(f.nextToken());
            cal.set(year, month, day);
        }
        this.showMe();
    }

    // 以日期对象形式输入日期

    public void setTime(Date date) {
        cal.setTime(date);
        this.iniCalender();
        this.showMe();
    }

    // 返回日期对象
    public Date getTime() {
        return cal.getTime();
    }

    // 返回当前的日
    public int getDay() {
        return day;
    }

    public int getMaxDay() {
        return maxDay;
    }

    // 设置当前的日
    public void setDay(int day) {
        this.day = day;
        cal.set(this.year, this.month, this.day);
        this.showMe();
    }

    public void setInitDay(int day) {
        this.day = day;
        cal.set(this.year, this.month, this.day);
    }

    // 设置当前的年
    public void setYear(int year) {
        this.year = year;
        cal.set(this.year, this.month, this.day);
        this.showMe();
    }

    // 返回当前的年
    public int getYear() {
        return year;
    }

    // 返回当前的月
    public int getMonth() {
        return month;
    }

    // 设置当前的月
    private String defaultDate;

    public void setDefaultDate() {
        defaultDate = getDate();
    }

    public void setMonth(int month) {
        this.month = month;
        cal.set(this.year, this.month, this.day);
        this.showMe();
    }

    public String getDefaultDate() {
        return this.defaultDate;
    }

    public String getDate() {
        return date;
    }

    public boolean getStart() {
        return isStart;
    }

    public boolean isShown() {
        return isShown;
    }

    public void setShown(boolean isShown) {
        this.isShown = isShown;
    }

    // 刷新
    public void showMe() {
        this.showDays();
        this.showMonth();
        // this.showYear();
        this.showDate();
    }

    Color calTextColor = ResManager.getColor("CalenderTextColor");
    Color enableTexColor = ResManager.getColor("CalenderEnTextColor");
    Color calBGColor = ResManager.getColor("CalenderBGColor");

    public void setColor() {
        calTextColor = ResManager.getColor("CalenderTextColor");
        enableTexColor = ResManager.getColor("CalenderEnTextColor");
        calBGColor = ResManager.getColor("CalenderBGColor");
        Main.setBackground(calBGColor);
        YearMonth.setBackground(calBGColor);
        downLabel.setBackground(calBGColor);
        upLabel.setBackground(calBGColor);
        YearMonth.setForeground(calTextColor);
        downLabel.setForeground(calTextColor);
        upLabel.setForeground(calTextColor);

        weekPanel.setBackground(calTextColor);
        weekPanel.setForeground(calBGColor);
        jLabel1.setForeground(calBGColor);
        jLabel2.setForeground(calBGColor);
        jLabel3.setForeground(calBGColor);
        jLabel4.setForeground(calBGColor);
        jLabel5.setForeground(calBGColor);
        jLabel6.setForeground(calBGColor);
        jLabel7.setForeground(calBGColor);

        Days.setBackground(calBGColor);
        this.setBackground(calBGColor);
        calender.setBackground(calBGColor);
        repaint();
    }

    public void setText() {
        jLabel1.setText(ResManager.getText("NewsScreen.Sun"));
        jLabel2.setText(ResManager.getText("NewsScreen.Sat"));
        jLabel3.setText(ResManager.getText("NewsScreen.Fri"));
        jLabel4.setText(ResManager.getText("NewsScreen.Thu"));
        jLabel5.setText(ResManager.getText("NewsScreen.Wed"));
        jLabel6.setText(ResManager.getText("NewsScreen.Tue"));
        jLabel7.setText(ResManager.getText("NewsScreen.Mon"));
    }
    public void setFont(){
    	jLabel1.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
    	jLabel2.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
    	jLabel3.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
    	jLabel4.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
    	jLabel5.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
    	jLabel6.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
    	jLabel7.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
    	YearMonth.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
    	upLabel.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
    	downLabel.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
    	
    }

    class UnderLineLabel extends JLabel {
        boolean needUnderLine = true;

        public UnderLineLabel() {
            super();
        }

        public UnderLineLabel(String string) {
            super(string);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int x = 0;
            int y = 0;

            String str = this.getText();
            Font f = this.getFont();
            FontMetrics fm = g.getFontMetrics(f);
            int ascent = fm.getAscent();
            int h = fm.getHeight();

            y = (this.getHeight() - h) / 2 + ascent;

            g.setFont(f);

            int w = g.getFontMetrics().stringWidth(str);
            x = (this.getWidth() - w) / 2;
            y = y + 3;
            Color color = this.getForeground();
            g.setColor(color);
            if (w > 0 && needUnderLine) {
                g.drawLine(x, y - 1, x + w, y - 1);
            }
        }

        public void setNeedUnder(boolean needUnderLine) {
            this.needUnderLine = needUnderLine;
            repaint();
        }
    }

    //
    // public void setLastMonth() {
    // cal.add(Calendar.MONTH, -1);
    // this.month = cal.get(Calendar.MONTH);
    // SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy");
    // Date theDate = cal.getTime();
    // String s = df.format(theDate);
    // this.setYear(cal.get(Calendar.YEAR));
    // this.setMonth(cal.get(Calendar.MONTH));
    // this.setDay(cal.get(Calendar.DAY_OF_MONTH));
    // LASTMONTH = s;
    //
    // }

    public void setLastYear() {
        cal.add(Calendar.YEAR, -1);
        this.year = cal.get(Calendar.YEAR);
        SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy");
        Date theDate = cal.getTime();
        String s = df.format(theDate);
        this.setYear(cal.get(Calendar.YEAR));
        this.setMonth(cal.get(Calendar.MONTH));
        this.setDay(cal.get(Calendar.DAY_OF_MONTH));

    }
}
