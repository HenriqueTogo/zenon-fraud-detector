package br.com.zenon.fraud;

import java.math.BigDecimal;

public class Main {

    static void main() {

        Transaction firstTransaction = new Transaction(
                1L, TransactionType.PAYMENT, new BigDecimal("9839.64"),
                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155", BigDecimal.ZERO, BigDecimal.ZERO),
                false, false
        );

        Transaction secondTransaction = new Transaction(
                743L, TransactionType.CASH_OUT, new BigDecimal("850002.52"),
                new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), BigDecimal.ZERO),
                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                true, false
        );

        IO.println(firstTransaction);
        IO.println(secondTransaction);

    }

}
