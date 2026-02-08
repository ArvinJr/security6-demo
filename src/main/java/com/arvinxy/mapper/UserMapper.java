package com.arvinxy.mapper;

import com.arvinxy.domain.dao.User;
import com.arvinxy.security.domain.UserLoginInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

	UserLoginInfo user2userLoginInfo(User user);

}
