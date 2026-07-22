package com.banking.util;

import com.banking.dto.AdminDTO;
import com.banking.entity.Admin;

public class AdminMapper {

    public static AdminDTO toDTO(Admin admin) {
        if (admin == null) {
            return null;
        }
        return AdminDTO.builder()
                .id(admin.getId())
                .name(admin.getName())
                .user(UserMapper.toDTO(admin.getUser()))
                .build();
    }

    public static Admin toEntity(AdminDTO dto) {
        if (dto == null) {
            return null;
        }
        return Admin.builder()
                .id(dto.getId())
                .name(dto.getName())
                .user(UserMapper.toEntity(dto.getUser()))
                .build();
    }
}
