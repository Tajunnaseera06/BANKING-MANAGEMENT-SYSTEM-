package com.banking.repository;

import com.banking.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionId(String transactionId);
    List<Transaction> findBySourceAccountAccountNumberOrDestinationAccountAccountNumberOrderByTimestampDesc(String sourceAccount, String destinationAccount);
    List<Transaction> findFirst10BySourceAccountAccountNumberOrDestinationAccountAccountNumberOrderByTimestampDesc(String sourceAccount, String destinationAccount);
    List<Transaction> findBySourceAccountCustomerUserUsernameOrDestinationAccountCustomerUserUsernameOrderByTimestampDesc(String senderUsername, String receiverUsername);
}
