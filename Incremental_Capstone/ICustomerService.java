package com.travelmate.dao;
import com.travelmate.entity.Customer;
import java.sql.SQLException;
import java.util.List;
public interface ICustomerService {
    Customer getCustomerById(int customerId) throws SQLException;
    List<Customer> getAllCustomers() throws SQLException;
    int addCustomer(Customer customer) throws SQLException;
    boolean updateCustomer(Customer customer) throws SQLException;
    boolean deleteCustomer(int customerId) throws SQLException;
}
