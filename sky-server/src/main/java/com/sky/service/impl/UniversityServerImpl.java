package com.sky.service.impl;

import com.sky.mapper.UniversityMapper;
import com.sky.service.UniversityServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UniversityServerImpl implements UniversityServer {
    @Autowired
    UniversityMapper universityMapper;
    @Override
    public int verifyId(String id,String name,String password) {
        int row= universityMapper.verify(id,name,password);
        if(row==0){
            return -1;
        }
        return 1;
    }

    @Override
    public void save(Long userId, String phone, String collegeId) {
        universityMapper.save(userId,phone,collegeId);
    }
}
