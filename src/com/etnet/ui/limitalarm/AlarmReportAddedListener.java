package com.etnet.ui.limitalarm;

import com.etnet.ui.limitalarm.report.bean.LimitAlarmReport;

public interface AlarmReportAddedListener {

    public void reportAdded(LimitAlarmReport report);

    public boolean isActive();
}
