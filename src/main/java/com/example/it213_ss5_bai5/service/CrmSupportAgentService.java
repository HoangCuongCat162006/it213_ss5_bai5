package com.example.it213_ss5_bai5.service;

import com.example.it213_ss5_bai5.dto.*;
import org.springframework.stereotype.Service;

@Service
public class CrmSupportAgentService {
    private final ChatMemoryService memory;
    private final CrmToolService tools;

    public CrmSupportAgentService(ChatMemoryService memory, CrmToolService tools) { this.memory = memory; this.tools = tools; }

    public ChatResponse chat(ChatRequest request) {
        memory.append(request.conversationId(), "USER", request.message());
        String customerId = memory.getCustomerId(request.conversationId());
        if (customerId == null) {
            String answer = "Để tra cứu và áp dụng voucher, bạn vui lòng cung cấp mã khách hàng (ví dụ KH888) hoặc số điện thoại đã đăng ký.";
            memory.append(request.conversationId(), "ASSISTANT", answer);
            return new ChatResponse(request.conversationId(), answer, null, extractInvoice(request.message()), null, false);
        }
        String invoiceId = extractInvoice(request.message());
        if (invoiceId == null) {
            String answer = "Mình đã nhận diện khách hàng " + customerId + ". Bạn vui lòng cung cấp mã hóa đơn cần áp dụng voucher.";
            memory.append(request.conversationId(), "ASSISTANT", answer);
            return new ChatResponse(request.conversationId(), answer, customerId, null, null, false);
        }
        // Tool chaining: output Tool 1 is inspected, then its best voucher becomes Tool 2 input.
        GetVouchersResponse vouchers = tools.getCustomerVouchers(new GetVouchersRequest(customerId));
        if (!vouchers.success() || vouchers.vouchers().isEmpty()) return response(request, vouchers.message(), customerId, invoiceId, null, false);
        VoucherDto best = vouchers.vouchers().stream().max((a, b) -> a.discountPercent().compareTo(b.discountPercent())).orElseThrow();
        ApplyVoucherResponse applied = tools.applyVoucherToInvoice(new ApplyVoucherRequest(invoiceId, best.code()));
        String answer = applied.success()
                ? "Đã áp dụng mã " + best.code() + " (giảm " + best.discountPercent().stripTrailingZeros().toPlainString() + "%) vào hóa đơn " + invoiceId + "."
                : "Mình đã tìm thấy mã " + best.code() + " nhưng chưa thể áp dụng: " + applied.message();
        return response(request, answer, customerId, invoiceId, best.code(), applied.success());
    }

    private ChatResponse response(ChatRequest r, String answer, String customerId, String invoiceId, String code, boolean success) {
        memory.append(r.conversationId(), "ASSISTANT", answer);
        return new ChatResponse(r.conversationId(), answer, customerId, invoiceId, code, success);
    }

    private String extractInvoice(String text) {
        var matcher = java.util.regex.Pattern.compile("\\bHD[A-Z0-9]+\\b", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(text);
        return matcher.find() ? matcher.group().toUpperCase() : null;
    }
}
