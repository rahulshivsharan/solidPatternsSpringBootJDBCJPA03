package com.cf.repo;

import java.util.List;

import com.cf.vo.UserVO;

public interface UserRepository {
	void saveUser();
	List<UserVO> getUsers();
}
