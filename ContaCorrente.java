package conta_bancaria;

import java.math.BigDecimal;

public class ContaCorrente extends Conta {
    private final BigDecimal limiteChequeEspecial;
    private final BigDecimal taxaManutencao = new BigDecimal("10.00"); 

    public ContaCorrente(int numero, String titular, BigDecimal saldoInicial, BigDecimal limiteChequeEspecial) {
        super(numero, titular, saldoInicial);
        this.limiteChequeEspecial = limiteChequeEspecial == null ? BigDecimal.ZERO : limiteChequeEspecial;
    }

    public BigDecimal getLimiteChequeEspecial() { return limiteChequeEspecial; }

    @Override
    public boolean sacar(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0) return false;
        BigDecimal disponivel = saldo.add(limiteChequeEspecial);
        if (disponivel.compareTo(valor) >= 0) {
            saldo = saldo.subtract(valor);
            return true;
        }
        return false;
    }

    @Override
    public void aplicarTaxa() {
        saldo = saldo.subtract(taxaManutencao);
    }

    @Override
    public String toString() {
        return String.format("ContaCorrente #%d - Titular: %s - Saldo: %s - Limite: %s",
                getNumero(), getTitular(), formatMoney(getSaldo()), formatMoney(limiteChequeEspecial));
    }
}
