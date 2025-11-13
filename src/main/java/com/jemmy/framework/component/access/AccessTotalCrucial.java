package com.jemmy.framework.component.access;

import com.jemmy.framework.component.statistics.StatisticsCrucial;
import com.jemmy.framework.component.statistics.StatisticsType;

public class AccessTotalCrucial extends StatisticsCrucial {
    @Override
    public StatisticsType type() {
        return StatisticsType.ALL;
    }
}
