package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UniversityPerson {
    //学号/职工号
   private String collegeId;
    //密码
   private String password;
    //电话号码
   private String Phone;
    // 微信用户唯一标识
    private Long userId;
//    学生姓名
    private String name;

}
