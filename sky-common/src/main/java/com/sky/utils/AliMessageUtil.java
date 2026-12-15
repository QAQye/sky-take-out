package com.sky.utils;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static java.lang.Long.parseLong;

@Data
@AllArgsConstructor
@Slf4j
public class AliMessageUtil {
    private String endpoint;
    private String accessKeyId;
    private String accessKeySecret;
    private String signName;
    private  String templateCode;
    public Client createClient(){
        try{
            Config config=new Config().setAccessKeyId(this.accessKeyId).setAccessKeySecret(this.accessKeySecret).setEndpoint(this.endpoint);
            return new Client(config);
        } catch (Exception e) {
            e.printStackTrace();;
            throw new RuntimeException(e);
        }
    }
    public SendSmsVerifyCodeResponse sendMessage(String phone, String code, String min) throws Exception {
        Client client=createClient();
        Long vaild =parseLong(min);
        //使用fastjson来构建字符串
        JSONObject parms =new JSONObject();
        parms.put("code",code);
        parms.put("min",min);;
        SendSmsVerifyCodeRequest sendSmsRequest =new SendSmsVerifyCodeRequest()
                .setPhoneNumber(phone)
                .setSignName(this.signName)
                .setTemplateCode(this.templateCode)
                .setTemplateParam(String.valueOf(parms))
//                设置过期时间
                .setValidTime(vaild*60L);
        SendSmsVerifyCodeResponse sendSmsResponse = client.sendSmsVerifyCodeWithOptions(sendSmsRequest,new RuntimeOptions());
        return  sendSmsResponse;
    }
    public static String buildCode(){
        String code="";
        Random rand = new Random();
        int MAX = 10, MIN = 1;
        for (int i = 0; i < 4; i++) {
            int randNumber = rand.nextInt(10);
            code+=String.valueOf(randNumber);
        }
        return code;
    }
}
