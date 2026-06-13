package br.com.zenon;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {

    static void main(String[] args) {
        Locale locale = args.length > 0 ? Locale.of(args[0]): Locale.of("en");
        TransactionReport transactionReport;
        try {
            transactionReport = new TransactionReport();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        ResourceBundle bundle = ResourceBundle.getBundle("report", locale);

        NumberFormat integerFormatter = NumberFormat.getIntegerInstance(locale);

        NumberFormat currencyFormatter = DecimalFormat.getCurrencyInstance(locale);
        currencyFormatter.setCurrency(Currency.getInstance("USD"));

        long totalLinhas = transactionReport.getTotalLinhas();
        long totalFraudes = transactionReport.getTotalFraudes();
        BigDecimal totalTransacionado = transactionReport.getTotalTransacionado();
        String totalLinhasFormatado = integerFormatter.format(totalLinhas);
        String totalFraudesFormatado = integerFormatter.format(totalFraudes);
        String totalTransacionadoFormatado = currencyFormatter.format(totalTransacionado);

        IO.println(bundle.getString("label.total.transactions") + ": " + totalLinhasFormatado);
        IO.println(bundle.getString("label.total.frauds") + ": " + totalFraudesFormatado);
        IO.println(bundle.getString("label.total.amount") + ": " + totalTransacionadoFormatado);
    }

}
