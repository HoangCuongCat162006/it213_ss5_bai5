package com.example.it213_ss5_bai5.service;

import com.example.it213_ss5_bai5.dto.*;
import com.example.it213_ss5_bai5.model.Customer;
import com.example.it213_ss5_bai5.model.Invoice;
import com.example.it213_ss5_bai5.model.Voucher;
import com.example.it213_ss5_bai5.repository.CrmRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class CrmToolService {
    private final CrmRepository repository;

    public CrmToolService(CrmRepository repository) { this.repository = repository; }

    @Tool(description = "Tra cứu các voucher còn hạn của một khách hàng trong CRM")
    public GetVouchersResponse getCustomerVouchers(GetVouchersRequest request) {
        if (request == null || request.customerId() == null || request.customerId().isBlank())
            return new GetVouchersResponse(false, "Thiếu mã khách hàng.", null);
        Customer customer = repository.findCustomer(request.customerId().trim().toUpperCase()).orElse(null);
        if (customer == null) return new GetVouchersResponse(false, "Không tìm thấy khách hàng trong CRM.", null);
        var valid = customer.vouchers().stream().filter(v -> v.isValidOn(LocalDate.now()))
                .map(v -> new VoucherDto(v.code(), v.description(), v.discountPercent(), v.expiryDate())).toList();
        return new GetVouchersResponse(true, valid.isEmpty() ? "Khách hàng không có voucher còn hạn." : "Tra cứu voucher thành công.", valid);
    }

    @Tool(description = "Áp dụng voucher vào hóa đơn đặt phòng nếu hóa đơn chưa thanh toán")
    public ApplyVoucherResponse applyVoucherToInvoice(ApplyVoucherRequest request) {
        if (request == null || isBlank(request.invoiceId()) || isBlank(request.voucherCode()))
            return new ApplyVoucherResponse(false, "Thiếu mã hóa đơn hoặc mã voucher.", null, null);
        Invoice invoice = repository.findInvoice(request.invoiceId().trim()).orElse(null);
        if (invoice == null) return new ApplyVoucherResponse(false, "Không tìm thấy hóa đơn.", request.invoiceId(), request.voucherCode());
        if (invoice.paid()) return new ApplyVoucherResponse(false, "Không thể áp dụng voucher: hóa đơn đã được thanh toán.", invoice.invoiceId(), request.voucherCode());
        Customer customer = repository.findCustomer(invoice.customerId()).orElse(null);
        if (customer == null) return new ApplyVoucherResponse(false, "Không tìm thấy chủ hóa đơn trong CRM.", invoice.invoiceId(), request.voucherCode());
        Voucher voucher = customer.vouchers().stream().filter(v -> v.code().equalsIgnoreCase(request.voucherCode())).findFirst().orElse(null);
        if (voucher == null || !voucher.isValidOn(LocalDate.now()))
            return new ApplyVoucherResponse(false, "Voucher không tồn tại hoặc đã hết hạn.", invoice.invoiceId(), request.voucherCode());
        repository.saveInvoice(invoice.withVoucher(voucher.code()));
        return new ApplyVoucherResponse(true, "Áp dụng voucher thành công.", invoice.invoiceId(), voucher.code());
    }

    private boolean isBlank(String value) { return value == null || value.isBlank(); }
}
