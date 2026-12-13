package com.etnet.ui.mainwindowbar.envinfo;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class UpdatableClock {

    static Calendar timeInstance = Calendar.getInstance();
    static boolean isUpdated = false;
    Timer timer;
    List<ClockTimeListener> clockTimeListeners;

    public UpdatableClock() {
        clockTimeListeners = new ArrayList<ClockTimeListener>();
        // updateTime(timeInstance.getTime());
    }

    public void updateTime(Date date) {
        if (date == null) {
            return;
        }
        if (timer != null) {
            timer.cancel();
        }
        this.timeInstance.setTime(date);
        isUpdated = true;
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                timeInstance.add(Calendar.SECOND, 1);
                fireClockTimeChange();
            }
        }, 0, 1000);
    }

    private void fireClockTimeChange() {
        for (int i = 0; i < clockTimeListeners.size(); i++) {
            clockTimeListeners.get(i).clockTimeChanged();
        }
    }

    public void addClockTimeListener(ClockTimeListener clockTimeListener) {
        this.clockTimeListeners.add(clockTimeListener);
    }

    public void removeClockTimeListener(ClockTimeListener clockTimeListener) {
        this.clockTimeListeners.remove(clockTimeListener);
    }

    public Date getClockTime() {
        return timeInstance.getTime();
    }

    public static long getTime() {
        if (isUpdated) {
            return timeInstance.getTimeInMillis();
        }

        return System.currentTimeMillis();
        // return (new Date()).getTime();
    }

    public static Date getClockDateTime() {
        return timeInstance.getTime();
    }

    public static interface ClockTimeListener {
        public void clockTimeChanged();
    }

    static int i = 0;

    public static void main(String[] args) {
        final Date date = new Date();
        final UpdatableClock clock = new UpdatableClock();
        ClockTimeListener listener = new ClockTimeListener() {

            @SuppressWarnings("deprecation")
            public void clockTimeChanged() {
                // System.out.println(clock.getClockTime().toLocaleString());
            }

        };
        clock.addClockTimeListener(listener);
        Timer a = new Timer();
        a.schedule(new TimerTask() {
            @SuppressWarnings("deprecation")
            @Override
            public void run() {
                // System.out.println("update to: " + new Date(date.getTime() + i * 21000).toLocaleString());
                clock.updateTime(new Date(date.getTime() + i * 21000));
                i++;
            }
        }, 0, 8000);
    }
}
