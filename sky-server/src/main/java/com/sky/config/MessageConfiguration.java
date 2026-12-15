package com.sky.config;

import com.sky.properties.AiliMessageProperties;
import com.sky.utils.AliMessageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class MessageConfiguration {
    @Autowired
    AiliMessageProperties ailiMessageProperties;
    @Bean
    @ConditionalOnMissingBean
    public AliMessageUtil aliMessageUtil(){
        log.info("开始创建阿里云短信工具类对象{}",ailiMessageProperties);
        AliMessageUtil aliMessageUtil=new AliMessageUtil(ailiMessageProperties.getEndpoint(),ailiMessageProperties.getAccessKeyId(),
                ailiMessageProperties.getAccessKeySecret(),ailiMessageProperties.getSignName(),ailiMessageProperties.getTemplateCode());
        return aliMessageUtil;
    }
}
