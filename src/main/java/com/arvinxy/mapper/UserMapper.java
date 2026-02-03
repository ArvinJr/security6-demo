package com.arvinxy.mapper;

import com.arvinxy.domain.dao.User;
import com.arvinxy.handler.login.UserLoginInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {


	@Mappings({
			@Mapping(target = "expiredTime", ignore = true),
			@Mapping(target = "nickName", source = "username")
	})
	UserLoginInfo user2userLoginInfo(User user);

}
