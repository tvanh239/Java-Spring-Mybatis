package com.vietanh.emp.service;
import static com.vietanh.emp.config.AppConstants.PAGE_SIZE;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.vietanh.emp.config.PagedResult;
import com.vietanh.emp.dto.EmployeeDto;
import com.vietanh.emp.entity.Employee;
import com.vietanh.emp.mapper.EmployeeMapper;
import com.vietanh.emp.repository.EmployeeRepository;

import lombok.AllArgsConstructor;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@AllArgsConstructor
@Service
public class EmployeeService {
	
	private final EmployeeRepository employeeRespository;
	public List<EmployeeDto> getAll(){
		List<Employee> empList = employeeRespository.findAll();
		return empList.stream().map((employee) -> EmployeeMapper.maptoEmployeeDto(employee))
                .collect(Collectors.toList());
	}
	
	 public EmployeeDto create(EmployeeDto eDto) {
		 	Employee employee = EmployeeMapper.maptoEmployee(eDto);
	        employeeRespository.insert(employee);
	        return EmployeeMapper.maptoEmployeeDto(employee);
	    }

	 public List<EmployeeDto> getAllEmployees() {
	    List<Employee> employees = employeeRespository.findAll();
	    return employees.stream().map((employee) -> EmployeeMapper.maptoEmployeeDto(employee))
                .collect(Collectors.toList());
	 }

	 public EmployeeDto getEmployeeById(Long employeeId) {
		Employee employee = employeeRespository.findById(employeeId);
		if (employee == null) {
            throw new NoSuchElementException("Employee with id " + employeeId + " not found");
        }
		return EmployeeMapper.maptoEmployeeDto(employee);
	 }

	 public EmployeeDto updateEmployee(Long employeeId, EmployeeDto updateemployeeDto) {
		Employee employee = employeeRespository.findById(employeeId);
		if (employee == null) {
            throw new NoSuchElementException("Employee with id " + employeeId + " not found");
        }
		employee.setFirstName(updateemployeeDto.getFirstName());
        employee.setLastName(updateemployeeDto.getLastName());
        employee.setEmail(updateemployeeDto.getEmail());
        employeeRespository.update(employee);
		return EmployeeMapper.maptoEmployeeDto(employee);
	 }

	 public void deleteEmployee(Long employeeId) {
		 Employee employee = employeeRespository.findById(employeeId);
		 if (employee == null) {
	            throw new NoSuchElementException("Employee with id " + employeeId + " not found");
	        }
		 employeeRespository.deleteById(employeeId);
	 }

	 public byte[] getReport(Long employeeId) throws JRException, IOException{
		JasperReport jasperReport = JasperCompileManager.compileReport(new ClassPathResource("reports/report.jrxml").getInputStream());
		Employee employee = employeeRespository.findById(employeeId);
		Map<String, Object> parameters = new HashMap<>();
		parameters.put("firstName", employee.getFirstName());
		parameters.put("lastName", employee.getLastName());
		parameters.put("email", employee.getEmail());
		
		JasperPrint jasperPrint = JasperFillManager.fillReport(
		        jasperReport,
		        parameters,
		        new JREmptyDataSource()
		);
		return JasperExportManager.exportReportToPdf(jasperPrint);
	 }
	 
	 public PagedResult<EmployeeDto> getEmployeesPage(int page) {
		    int offset = (page - 1) * PAGE_SIZE;
		    List<Employee> empPage = employeeRespository.findPage(PAGE_SIZE, offset);
		    List<EmployeeDto> dtoPage = empPage.stream()
	                .map(EmployeeMapper::maptoEmployeeDto)
	                .collect(Collectors.toList());

	        long totalItems = employeeRespository.countAll();
	        return new PagedResult<>(dtoPage, page, PAGE_SIZE, totalItems);
	}

	 public PagedResult<EmployeeDto> searchEmployeesPage(String keyword, int page) {
		 int size = PAGE_SIZE;
		 int offset = (page - 1) * size;
	    String kw = "%" + keyword.trim().toLowerCase() + "%";
	    List<Employee> slice = employeeRespository.searchPage(kw, size, offset);
	    long totalItems = employeeRespository.countSearch(kw);

	    List<EmployeeDto> dtoPage = slice.stream()
	        .map(EmployeeMapper::maptoEmployeeDto)
	        .toList();

	    return new PagedResult<>(dtoPage, page, size, totalItems);
	 }

	 public byte[] getTableReport(String keyword, int page) throws JRException, IOException{
		JasperReport jasperReport = JasperCompileManager.compileReport(new ClassPathResource("reports/ListEmployee.jrxml").getInputStream());
		int size = PAGE_SIZE;
		int offset = (page - 1) * size;
		
		List<Employee> listEmployee = (keyword == null || keyword.trim().isEmpty()) ? employeeRespository.findPage(PAGE_SIZE, offset): employeeRespository.searchPage("%" + keyword.trim().toLowerCase() + "%", size, offset);
	    Map<String, Object> parameters = new HashMap<>();
	    Date timestamp  = new Date();
		parameters.put("subject", keyword + " | page " + page );
		parameters.put("date", timestamp);
	    JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(listEmployee);
	    parameters.put("TABLE_DATA_SOURCE", datasource);
	    JasperPrint jasperPrint = JasperFillManager.fillReport(
	            jasperReport,
	            parameters,
	            new JREmptyDataSource(1)
	        );
	    return JasperExportManager.exportReportToPdf(jasperPrint);
	 }
	 
	 

}
