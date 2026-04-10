package com.example.demo.controller;

import com.example.demo.model.Loan;
import com.example.demo.repository.LoanRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lender")
@CrossOrigin(origins="http://localhost:5173")
public class LenderController {

    private final LoanRepository repo;

    public LenderController(LoanRepository repo) {
        this.repo = repo;
    }

    // ================= GET PENDING LOANS =================

    @GetMapping("/applications")
    public List<Loan> getPendingLoans() {

        return repo.findByStatus("PENDING");

    }

    // ================= APPROVE LOAN WITH EMI =================

    @PostMapping("/approve/{id}")
    public Loan approveLoan(
            @PathVariable Long id,
            @RequestBody Map<String, Double> body) {

        Loan loan =
            repo.findById(id)
            .orElseThrow();

        Double interestRate =
            body.get("interestRate");

        Double principal =
            loan.getAmount();

        Integer months =
            loan.getTenureMonths();

        Double monthlyRate =
            interestRate / 12 / 100;

        // EMI Calculation

        Double emi =
            (principal * monthlyRate *
            Math.pow(1 + monthlyRate, months)) /
            (Math.pow(1 + monthlyRate, months) - 1);

        loan.setInterestRate(
            interestRate);

        loan.setEmiAmount(
            emi);

        loan.setRemainingMonths(
            months);

        loan.setRemainingBalance(
            principal);

        loan.setStatus("APPROVED");

        return repo.save(loan);
    }

    // ================= PAY EMI =================

    @PostMapping("/pay-emi/{id}")
    public Loan payEmi(
            @PathVariable Long id) {

        Loan loan =
            repo.findById(id)
            .orElseThrow();

        if (loan.getRemainingMonths() > 0) {

            loan.setRemainingMonths(
                loan.getRemainingMonths() - 1
            );

            loan.setRemainingBalance(
                loan.getRemainingBalance()
                - loan.getEmiAmount()
            );

        }

        if (loan.getRemainingMonths() == 0) {

            loan.setStatus("COMPLETED");

        }

        return repo.save(loan);
    }

}