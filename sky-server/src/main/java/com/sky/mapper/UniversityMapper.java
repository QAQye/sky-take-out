package com.sky.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UniversityMapper {
    @Select("select count(*) from university_person where college_id=#{collegeId} and name=#{name} and password=#{password}")
    int verify(String collegeId, String name, String password);

    @Update("update university_person set phone=#{phone},user_id=#{userId}  where college_id=#{collegeId}")
    void save(Long userId, String phone,String collegeId);
}
