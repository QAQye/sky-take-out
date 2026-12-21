package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper {
//    根据openid来查询用户
    @Select("select * from user where openid=#{openid}")
    User getByOpenid(String openid);

    void insert(User user);

    @Select("select * from user where id=#{currentId}")
    User getById(Long currentId);
    @Select("select * from user where  create_time>=#{begin} and create_time<#{end}")
    List<User> getDateRangeWithComplete(String begin, String end);
    @Select("select count(*) from user where  create_time<#{begin}")
    int getByBegin(String begin);
}
