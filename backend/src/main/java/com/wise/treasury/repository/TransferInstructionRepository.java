package com.wise.treasury.repository;

import com.wise.treasury.entity.TransferInstruction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransferInstructionRepository extends JpaRepository<TransferInstruction, Long> {
    Optional<TransferInstruction> findByTransferReference(String transferReference);
}
