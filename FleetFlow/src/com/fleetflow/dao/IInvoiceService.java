
package com.fleetflow.dao;

import java.util.List;
import com.fleetflow.entity.Invoice;

public interface IInvoiceService {

    Invoice getInvoiceById(int invoiceId);

    List<Invoice> getAllInvoices();

    void generateInvoice(Invoice invoice);

    void updateInvoice(Invoice invoice);

    void deleteInvoice(int invoiceId);

    double calculateTotalAmount(int rentalId);

    double calculateLateFee(int rentalId);
}
