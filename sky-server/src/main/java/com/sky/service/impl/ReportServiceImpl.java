package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.User;
import com.sky.mapper.OrderDtailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.*;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.DataFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    OrderMapper orderMapper;
    @Autowired
    UserMapper userMapper;
    @Autowired
    OrderDtailMapper dtailMapper;
    @Override
    public TurnoverReportVO turnoverStatistics(String begin, String end) {
//        这里如果要允许多次查表的情况下可以写为就是一个date的循环。然后在每个循环里在数据库中直接查询出当天的营业额，例如：select sum(amount) from orders where xxxx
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
            String date =order.getOrderTime().toLocalDate().toString();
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
//        在这里统计总用户数量和新增用户数量也可以用相应的方法，统计总用户数量的时候可以使用sql：
//        select count(id) from user where create_time<一个日期,这样统计的就是总的用户数量
//        如果需要统计新增的用户数量，那么就可以传入一个开始时间和一个结束时间，算出在这期间内的用户就是当天新增的数量
//        select count(id) from user where create_time<一个日期 and create_time>一个日期
//        LocalTime.Min,LocalTime.MAX，可以用LocalDateTime来命名一个变量，然后将LocalDateTime.of来进行LocalDate和LocalDateTime之间的转换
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

    @Override
    public OrderReportVO ordersStatistics(String begin, String end) {
        OrderReportVO orderStatisticsVO =new OrderReportVO();
        List<String> dates=new ArrayList<>();
        LocalDate datbegin=LocalDate.parse(begin);
        LocalDate dateend=LocalDate.parse(end);
        while (!datbegin.isAfter(dateend)){
            dates.add(datbegin.toString());
            datbegin =datbegin.plusDays(1);
        }
        dateend = dateend.plusDays(1);
        List<Orders> orders =orderMapper.getDateRange(begin,dateend.toString());
        int total=orders.size();
        log.info("订单总数{}",total);
        Map <String,Integer> orderCountList=new LinkedHashMap<>();
        Map <String,Integer> orderValidList=new LinkedHashMap<>();
        dates.forEach((date)->{
            orderCountList.put(date,0);
            orderValidList.put(date,0);
        });
        orders.forEach((order)->{
            String date =order.getOrderTime().toLocalDate().toString();
            if (orderCountList.containsKey(date)){
                orderCountList.put(date,orderCountList.get(date)+1);
                if (Orders.COMPLETED.equals(order.getStatus())){
                    orderValidList.put(date,orderValidList.get(date)+1);
                }
            }
        });
//        将所有的值相加即可得到这段时间内的总订单数
        Integer totalsize = orderCountList.values().stream().mapToInt(Integer::intValue).sum();
        Integer validsize=orderValidList.values().stream().mapToInt(value -> value.intValue()).sum();
        String dateList=StringUtils.join(dates,",");
        String orderCountListVo=StringUtils.join(orderCountList.values(),",");
        String orderValidListVo=StringUtils.join(orderValidList.values(),",");
        Double rate;
        if (totalsize>0){
            rate = (double) validsize/totalsize;
        }
        else {
            rate=0.0;
        }
        orderStatisticsVO.setDateList(dateList);
        orderStatisticsVO.setOrderCompletionRate(rate);
        orderStatisticsVO.setOrderCountList(orderCountListVo);
        orderStatisticsVO.setValidOrderCountList(orderValidListVo);
        orderStatisticsVO.setValidOrderCount(validsize);
        orderStatisticsVO.setTotalOrderCount(totalsize);
        return orderStatisticsVO;
    }

    @Override
    public SalesTop10ReportVO getSalesTop10(String begin, String end) {
//        这个方法可以优化，这里数据库查询的次数太多了，因此可以用聚合函数进行优化，可以使用groupby来进行分组，使用sum来进行数量的统计
//        SalesTop10ReportVO salesTop10ReportVO =new SalesTop10ReportVO();
//        LocalDate dateend=LocalDate.parse(end);
//        dateend = dateend.plusDays(1);
//        List<Orders> orders=orderMapper.getDateRangeWithComplete(Orders.COMPLETED,begin,dateend.toString());
//        Map<String,Integer> map=new LinkedHashMap<>();
//        orders.forEach((order)->{
//            List<OrderDetail> orderDetail=dtailMapper.getByOrderId(order.getId());
//            orderDetail.forEach((detail)->{
//                if (!map.containsKey(detail.getName())){
//                    map.put(detail.getName(),detail.getNumber());
//                }
//                else {
//                    map.put(detail.getName(),map.get(detail.getName())+1);
//                }
//            });
//        });
////        先获取键值对然后将其转化为流式处理
////        相当于降序进行排列最终出来是一个二元组的形式
//        List<Map.Entry<String, Integer>> list = map.entrySet().stream().sorted((a,b)-> Integer.compare(b.getValue(),a.getValue())).limit(10).collect(Collectors.toList());
//        List<String> key = new ArrayList<>();
//        List<Integer> value=new ArrayList<>();
//        for (int i=0;i<list.size();i++){
//            key.add(list.get(i).getKey());
//            value.add(list.get(i).getValue());
//        }
//        String names=StringUtils.join(key,",");
//        salesTop10ReportVO.setNameList(names);
//        String numberList=StringUtils.join(value,",");
//        salesTop10ReportVO.setNumberList(numberList);
//        return salesTop10ReportVO;
//        在这里可以使用聚合函数来进行数据库的查询这样就只需要查询一次
        LocalDateTime datbegin=LocalDateTime.of(LocalDate.parse(begin), LocalTime.MIN);
        LocalDateTime dateend=LocalDateTime.of(LocalDate.parse(end), LocalTime.MAX);
        List<GoodsSalesDTO> goodsSales= dtailMapper.selectByTop10(datbegin.toString(),dateend.toString());
        List<String> names=new ArrayList<>();
        List<Integer> numbers=new ArrayList<>();
        goodsSales.forEach((goods)->{
            names.add(goods.getName());
            numbers.add(goods.getNumber());
        });
        SalesTop10ReportVO salesTop10ReportVO=new SalesTop10ReportVO();
        salesTop10ReportVO.setNameList(StringUtils.join(names,","));
        salesTop10ReportVO.setNumberList(StringUtils.join(numbers,","));
        return salesTop10ReportVO;
    }
}
