package com.sky.controller.admin;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/order")
@Slf4j
@Api(tags = "员工相关的接口")
public class OrderController {
    @Autowired
    OrderService orderService;
    @ApiOperation("订单详情")
    @GetMapping("/details/{id}")
    public Result<OrderVO> listOrder(@PathVariable("id") Long id){
        OrderVO orderVO= orderService.searchOrder(id);
        return Result.success(orderVO);
    }
    @ApiOperation("订单搜索")
    @GetMapping("/conditionSearch")
    public Result<PageResult> searchOrder(OrdersPageQueryDTO ordersPageQueryDTO){
        PageResult pageResult=orderService.historyListPage(ordersPageQueryDTO);
        return Result.success(pageResult);
    }
    @ApiOperation("取消订单")
    @PutMapping("/cancel")
    public Result cancelOrder(@RequestBody OrdersCancelDTO ordersCancelDTO) {
        orderService.adminCancelOrder(ordersCancelDTO);
        return Result.success();
    }
    @ApiOperation("统计各个状态的订单数量")
    @GetMapping("/statistics")
    public Result<OrderStatisticsVO> accountNumber(){
        OrderStatisticsVO orderStatisticsVO=orderService.accountNumber();
        return Result.success(orderStatisticsVO);
    }
    @ApiOperation("完成订单")
    @PutMapping("complete/{id}")
    public Result completeOrder(@PathVariable("id") Long id){
        orderService.completeOrder(id);
        return Result.success();
    }
    @ApiOperation("拒单")
    @PutMapping("/rejection")
    public Result rejectOrder(@RequestBody OrdersRejectionDTO ordersRejectionDTO){
        orderService.rejectOrder(ordersRejectionDTO);
        return Result.success();
    }
    @ApiOperation("接单")
    @PutMapping("/confirm")
//    @RequestMapping接受的时一个对象如果只是单独的字段的话必须要使用对象来封装一下
    public Result acceptOrder(@RequestBody OrdersConfirmDTO ordersConfirmDTO){
        orderService.acceptOrder(ordersConfirmDTO.getId());
        return Result.success();

    }
    @ApiOperation("派送单")
    @PutMapping("/delivery/{id}")
    public Result deliveryOrder(@PathVariable("id") Long id){
        orderService.delveryOrder(id);
        return Result.success();
    }
}

