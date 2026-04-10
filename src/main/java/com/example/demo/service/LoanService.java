package com.example.demo.service;

import com.example.demo.model.Loan;
import com.example.demo.repository.LoanRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoanService {

    private final LoanRepository repo;

    public LoanService(LoanRepository repo) {
        this.repo = repo;
    }

    public Loan applyLoan(Loan loan) {

        loan.setStatus("Pending");

        return repo.save(loan);
    }

    public List<Loan> getLoans() {

        return repo.findAll();
    }
}