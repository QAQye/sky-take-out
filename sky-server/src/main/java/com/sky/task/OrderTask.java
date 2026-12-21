package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class OrderTask {
//    定义一个自定义的定时任务，每隔5S触发一次
//    @Scheduled(cron ="0/5 * * * * ?")
//    public void executTask(){
//        log.info("定时任务开始执行：{}",new Date());
//    }
    @Autowired
    OrderMapper orderMapper;
    @Scheduled(cron ="0 * * * * ?")
//    @Scheduled(cron ="2/10 * * * * ?")
    public void monitoringPay(){
//        如果采用这种方式如果一旦订单变多循环次数也很多会造成性能很差
//        List<Orders>orders =orderMapper.getPayStatusList(Orders.UN_PAID);
//        if (orders==null||orders.size()==0){
//            return;
//        }
//        Orders o =new Orders();
////        因为要计算5分钟前所以这里时-55
//        orders.forEach((order)->{
//            LocalDateTime time=LocalDateTime.now().plusMinutes(-15);
//            if (order.getOrderTime().isBefore(time)){
//                o.setId(order.getId());
//                o.setStatus(Orders.CANCELLED);
//                o.setCancelTime(LocalDateTime.now());
//                o.setCancelReason("订单超时,自动取消");
//                orderMapper.update(o);
//            }
//        });
//        所以采用另一种方法来进行实现,查出所有的order然后对其可以进行批量更新
        log.info("定时处理超时订单:{}",LocalDateTime.now());
        LocalDateTime time =LocalDateTime.now().plusMinutes(-5);
        List<Orders> orders=orderMapper.getByStatusAndOrderTime(Orders.PENDING_PAYMENT,time);
        if (orders ==null ||orders.size()==0){
            return;
        }
        orders.forEach((order)->{
            order.setStatus(Orders.CANCELLED);
            order.setCancelTime(LocalDateTime.now());
            order.setCancelReason("订单超时,自动取消");
            orderMapper.update(order);
        });

    }
    @Scheduled(cron ="0 0 2 * * ?")
//    @Scheduled(cron ="0/10 * * * * ?")
    public void monitoringComplete(){
//        List<Orders>orders =orderMapper.getStatusList(Orders.DELIVERY_IN_PROGRESS);
//        if (orders==null||orders.size()==0){
//            return;
//        }
//        Orders o =new Orders();
//        orders.forEach((order)->{
//            o.setId(order.getId());
//            o.setStatus(Orders.COMPLETED);
//            o.setDeliveryTime(LocalDateTime.now());
//            orderMapper.update(o);
//        });
        log.info("定时处理派送中的订单:{}",LocalDateTime.now());
        LocalDateTime time =LocalDateTime.now().plusHours(-1);
        List<Orders> orders=orderMapper.getByStatusAndOrderTime(Orders.DELIVERY_IN_PROGRESS,time);
        if (orders ==null ||orders.size()==0){
            return;
        }
        orders.forEach((order)->{
            order.setStatus(Orders.COMPLETED);
            order.setDeliveryTime(LocalDateTime.now());
            orderMapper.update(order);
        });

    }

}
