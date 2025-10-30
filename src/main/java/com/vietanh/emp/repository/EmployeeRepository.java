package com.vietanh.emp.repository;

import java.util.List;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;


import com.vietanh.emp.entity.Employee;

@Mapper
public interface EmployeeRepository {

	public List<Employee> findAll();
	

    public Employee findById(Long id);


    public void deleteById(Long id);

    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    public Long insert(Employee employee);

    public int update(Employee employee);

    List<Employee> findPage(@Param("limit") int limit, @Param("offset") int offset);

	public long countAll();
    
	public List<Employee> searchPage(@Param("kw") String kw,@Param("limit") int pageSize,@Param("offset") int offset);

	public long countSearch(@Param("kw") String kw);
}
