package com.sky.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class PushOrderEvent {
    private String orderNumber;
    private Long id;
}
