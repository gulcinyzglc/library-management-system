package com.library.model;

import com.library.exception.InvalidDataException;
import com.library.exception.InvalidPaymentException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FineAccountTest {

    private FineAccount account;

    @BeforeEach
    void setUp() {
        account = new FineAccount();
    }

    @Test
    void getBalance_newAccount_returnsZero() {

        assertEquals(
                new BigDecimal("0.00"),
                account.getBalance()
        );
    }

    @Test
    void charge_validAmount_increasesBalance() {

        account.charge(new BigDecimal("15.00"));

        assertEquals(
                new BigDecimal("15.00"),
                account.getBalance()
        );
    }

    @Test
    void charge_multipleFines_accumulatesBalance() {

        account.charge(new BigDecimal("10.00"));
        account.charge(new BigDecimal("5.00"));

        assertEquals(
                new BigDecimal("15.00"),
                account.getBalance()
        );
    }

    @Test
    void charge_zeroAmount_keepsBalanceUnchanged() {

        account.charge(BigDecimal.ZERO);

        assertEquals(
                new BigDecimal("0.00"),
                account.getBalance()
        );
    }

    @Test
    void charge_negativeAmount_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> account.charge(
                        new BigDecimal("-5.00")
                )
        );
    }

    @Test
    void charge_nullAmount_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> account.charge(null)
        );
    }

    @Test
    void charge_invalidPrecision_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> account.charge(
                        new BigDecimal("1.001")
                )
        );
    }

    @Test
    void pay_partialAmount_reducesBalance() {

        account.charge(new BigDecimal("15.00"));

        account.pay(new BigDecimal("5.00"));

        assertEquals(
                new BigDecimal("10.00"),
                account.getBalance()
        );
    }

    @Test
    void pay_fullAmount_clearsBalance() {

        account.charge(new BigDecimal("15.00"));

        account.pay(new BigDecimal("15.00"));

        assertEquals(
                new BigDecimal("0.00"),
                account.getBalance()
        );
    }

    @Test
    void pay_negativeAmount_throwsInvalidPaymentException() {

        assertThrows(
                InvalidPaymentException.class,
                () -> account.pay(
                        new BigDecimal("-1.00")
                )
        );
    }

    @Test
    void pay_zeroAmount_throwsInvalidPaymentException() {

        assertThrows(
                InvalidPaymentException.class,
                () -> account.pay(BigDecimal.ZERO)
        );
    }

    @Test
    void pay_nullAmount_throwsInvalidPaymentException() {

        assertThrows(
                InvalidPaymentException.class,
                () -> account.pay(null)
        );
    }

    @Test
    void pay_excessAmount_throwsInvalidPaymentException() {

        account.charge(new BigDecimal("10.00"));

        assertThrows(
                InvalidPaymentException.class,
                () -> account.pay(
                        new BigDecimal("11.00")
                )
        );
    }

    @Test
    void pay_invalidPrecision_throwsInvalidPaymentException() {

        account.charge(new BigDecimal("10.00"));

        assertThrows(
                InvalidPaymentException.class,
                () -> account.pay(
                        new BigDecimal("1.001")
                )
        );
    }

    @Test
    void pay_invalidPayment_preservesBalance() {

        account.charge(new BigDecimal("10.00"));

        assertThrows(
                InvalidPaymentException.class,
                () -> account.pay(
                        new BigDecimal("20.00")
                )
        );

        assertEquals(
                new BigDecimal("10.00"),
                account.getBalance()
        );
    }
}
