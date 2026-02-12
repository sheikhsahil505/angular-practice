package com.crud_angular.controller;

import com.crud_angular.exception.ResourceNotFoundException;
import com.crud_angular.model.Address;
import com.crud_angular.model.Employee;
import com.crud_angular.repository.EmployeeRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/")
@CrossOrigin(origins = "http://localhost:4200")
public class EmployeeController {

    private final EmployeeRepository employeeRepository;

    public EmployeeController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // get all employees
    @GetMapping("/employees")
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // create employee rest api

    @PostMapping("/employees")
    public ResponseEntity<?> createEmployee(@Valid @RequestBody Employee employee, BindingResult bindingResult) {

        // Step 1: Handle validation errors
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errors.put("error", error.getDefaultMessage());
            }
            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        // Step 2: Check email uniqueness
        if (employeeRepository.findByEmailId(employee.getEmailId()).isPresent()) {
            Map<String, String> errors = new HashMap<>();
            errors.put("error", "Employee with email id already exists");
            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        // Step 3: Save employee
        Employee savedEmployee = employeeRepository.save(employee);
        return new ResponseEntity<>(savedEmployee, HttpStatus.CREATED);
    }

    // get employee by id rest api
    @GetMapping("/employees/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not exist with id :" + id));
        System.out.println(employee.toString());
        return ResponseEntity.ok(employee);
    }

    // update employee rest api
    @PutMapping("/employees/{id}")
    public ResponseEntity<?> updateEmployee(@Valid @RequestBody Employee employeePayload, @PathVariable Long id, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errors.put("error", error.getDefaultMessage());
            }
            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        // Step 2: Check email uniqueness
        if (employeeRepository.findByEmailId(employeePayload.getEmailId()).isPresent() && employeeRepository.findByEmailId(employeePayload.getEmailId()).get().getId() != id) {
            Map<String, String> errors = new HashMap<>();
            errors.put("error", "Employee with email id already exists");
            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }
        Employee existingEmployee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        // Update basic fields
        existingEmployee.setFirstName(employeePayload.getFirstName());
        existingEmployee.setLastName(employeePayload.getLastName());
        existingEmployee.setEmailId(employeePayload.getEmailId());

        // Synchronize addresses
        List<Address> incomingAddresses = employeePayload.getAddress();
        List<Address> existingAddresses = existingEmployee.getAddress();

        Map<Long, Address> incomingAddressMap = incomingAddresses.stream().filter(addr -> addr.getId() != 0).collect(Collectors.toMap(Address::getId, addr -> addr));

        // 1. Remove addresses not present in the incoming payload
        existingAddresses.removeIf(existingAddr -> existingAddr.getId() != 0 && !incomingAddressMap.containsKey(existingAddr.getId()));

        // 2. Update existing or add new addresses
        for (Address newAddr : incomingAddresses) {
            if (newAddr.getId() != 0) {
                // Try to update an existing address
                Optional<Address> match = existingAddresses.stream().filter(addr -> addr.getId() == (newAddr.getId())).findFirst();
                if (match.isPresent()) {
                    Address addrToUpdate = match.get();
                    addrToUpdate.setStreet(newAddr.getStreet());
                    addrToUpdate.setCity(newAddr.getCity());
                    addrToUpdate.setState(newAddr.getState());
                    addrToUpdate.setZip(newAddr.getZip());
                    addrToUpdate.setCountry(newAddr.getCountry());
                } else {
                    // ID not found in existing list; treat as new
                    newAddr.setEmployee(existingEmployee);
                    existingAddresses.add(newAddr);
                }
            } else {
                // New address with no ID
                newAddr.setEmployee(existingEmployee);
                existingAddresses.add(newAddr);
            }
        }

        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return ResponseEntity.ok(updatedEmployee);
    }


    // delete employee rest api
    @DeleteMapping("/employees/{id}")
    public ResponseEntity<Map<String, Boolean>> deleteEmployee(@PathVariable Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not exist with id :" + id));

        employeeRepository.delete(employee);
        Map<String, Boolean> response = new HashMap<>();
        response.put("deleted", Boolean.TRUE);
        return ResponseEntity.ok(response);
    }
}