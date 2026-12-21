package com.sky.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
// 定义事件需要传递的数据
public class PaySuccessEvent {
    private final String orderNumber;
    private  Long id;

}
