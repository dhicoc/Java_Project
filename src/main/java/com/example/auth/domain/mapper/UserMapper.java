package com.example.auth.domain.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.auth.domain.entity.UserEntity;

@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {
}
