package com.sky.service;

import com.sky.vo.*;

public interface ReportService {
    TurnoverReportVO turnoverStatistics(String begin, String end);

    UserReportVO userStatistics(String begin, String end);

    OrderReportVO ordersStatistics(String begin, String end);

    SalesTop10ReportVO getSalesTop10(String begin, String end);
}
