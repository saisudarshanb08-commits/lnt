package com.lnt.logistics.service;

import com.lnt.logistics.entity.Customer;
import com.lnt.logistics.exception.BusinessValidationException;
import com.lnt.logistics.exception.ResourceNotFoundException;
import com.lnt.logistics.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Customer getCustomerByCode(String code) {
        return customerRepository.findByCustomerCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with code: " + code));
    }

    public Customer createCustomer(Customer customer) {
        if (customerRepository.existsByCustomerCode(customer.getCustomerCode())) {
            throw new BusinessValidationException("Customer with code '" + customer.getCustomerCode() + "' already exists.");
        }
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Long id, Customer updated) {
        Customer existing = getCustomerById(id);
        if (!existing.getCustomerCode().equalsIgnoreCase(updated.getCustomerCode()) &&
                customerRepository.existsByCustomerCode(updated.getCustomerCode())) {
            throw new BusinessValidationException("Customer code '" + updated.getCustomerCode() + "' is already in use.");
        }
        existing.setCustomerCode(updated.getCustomerCode());
        existing.setName(updated.getName());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setCustomerType(updated.getCustomerType());
        return customerRepository.save(existing);
    }

    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        try {
            customerRepository.delete(customer);
        } catch (Exception e) {
            throw new BusinessValidationException("Cannot delete customer ID " + id + " because active shipments reference this customer.");
        }
    }

    @Transactional(readOnly = true)
    public List<Customer> searchCustomers(String query) {
        if (query == null || query.trim().isEmpty()) {
            return customerRepository.findAll();
        }
        return customerRepository.findByNameContainingIgnoreCaseOrCustomerCodeContainingIgnoreCase(query, query);
    }
}
