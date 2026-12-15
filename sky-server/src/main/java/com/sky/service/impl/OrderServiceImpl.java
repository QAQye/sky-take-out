package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.*;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.*;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    OrderMapper orderMapper;
    @Autowired
    OrderDtailMapper orderDtailMapper;
    @Autowired
    ShoppingCartMapper shoppingCartMapper;
    @Autowired
    AddressBookMapper addressBookMapper;
    @Autowired
    private UserMapper userMapper;

    @Transactional
    @Override
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        Orders order =new Orders();
        order.setUserId(BaseContext.getCurrentId());
        order.setAddressBookId(ordersSubmitDTO.getAddressBookId());
        //处理各种异常情况，购物车和地址铺不能为空
        AddressBook addressBook = addressBookMapper.getById(order.getAddressBookId());
        List<ShoppingCart> shoppingCarts = shoppingCartMapper.getByUserId(order.getUserId());
        if(addressBook==null){
            //抛出业务异常
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        if(shoppingCarts==null||shoppingCarts.size()==0){
            throw  new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        //向订单表中插入一条数据
        BeanUtils.copyProperties(ordersSubmitDTO,order);
//        使用Java中自带的uuid工具自动生成一个重复率极低的uuid
        String orderNumber = UUID.randomUUID().toString().replace("-", "");
        order.setNumber(orderNumber);
        order.setOrderTime(LocalDateTime.now());
//        设置当前的状态是未支付的状态
        order.setPayStatus(Orders.UN_PAID);
//        订单状态为待付款
        order.setStatus(Orders.PENDING_PAYMENT);
        User user =userMapper.getById(BaseContext.getCurrentId());
        order.setAddress(addressBook.getDistrictName());
        order.setPhone(addressBook.getPhone());
        order.setUserName(user.getName());
        order.setConsignee(addressBook.getConsignee());
        orderMapper.add(order);
//      ---------------------  向订单明细表中插入n条数据 ------------------------
        OrderDetail orderDetail=new OrderDetail();
        orderDetail.setOrderId(order.getId());
        shoppingCarts.forEach((carts)->{
            orderDetail.setName(carts.getName());
            if(carts.getDishId()!=null){
                orderDetail.setDishId(carts.getDishId());
            }
            if(carts.getDishFlavor()!=null){
                orderDetail.setDishFlavor(carts.getDishFlavor());
            }
            if(carts.getSetmealId()!=null){
                orderDetail.setSetmealId(carts.getSetmealId());
            }
            orderDetail.setNumber(carts.getNumber());
            orderDetail.setAmount(carts.getAmount());
            orderDetail.setImage(carts.getImage());
            orderDtailMapper.add(orderDetail);
        });
        //清空当前用户的购物车
        shoppingCartMapper.clean(order.getUserId());

        //返回的vo数据
        OrderSubmitVO orderSubmitVO = new OrderSubmitVO();
        orderSubmitVO.setId(order.getId());
        orderSubmitVO.setOrderAmount(order.getAmount());
        orderSubmitVO.setOrderNumber(order.getNumber());
        orderSubmitVO.setOrderTime(order.getOrderTime());
        return orderSubmitVO;
    }

    @Override
    @Transactional
    public String pay(OrdersPaymentDTO ordersPaymentDTO) {
        orderMapper.setPayMethod(ordersPaymentDTO.getOrderNumber(),ordersPaymentDTO.getPayMethod());
        orderMapper.updatePayStatus(ordersPaymentDTO.getOrderNumber(),1);
        orderMapper.updateOrderStatus(ordersPaymentDTO.getOrderNumber(),2);
        String delivery= orderMapper.getDeliveryByNumber(ordersPaymentDTO.getOrderNumber());
        return delivery;
    }

    @Override
    public OrderVO searchOrder(Long id) {
        Orders order=orderMapper.getById(id);
        OrderVO orderVO=new OrderVO();
        List<OrderDetail>  orderDetails=orderDtailMapper.getByOrderId(id);
        BeanUtils.copyProperties(order,orderVO);
        StringBuilder orderDish = new StringBuilder();
//        后端计算生成每一个的数量以及列出详细的物品
        orderDetails.forEach(detail -> {
            orderDish.append(detail.getName())
                    .append("*")
                    .append(detail.getNumber())
                    .append(";");
        });
        String orderdishes=orderDish.toString();
        orderVO.setOrderDetailList(orderDetails);
        orderVO.setOrderDishes(orderdishes);
        return orderVO;
    }

    @Override
    public PageResult historyListPage(OrdersPageQueryDTO ordersPageQueryDTO) {
        PageHelper.startPage(ordersPageQueryDTO.getPage(),ordersPageQueryDTO.getPageSize());
        Page<Orders> orders = orderMapper.queryorder(ordersPageQueryDTO);
        List<OrderVO> orderVOS=new ArrayList<>();
        orders.forEach((item)->{
            OrderVO orderVo=new OrderVO();
            List<OrderDetail> orderDetails=orderDtailMapper.getByOrderId(item.getId());
            BeanUtils.copyProperties(item,orderVo);
            orderVo.setOrderDetailList(orderDetails);
            StringBuilder orderDish = new StringBuilder();
            orderDetails.forEach(detail -> {
                orderDish.append(detail.getName())
                        .append("*")
                        .append(detail.getNumber())
                        .append(";");
            });
            String orderdishes=orderDish.toString();
            orderVo.setOrderDishes(orderdishes);
            orderVOS.add(orderVo);
        });
        return new PageResult(orders.getTotal(),orderVOS);
    }
}
