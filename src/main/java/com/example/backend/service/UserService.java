package com.example.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.backend.dto.UserDTO;
import com.example.backend.entity.User;
import com.example.backend.vo.UserVO;

public interface UserService extends IService<User> {
    UserVO createUser(UserDTO userDTO);
    UserVO getUserById(Long id);
}
