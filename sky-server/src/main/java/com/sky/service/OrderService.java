package com.sky.service;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.PageResult;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;

public interface OrderService {
    OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO);

    String pay(OrdersPaymentDTO ordersPaymentDTO);

    OrderVO searchOrder(Long id);

    PageResult historyListPage(OrdersPageQueryDTO ordersPageQueryDTO);

    void cancelOrder(Long id);

    void repetition(Long id);
}
