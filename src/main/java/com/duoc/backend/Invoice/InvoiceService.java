package com.duoc.backend.Invoice;

import com.duoc.backend.Care.Care;
import com.duoc.backend.Care.CareRepository;
import com.duoc.backend.Medication.Medication;
import com.duoc.backend.Medication.MedicationRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private MedicationRepository medicationRepository;

    @Autowired
    private CareRepository careRepository;

    public Iterable<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id).orElse(null);
    }

    public Invoice saveInvoice(Invoice invoice) {

        // Validar medicamentos
        List<Medication> medications = StreamSupport.stream(
                medicationRepository.findAllById(
                        invoice.getMedications().stream()
                                .map(Medication::getId)
                                .collect(Collectors.toList()))
                        .spliterator(),
                false).collect(Collectors.toList());

        // Validar servicios
        List<Care> cares = StreamSupport.stream(
                careRepository.findAllById(
                        invoice.getCares().stream()
                                .map(Care::getId)
                                .collect(Collectors.toList()))
                        .spliterator(),
                false).collect(Collectors.toList());

        // Calcular costos
        double totalCares = cares.stream()
                .mapToDouble(Care::getCost)
                .sum();

        double totalMedications = medications.stream()
                .mapToDouble(Medication::getCost)
                .sum();

        double additional = invoice.getAdditionalCharges() != null ? invoice.getAdditionalCharges() : 0;

        double total = totalCares + totalMedications + additional;

        invoice.setTotalCost(total);

        return invoiceRepository.save(invoice);
    }

    public void deleteInvoice(Long id) {
        invoiceRepository.deleteById(id);
    }
}