package com.sky.service;

public interface UniversityServer {
    int verifyId(String id,String name,String password);

    void save(Long userId, String phone, String openId);
}
