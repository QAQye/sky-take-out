package com.sky.controller.user;

import com.github.pagehelper.Page;
import com.sky.context.BaseContext;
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
    @ApiOperation("查看订单")
    @GetMapping("/orderDetail/{id}")
    public Result<OrderVO> searchOrder(@PathVariable("id") Long id){
        OrderVO orderVO= orderService.searchOrder(id);
        return Result.success(orderVO);
    }
    @ApiOperation("查看历史订单")
    @GetMapping("/historyOrders")
    public Result<PageResult> history(OrdersPageQueryDTO ordersPageQueryDTO){
//        如果不加上这一行就会查询到别人的订单
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        PageResult pageResult=orderService.historyListPage(ordersPageQueryDTO);
        return Result.success(pageResult);
    }
//    业务规则：
//    待支付和待接单的状态下用户可以直接取消订单
    @ApiOperation("取消订单")
    @PutMapping("/cancel/{id}")
    public Result cancelOrder(@PathVariable("id") Long id){
        orderService.cancelOrder(id);
        return Result.success();
    }
    @ApiOperation("再来一单")
    @PostMapping("/repetition/{id}")
    public Result repetition(@PathVariable("id") Long id){
        orderService.repetition(id);
        return Result.success();
    }
    @ApiOperation("用户催单")
    @GetMapping("/reminder/{id}")
    public Result pushOrder(@PathVariable("id") Long id){
        orderService.pushOrder(id);
        return Result.success();
    }
}
