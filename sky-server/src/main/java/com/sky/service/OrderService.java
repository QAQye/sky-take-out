package com.sky.service;

import com.sky.dto.*;
import com.sky.result.PageResult;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;

public interface OrderService {
    OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO);

    String pay(OrdersPaymentDTO ordersPaymentDTO);

    OrderVO searchOrder(Long id);

    PageResult historyListPage(OrdersPageQueryDTO ordersPageQueryDTO);

    void cancelOrder(Long id);

    void repetition(Long id);

    void adminCancelOrder(OrdersCancelDTO ordersCancelDTO);

    OrderStatisticsVO accountNumber();

    void completeOrder(Long id);

    void rejectOrder(OrdersRejectionDTO ordersRejectionDTO);

    void acceptOrder(Long id);

    void delveryOrder(Long id);

    void pushOrder(Long id);
}
