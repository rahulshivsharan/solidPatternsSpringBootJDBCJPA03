package com.cf.repo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;

import com.cf.exception.UserRepositoryException;
import com.cf.mapper.UserRowMapper;
import com.cf.vo.UserVO;


public class JDBCUserRepository implements UserRepository{
	
	private final JdbcTemplate jdbcTemplate;
	
	public JDBCUserRepository(JdbcTemplate jdbcTemplate) {		
		this.jdbcTemplate = jdbcTemplate;
	}
	
	
	@Override
	public void saveUser() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<UserVO> getUsers() {		
		try {
			List<UserVO> userList = new ArrayList<UserVO>();
			String sql = "select id, username, password from userstbl";
			userList = jdbcTemplate.query(sql, new UserRowMapper());
			
			return userList;
		} catch(Exception e) {
			throw new UserRepositoryException("Failed to fetch users", e);
		}	
		
		
	}

}
