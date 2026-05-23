package com.cf.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "userstbl")
public class UserEntity {
	@Id
	@Column(name = "id")
	private Integer id;
	
	@Column(name = "username")
	private String name;
	
	@Column(name = "password")
	private String password;
	
	public UserEntity() {
		
	}
	
	public UserEntity(Integer id, String name, String password) {
		this.id = id;
		this.name = name;
		this.password = password;
	}
	
	public Integer getId() {
		return id;
	}
	
	public void setId(Integer id) {
		this.id = id;
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
	
	public String getPassword() {
		return password;
	}
	
	public void setPassword(String password) {
		this.password = password;
	}
	
	@Override
	public String toString() {
		StringBuffer strb = new StringBuffer();
		strb .append("Student Id \"").append(this.id).append("\", ")
			 .append("Student Name \"").append(this.name).append("\", ")
			 .append("Student Password \"").append(this.password).append("\",\n ");
			 
		return strb.toString();
	}
}
