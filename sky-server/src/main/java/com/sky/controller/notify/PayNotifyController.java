package com.sky.controller.notify;

import com.alibaba.fastjson.JSONObject;
import com.google.gson.JsonObject;
import com.sky.entity.Orders;
import com.sky.event.PaySuccessEvent;
import com.sky.service.OrderService;
import com.sky.websocket.WebsocketServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class PayNotifyController {
    @Autowired
    WebsocketServer websocketServer;
    @EventListener
    //定义事件监听器，在发生某件事情后进行调用
    public void paySuccess(PaySuccessEvent paySuccessEvent){
        String orderNumber = paySuccessEvent.getOrderNumber();
        Long id = paySuccessEvent.getId();
        JSONObject jsonObject =new JSONObject();
        jsonObject.put("type",1);
        jsonObject.put("orderId",id);
        jsonObject.put("content","订单编号为："+orderNumber);
        websocketServer.sendToAllClient(jsonObject.toString());
    }

}
