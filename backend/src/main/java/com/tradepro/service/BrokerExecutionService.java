package com.tradepro.service;
import org.springframework.stereotype.Service;
/**
 * Intentionally fails closed. Implement a broker-specific adapter only after account approval,
 * official API onboarding, OAuth/session security, idempotency, reconciliation and compliance review.
 */
@Service public class BrokerExecutionService {
 public void submitRealOrder(){throw new IllegalStateException("REAL_TRADING_NOT_CONFIGURED: no broker adapter is enabled. Paper trading remains available.");}
}
