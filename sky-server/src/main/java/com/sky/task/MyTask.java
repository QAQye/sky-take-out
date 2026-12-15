package com.sky.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@Slf4j
public class MyTask {
//    定义一个自定义的定时任务，每隔5S触发一次
    @Scheduled(cron ="0/5 * * * * ?")
    public void executTask(){
        log.info("定时任务开始执行：{}",new Date());
    }

}
