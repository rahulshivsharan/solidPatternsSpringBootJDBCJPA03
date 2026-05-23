package com.cf.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cf.repo.UserRepository;
import com.cf.vo.UserVO;

@Service
public class UserService {
		
	private final UserRepository repo;
	
	
	public UserService(UserRepository repo) {
		this.repo = repo;
	}	

	
	@Transactional
	public List<UserVO> getUsers(){
		return repo.getUsers();
	}
}
