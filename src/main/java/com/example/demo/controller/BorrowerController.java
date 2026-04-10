package com.example.demo.controller;

import com.example.demo.model.Loan;
import com.example.demo.repository.LoanRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrower")
@CrossOrigin(origins="http://localhost:5173")
public class BorrowerController {

    private final LoanRepository repo;

    public BorrowerController(LoanRepository repo) {
        this.repo = repo;
    }

    // ================= APPLY LOAN =================

    @PostMapping("/application")
    public Loan applyLoan(
            @RequestBody Loan loan) {

        loan.setStatus("PENDING");

        return repo.save(loan);
    }

    // ================= GET BORROWER LOANS =================

    @GetMapping("/my-loans")
    public List<Loan> getMyLoans() {

        return repo.findAll();

    }

    // ================= PAY EMI =================

    @PostMapping("/pay-emi/{id}")
    public Loan payEmi(
            @PathVariable Long id) {

        Loan loan =
            repo.findById(id)
            .orElseThrow();

        // Reduce remaining months

        if (loan.getRemainingMonths() > 0) {

            loan.setRemainingMonths(
                loan.getRemainingMonths() - 1
            );

            // Reduce balance

            double balance =
                loan.getRemainingBalance()
                - loan.getEmiAmount();

            loan.setRemainingBalance(
                balance
            );

        }

        // If finished

        if (loan.getRemainingMonths() == 0) {

            loan.setStatus("COMPLETED");

        }

        return repo.save(loan);
    }

}