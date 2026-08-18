package com.example.it213_ss5_bai5.repository;

import com.example.it213_ss5_bai5.model.Customer;
import com.example.it213_ss5_bai5.model.Invoice;
import com.example.it213_ss5_bai5.model.Voucher;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class CrmRepository {
    private final Map<String, Customer> customers = new ConcurrentHashMap<>();
    private final Map<String, Invoice> invoices = new ConcurrentHashMap<>();

    public CrmRepository() {
        customers.put("KH888", new Customer("KH888", "0909000888", List.of(
                new Voucher("VIP20", "Ưu đãi thành viên VIP", BigDecimal.valueOf(20), LocalDate.now().plusDays(30)),
                new Voucher("WELCOME10", "Ưu đãi chào mừng", BigDecimal.valueOf(10), LocalDate.now().plusDays(30))
        )));
        invoices.put("HD999", new Invoice("HD999", "KH888", false, null));
        invoices.put("HD_PAID", new Invoice("HD_PAID", "KH888", true, null));
    }

    public Optional<Customer> findCustomer(String id) { return Optional.ofNullable(customers.get(id)); }
    public Optional<Invoice> findInvoice(String id) { return Optional.ofNullable(invoices.get(id)); }
    public void saveInvoice(Invoice invoice) { invoices.put(invoice.invoiceId(), invoice); }
}
