package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
//这里是配置项的前缀
@ConfigurationProperties(prefix = "sky.alimessage")
@Data
public class AiliMessageProperties {
    private String endpoint;
    private String accessKeyId;
    private String accessKeySecret;
    private String signName;
    private  String templateCode;
}
