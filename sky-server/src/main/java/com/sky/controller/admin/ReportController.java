package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ReportService;
import com.sky.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//数据统计相关接口
@RestController
@Slf4j
@Api(tags = "数据统计相关接口")
@RequestMapping("/admin/report")
public class ReportController {
    @Autowired
    ReportService reportService;
    @ApiOperation("统计营业额")
    @GetMapping("/turnoverStatistics")
    public Result<TurnoverReportVO> turnoverStatistics(String begin,String end){
        TurnoverReportVO turnoverReportVO=reportService.turnoverStatistics(begin,end);
        return Result.success(turnoverReportVO);
    }
    @GetMapping("/userStatistics")
    public Result<UserReportVO> userStatistics(String begin,String end){
        UserReportVO userrReportVO=reportService.userStatistics(begin,end);
        return Result.success(userrReportVO);
    }
    @GetMapping("/ordersStatistics")
    public Result<OrderReportVO> orderStatistics(String begin, String end){
        OrderReportVO orderReportVO=reportService.ordersStatistics(begin,end);
        return Result.success(orderReportVO);
    }
    @GetMapping("/top10")
    public  Result<SalesTop10ReportVO> salesTop10Report(String begin, String end){
        SalesTop10ReportVO salesTop10ReportVO=reportService.getSalesTop10(begin, end);
        return Result.success(salesTop10ReportVO);
    }


}
