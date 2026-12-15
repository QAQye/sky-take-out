package com.sky.controller.user;

import com.github.pagehelper.Page;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.websocket.server.PathParam;

@RestController("userOrderController")
@RequestMapping("/user/order")
@Slf4j
@Api(tags = "C端-订单接口")
public class OrderController {
    @Autowired
    OrderService orderService;
    @ApiOperation("用户下单")
    @PostMapping("/submit")
    public Result<OrderSubmitVO> submitOrder(@RequestBody OrdersSubmitDTO ordersSubmitDTO){
        log.info("用户下单{}",ordersSubmitDTO);
        OrderSubmitVO orderSubmitVO =orderService.submit(ordersSubmitDTO);
        return Result.success(orderSubmitVO);
    }
    @ApiOperation("订单支付")
    @PutMapping("/payment")
    public Result<String> paymentOrder(@RequestBody OrdersPaymentDTO ordersPaymentDTO){
        String delivery=orderService.pay(ordersPaymentDTO);
        return Result.success(delivery);
    }
    @GetMapping("/orderDetail/{id}")
    public Result<OrderVO> searchOrder(@PathVariable("id") Long id){
        OrderVO orderVO= orderService.searchOrder(id);
        return Result.success(orderVO);
    }
    @GetMapping("/historyOrders")
    public Result<PageResult> history(@RequestBody  OrdersPageQueryDTO ordersPageQueryDTO){
        PageResult pageResult=orderService.historyListPage(ordersPageQueryDTO);
        return Result.success(pageResult);
    }
}
