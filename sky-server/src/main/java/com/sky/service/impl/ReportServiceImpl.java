package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.entity.User;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.DataFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    OrderMapper orderMapper;
    @Autowired
    UserMapper userMapper;
    @Override
    public TurnoverReportVO turnoverStatistics(String begin, String end) {
        TurnoverReportVO turnoverReportVO=new TurnoverReportVO();
        List <String> dates =new ArrayList<>();
        Map<String, BigDecimal> turnover =new LinkedHashMap<>();
        LocalDate datebegin = LocalDate.parse(begin);
        LocalDate dateend = LocalDate.parse(end);

        while (!datebegin.isAfter(dateend)){
            dates.add(datebegin.toString());
            datebegin = datebegin.plusDays(1);
        }
        dateend = dateend.plusDays(1);
        List<Orders> orders=orderMapper.getDateRangeWithComplete(Orders.COMPLETED,begin,dateend.toString());
//        先进行集合的初始化
        dates.forEach(date->{
            turnover.put(date, BigDecimal.ZERO);
        });
        orders.forEach(order->{
            String date =order.getDeliveryTime().toLocalDate().toString();
            if (turnover.containsKey(date)){
                BigDecimal all = order.getAmount();
                turnover.put(date,turnover.get(date).add(all));
            }
        });
//        使用工具将集合化为字符串类型
        String dateList = StringUtils.join(turnover.keySet(), ",");
        String turnoverList = StringUtils.join(turnover.values(), ",");
        turnoverReportVO.setDateList(dateList);
        turnoverReportVO.setTurnoverList(turnoverList);
        return turnoverReportVO;
    }

    @Override
    public UserReportVO userStatistics(String begin, String end) {
        UserReportVO userReportVO =new UserReportVO();
        List <String> dates =new ArrayList<>();
        LocalDate datebegin = LocalDate.parse(begin);
        LocalDate dateend = LocalDate.parse(end);
        Map<String,Integer> map=new LinkedHashMap<>();
        while (!datebegin.isAfter(dateend)){
            dates.add(datebegin.toString());
            datebegin = datebegin.plusDays(1);
        }
        String dataList=StringUtils.join(dates,",");
        dateend = dateend.plusDays(1);
        List<User> users= userMapper.getDateRangeWithComplete(begin,dateend.toString());
        dates.forEach((date)->{
            map.put(date,0);
        });
        //算出新增用户量
        users.forEach((user)->{
//            将数据库中的时间进行转换
            String createDate=user.getCreateTime().toLocalDate().toString();
            if (map.containsKey(createDate)){
                map.put(createDate,map.get(createDate)+1);
            }
        });
        String newUserList=StringUtils.join(map.values(),",");
//        计算总用户量,总的用户量=最开始有的用户量+每日新增的用户量
        //查询在选定开始时间已有的用户量
        int history=userMapper.getByBegin(begin);
        List<Integer> totalUser=new ArrayList<>();
//        使用拷贝构造函数来构建，否则会报错如果直接使用强制类型转换
//        原因是 map.values() 返回的是 Collection<Integer>，其实际对象类型为 LinkedHashMap.LinkedValues，没有实现 List 接口
        List<Integer> newUser = new ArrayList<>(map.values());
        totalUser.add(history + newUser.get(0));
        for (int i=1;i<newUser.size();i++){
            totalUser.add(totalUser.get(i-1)+newUser.get(i));
        }
        String totalUserList=StringUtils.join(totalUser,",");
        userReportVO.setDateList(dataList);
        userReportVO.setNewUserList(newUserList);
        userReportVO.setTotalUserList(totalUserList);
        return userReportVO;
    }
}
