package com.sky.controller.notify;

import com.alibaba.fastjson.JSONObject;
import com.sky.event.PushOrderEvent;
import com.sky.websocket.WebsocketServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class PushOrderController {
    @Autowired
    WebsocketServer websocketServer;
    @EventListener
    public void pushOrder(PushOrderEvent pushOrderEvent){
        Long id =pushOrderEvent.getId();
        String orderNumber=pushOrderEvent.getOrderNumber();
        JSONObject jsonObject =new JSONObject();
        jsonObject.put("type",2);
        jsonObject.put("orderId",id);
        jsonObject.put("content","订单编号为:"+orderNumber);
        websocketServer.sendToAllClient(jsonObject.toString());
    }
}
