package com.nowakpawel.secureledger.utility;


import java.math.BigDecimal;

public record TransferRequest(Long fromId, Long toId, BigDecimal amount) {
}
