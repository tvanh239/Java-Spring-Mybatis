package com.vietanh.emp.controller;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpHeaders;

import com.vietanh.emp.config.PagedResult;
import com.vietanh.emp.dto.EmployeeDto;
import com.vietanh.emp.service.EmployeeService;

import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/api/employees")
@CrossOrigin("*")
public class EmployeeController {
	private EmployeeService employeeService;
	
	@PostMapping
	public ResponseEntity<EmployeeDto> create(@RequestBody EmployeeDto employeeDto){
		EmployeeDto savedEmployee = employeeService.create(employeeDto);
		return new ResponseEntity<>(savedEmployee,HttpStatus.CREATED);
	}
	
	@GetMapping(params = "!page")
	public ResponseEntity<List<EmployeeDto>> getAllEmployees(){
        List<EmployeeDto> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }
	
	@GetMapping("{id}")
    public ResponseEntity<EmployeeDto> getEmployeeById(@PathVariable("id") Long EmployeeId) {
        EmployeeDto employeeDto = employeeService.getEmployeeById(EmployeeId);
        return ResponseEntity.ok(employeeDto);
    }
	
	@PutMapping("{id}")
    public ResponseEntity<EmployeeDto> updateEmployee(@PathVariable("id") Long employeeId, @RequestBody EmployeeDto updateemployeeDto) {
        EmployeeDto employeedto = employeeService.updateEmployee(employeeId, updateemployeeDto);
        return ResponseEntity.ok(employeedto);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable("id") Long EmployeeId) {
        employeeService.deleteEmployee(EmployeeId);
        return ResponseEntity.ok("Employee deleted successfully");
    }
    
    @GetMapping(value="{id}/report", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getReport(@PathVariable("id") Long EmployeeId) {
    	try {
    		EmployeeDto employeeDto = employeeService.getEmployeeById(EmployeeId);
    		byte[] pdfBytes = employeeService.getReport(EmployeeId);
    		String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
    		String filename = String.format("Employee_%d_%s.pdf", employeeDto.getId(), timestamp);
    		HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.add("Content-Disposition", "inline; filename=" + filename);
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
		}
		catch(Exception e) {
			e.printStackTrace();
			return new ResponseEntity<byte[]>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
    }
    
    @GetMapping(value="/report", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getTableReport(@RequestParam(defaultValue = "") String keyword,@RequestParam(defaultValue = "1") int page){
    	try {
	    	byte[] pdfBytes = employeeService.getTableReport(keyword,page);
	    	String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
			String filename = String.format("Employee_List_%s.pdf", timestamp);
			HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_PDF);
	        headers.add("Content-Disposition", "inline; filename=" + filename);
	        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    	}
        catch(Exception e) {
			e.printStackTrace();
			return new ResponseEntity<byte[]>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
    }
    
    @GetMapping(params = "page")
    public ResponseEntity<PagedResult<EmployeeDto>> getEmployeesPage(@RequestParam(defaultValue = "1") int page) {
    	PagedResult<EmployeeDto> result = employeeService.getEmployeesPage(page);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/search")
    public ResponseEntity<PagedResult<EmployeeDto>> searchEmployeesPage( @RequestParam String keyword, @RequestParam(defaultValue = "1") int page) {
        PagedResult<EmployeeDto> result = employeeService.searchEmployeesPage(keyword, page);
        return ResponseEntity.ok(result);
    }

	
	
}
