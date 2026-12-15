package com.sky.controller.user;


import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponseBody;
import com.sky.constant.CodeConstant;
import com.sky.context.BaseContext;
import com.sky.result.Result;
import com.sky.service.UniversityServer;
import com.sky.utils.AliMessageUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.beans.beancontext.BeanContext;
import java.util.concurrent.TimeUnit;

@RestController
@Api(tags= "用户相关接口")
@Slf4j
@RequestMapping("/university")
public class UniversityController {
    @Autowired
    private AliMessageUtil messageUtil;
    @Autowired
    private UniversityServer universityServer;
    @Autowired
    private RedisTemplate redisTemplate;

    @PostMapping("/verify/id")
    @ApiOperation("校验身份")
    public Result verifyId(String collegeId,String name, String password){
        if(universityServer.verifyId(collegeId,name,password)==-1){
            return Result.error("身份匹配失败，请检查学号/工号/密码/姓名是否正确");
        }
        return Result.success();
    }
    @PostMapping("/send/code")
    @ApiOperation("发送验证码")
    public Result sendCode(@RequestParam String phone){
        String code = AliMessageUtil.buildCode();
        try {
            String key="code"+phone;
            redisTemplate.opsForValue().set(key, code, Long.parseLong(CodeConstant.LOGIN_EXPIRATION_TIME)*60, TimeUnit.SECONDS);
            SendSmsVerifyCodeResponse response= messageUtil.sendMessage(phone,code, CodeConstant.LOGIN_EXPIRATION_TIME);
            SendSmsVerifyCodeResponseBody body = response.getBody();
            // 检查阿里云返回的请求状态
            if (response == null){
                return Result.error("验证码发送失败，请稍后重试");
            }
            else if (!Boolean.TRUE.equals(body.getSuccess())
                    || !"OK".equals(body.getCode())){
                return Result.error(body.getMessage());
            }
        } catch (Exception e) {
            log.error("发送短信验证码异常", e);
            // 这句话返回给前端展示
            return Result.error("验证码发送失败，请稍后重试");
        }
        return Result.success();
    }

    @PostMapping("/verify/code")
    @ApiOperation("校验验证码")
    public Result verify(String phone,String collegeId,String verifyCode){
        if (!redisTemplate.hasKey("code"+phone)){
            return Result.error("验证码还未获取或验证码已过期，请重新获取");
        }
        String code= redisTemplate.opsForValue().get("code"+phone).toString();
        if(!code.equals(verifyCode)){
            return Result.error("验证码错误请重新输入");
        }
        Long userId= BaseContext.getCurrentId();
        universityServer.save(userId,phone,collegeId);
        return Result.success();
    }
}
