package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.core.annotation.Order;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {
    public void add(Orders order);
    @Update("update orders set pay_status=#{i} where number=#{orderNumber}")
    void updatePayStatus(String orderNumber, int i);
    @Update("update orders set status=#{i} where number=#{orderNumber}")
    void updateOrderStatus(String orderNumber, int i);
    @Select("select * from orders where number=#{orderNumber}")
    Orders getByNumber(String orderNumber);
    @Update("update orders set pay_method=#{payMethod} where number=#{orderNumber}")
    void setPayMethod(String orderNumber, Integer payMethod);
    @Select("select * from orders where id=#{id}")
    Orders getById(Long id);
    @Select("select count(*) from orders where status=#{status}")
    int getStatus(Integer status);

    Page<Orders> queryorder(OrdersPageQueryDTO ordersPageQueryDTO);
    // 增加一个新增条件的更新
    void update(Orders order);
//    查出时间时间超过15分钟的订单或者时间超过多久的订单
    @Select("select * from orders where status=#{pendingPayment} and order_time<#{time} ")
    List<Orders> getByStatusAndOrderTime(Integer pendingPayment, LocalDateTime time);
    @Select("select * from orders where status=#{completed} and orders.order_time >=#{begin} and orders.order_time <#{end}")
    List<Orders> getDateRangeWithComplete(Integer completed, String begin, String end);
    @Select("select * from orders where order_time >=#{begin} and order_time <#{end}")
    List<Orders> getDateRange(String begin, String end);
}
