package com.travelmate.dao;

import com.travelmate.entity.Customer;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** JDBC service for the customer table. */
public class CustomerService extends AbstractJdbcService implements ICustomerService {
    public CustomerService() { super("Customer"); }
    @Override public Customer getCustomerById(int customerId) throws SQLException {
        Map<String,Object> r = repository.findById("Customer", customerId);
        return r.isEmpty() ? null : toCustomer(r);
    }
    @Override public List<Customer> getAllCustomers() throws SQLException {
        List<Customer> result = new ArrayList<>();
        for (Map<String,Object> r : repository.findAll("Customer")) result.add(toCustomer(r));
        return result;
    }
    @Override public int addCustomer(Customer c) throws SQLException {
        if (c == null) throw new IllegalArgumentException("Customer cannot be null.");
        return repository.insert("Customer", Map.of("FirstName", c.getFirstName(), "LastName", c.getLastName(),
            "Email", c.getEmail(), "PassportNumber", c.getPassportNumber()));
    }
    @Override public boolean updateCustomer(Customer c) throws SQLException {
        if (c == null) return false;
        return repository.update("Customer", c.getCustomerID(), Map.of("FirstName", c.getFirstName(), "LastName", c.getLastName(),
            "Email", c.getEmail(), "PassportNumber", c.getPassportNumber()));
    }
    @Override public boolean deleteCustomer(int customerId) throws SQLException { return repository.delete("Customer", customerId); }
    private Customer toCustomer(Map<String,Object> r) {
        return new Customer((Integer)r.get("CustomerID"), (String)r.get("FirstName"), (String)r.get("LastName"),
            (String)r.get("Email"), (String)r.get("PassportNumber"));
    }
}
