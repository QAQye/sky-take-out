package com.sky.service;

import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

public interface ReportService {
    TurnoverReportVO turnoverStatistics(String begin, String end);

    UserReportVO userStatistics(String begin, String end);
}
