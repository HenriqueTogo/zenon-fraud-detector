package br.com.zenon;

import java.io.IOException;

public class ReportMain {

    static void main() {
        TransactionReport transactionReport;
        try {
            transactionReport = new TransactionReport();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        IO.println("Total de linhas: " + transactionReport.getTotalLinhas());
        IO.println("Total de fraudes: " + transactionReport.getTotalFraudes());
        IO.println("Valor total tansacionado: " + transactionReport.getTotalTransacionado());
    }

}
