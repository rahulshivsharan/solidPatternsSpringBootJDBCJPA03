package com.cf.repo;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import jakarta.persistence.EntityManager;

@Configuration
public class RepositoryConfig {
	
	@Bean
	@ConditionalOnProperty(name = "app.repo.type" , havingValue =  "jdbc")
	public UserRepository jdbcRepo(JdbcTemplate jdbcTemplate) {
		return new JDBCUserRepository(jdbcTemplate);
	}
	
	
	@Bean
	@ConditionalOnProperty(name = "app.repo.type" , havingValue =  "jpa", matchIfMissing = true)
	public UserRepository jpaRepo(EntityManager em) {
		return new JPAUserRepository(em);
	}
}
