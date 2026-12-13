package com.etnet.ui.chart.commchart.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.DateTickUnitType;
import org.jfree.chart.axis.SegmentedTimeline;

/**
 * This class indicate a timeline only contains the special times. If includedTimes changed, you must call the
 * DateAxis's setTimeline() method to apply new timelist.
 * 
 * @Note *** SegmentEnd = SegmentStart + SegmentSize - 1; ****
 * @Note this class has no effect to excluded time and exception time.
 * @author Shine
 */
public class IncludedTimeLine extends SegmentedTimeline {
    private static final long serialVersionUID = 1L;

    private List<Segment> includedSegments = new ArrayList<Segment>();

    public IncludedTimeLine(long segmentSize, long startTime, List<Date> IncludedTimeList) {
        super(segmentSize, 1, 0);
        super.setStartTime(startTime);

        setIncludedTimeList(IncludedTimeList);
    }

    public void setIncludedTimeList(List<Date> IncludedTimeList) {
        Collections.sort(IncludedTimeList);
        int size = IncludedTimeList.size();
        for (int i = 0; i < size; i++) {
            includedSegments.add(getSegment(IncludedTimeList.get(i)));
        }
    }

    /**
     * This method has a disadvantage, two positon could return 0
     * 
     * @param millisecond
     * @return the position should the millisecond at, if not contain, the value is negative
     */
    private int indexOfIncludedSegments(long millisecond) {
        if (this.includedSegments.size() == 0 || this.includedSegments.get(0).getSegmentStart() > millisecond) {
            return -1;
        }
        int low = 0;
        int high = this.includedSegments.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            Segment midSegment = (Segment) this.includedSegments.get(mid);
            if (midSegment.getSegmentEnd() < millisecond) {
                low = mid + 1;
            } else if (midSegment.getSegmentStart() > millisecond) {
                high = mid - 1;
            } else {
                return mid;
            }
        }
        return -low;
    }

    public long toTimelineValue(long millisecond) {
        long timeLineStart = super.getStartTime();
        if (includedSegments.size() <= 0) {
            return millisecond - timeLineStart;
        }
        if (includedSegments.get(0).getSegmentStart() > millisecond) {
            return millisecond - timeLineStart;
        }
        long firstSegStartTimelineValue = includedSegments.get(0).getSegmentStart() - timeLineStart;
        if (includedSegments.get(includedSegments.size() - 1).getSegmentEnd() < millisecond) {
            return (firstSegStartTimelineValue + includedSegments.size() * super.getSegmentSize() - 1 + millisecond - includedSegments
                    .get(includedSegments.size() - 1).getSegmentEnd());
        }
        int i = indexOfIncludedSegments(millisecond);
        if (i >= 0) {
            return (firstSegStartTimelineValue + i * super.getSegmentSize() + (millisecond - includedSegments.get(i)
                    .getSegmentStart()));
        } else {
            return (firstSegStartTimelineValue + (-i) * super.getSegmentSize());
        }
    }

    public long toMillisecond(long timelineValue) {
        if (includedSegments.size() <= 0) {
            return super.getStartTime() + timelineValue;
        }
        long includedMinValue = includedSegments.get(0).getSegmentStart() - super.getStartTime();
        if (timelineValue < includedMinValue) {
            return super.getStartTime() + timelineValue;
        }
        long includedMaxValue = (includedMinValue + includedSegments.size() * super.getSegmentSize()) - 1;
        if (timelineValue >= includedMaxValue) {
            return (includedSegments.get(includedSegments.size() - 1).getSegmentEnd() + (timelineValue - includedMaxValue));
        }
        return includedSegments.get((int) ((timelineValue - includedMinValue) / super.getSegmentSize()))
                .getSegmentStart()
                + (timelineValue - includedMinValue) % super.getSegmentSize();
    }

    public boolean containsDomainValue(long millisecond) {
        if (includedSegments.size() <= 0)
            return false;
        return (indexOfIncludedSegments(millisecond) > 0 || includedSegments.get(0).contains(millisecond));
    }

    public DateTickUnit createDateTickUnit(DateTickUnitType unitType, int multiple) {
        return new DateTickUnit(unitType, multiple) {
            private static final long serialVersionUID = 1L;

            long minorSize = getSegmentSize();// (long)(getSize() / getMultiple());

            public Date addToDate(Date base) {
                return addToDate(base, TimeZone.getDefault());
            }

            public Date addToDate(Date base, TimeZone zone) {
                long origBaseMillisecond = getTime(base);
                long result = toMillisecond(toTimelineValue(origBaseMillisecond) + (long) this.getSize());
                return getDate(result - (result - getStartTime()) % minorSize + (origBaseMillisecond - getStartTime())
                        % minorSize);
            }

            public Date rollDate(Date base) {
                return rollDate(base, TimeZone.getDefault());
            }

            public Date rollDate(Date base, TimeZone zone) {
                long origBaseMillisecond = getTime(base);
                long result = toMillisecond(toTimelineValue(origBaseMillisecond) + (long) this.getSize());
                return getDate(result - (result - getStartTime()) % minorSize + (origBaseMillisecond - getStartTime())
                        % minorSize);
            }

        };
    }
}
