package conta_bancaria;

import java.math.BigDecimal;

public class ContaPoupanca extends Conta {
    private final BigDecimal taxaJurosMensal; 

    public ContaPoupanca(int numero, String titular, BigDecimal saldoInicial, BigDecimal taxaJurosMensal) {
        super(numero, titular, saldoInicial);
        this.taxaJurosMensal = taxaJurosMensal == null ? BigDecimal.ZERO : taxaJurosMensal;
    }

    @Override
    public void aplicarTaxa() {
        BigDecimal rendimento = getSaldo().multiply(taxaJurosMensal);
        saldo = saldo.add(rendimento);
    }

    @Override
    public String toString() {
        return String.format("ContaPoupanca #%d - Titular: %s - Saldo: %s - Juros/mês: %s",
                getNumero(), getTitular(), formatMoney(getSaldo()), taxaJurosMensal.toPlainString());
    }
}
