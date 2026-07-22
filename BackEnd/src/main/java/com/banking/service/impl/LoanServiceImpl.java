package com.banking.service.impl;

import com.banking.dto.LoanDTO;
import com.banking.entity.Customer;
import com.banking.entity.Loan;
import com.banking.enums.LoanStatus;
import com.banking.enums.LoanType;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.LoanNotFoundException;
import com.banking.repository.CustomerRepository;
import com.banking.repository.LoanRepository;
import com.banking.service.LoanService;
import com.banking.util.LoanMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;

    public LoanServiceImpl(LoanRepository loanRepository, CustomerRepository customerRepository) {
        this.loanRepository = loanRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public LoanDTO applyLoan(LoanDTO loanDTO) {
        Customer customer = customerRepository.findByCustomerId(loanDTO.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + loanDTO.getCustomerId()));

        double interestRate = getInterestRateForType(loanDTO.getLoanType());

        String uniqueLoanId = "LOAN" + String.format("%06d", (int) (Math.random() * 1000000));
        while (loanRepository.findByLoanId(uniqueLoanId).isPresent()) {
            uniqueLoanId = "LOAN" + String.format("%06d", (int) (Math.random() * 1000000));
        }

        Loan loan = Loan.builder()
                .loanId(uniqueLoanId)
                .amount(loanDTO.getAmount())
                .interestRate(interestRate)
                .durationMonths(loanDTO.getDurationMonths())
                .loanType(loanDTO.getLoanType())
                .status(LoanStatus.PENDING)
                .appliedDate(LocalDateTime.now())
                .customer(customer)
                .build();

        Loan saved = loanRepository.save(loan);
        return LoanMapper.toDTO(saved);
    }

    @Override
    public LoanStatus getLoanStatus(String loanId) {
        Loan loan = loanRepository.findByLoanId(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with ID: " + loanId));
        return loan.getStatus();
    }

    @Override
    public List<LoanDTO> getLoanHistory(String customerId) {
        if (!customerRepository.existsByCustomerId(customerId)) {
            throw new CustomerNotFoundException("Customer not found with ID: " + customerId);
        }
        return loanRepository.findByCustomerCustomerId(customerId).stream()
                .map(LoanMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<LoanDTO> getLoanHistoryForCustomerUsername(String username) {
        return loanRepository.findByCustomerUserUsername(username).stream()
                .map(LoanMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Double calculateEMI(Double principal, Double annualRate, Integer durationMonths) {
        double monthlyRate = (annualRate / 12) / 100;
        // Formula: EMI = [P x R x (1+R)^N]/[(1+R)^N-1]
        double emi = (principal * monthlyRate * Math.pow(1 + monthlyRate, durationMonths)) /
                (Math.pow(1 + monthlyRate, durationMonths) - 1);
        return Math.round(emi * 100.0) / 100.0;
    }

    private double getInterestRateForType(LoanType type) {
        return switch (type) {
            case HOME -> 8.5;
            case PERSONAL -> 12.0;
            case EDUCATION -> 7.0;
            case VEHICLE -> 9.0;
            case GOLD -> 6.5;
        };
    }
}
