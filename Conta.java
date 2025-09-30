package conta_bancaria;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public abstract class Conta {
    private final int numero;
    private final String titular;
    protected BigDecimal saldo;

    public Conta(int numero, String titular, BigDecimal saldoInicial) {
        this.numero = numero;
        this.titular = titular;
        this.saldo = saldoInicial == null ? BigDecimal.ZERO : saldoInicial;
    }

    public int getNumero() { return numero; }
    public String getTitular() { return titular; }
    public BigDecimal getSaldo() { return saldo; }

    public void depositar(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor de depósito deve ser maior que zero.");
        }
        saldo = saldo.add(valor);
    }

    
    public boolean sacar(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0) return false;
        if (saldo.compareTo(valor) >= 0) {
            saldo = saldo.subtract(valor);
            return true;
        }
        return false;
    }

    public abstract void aplicarTaxa();

    protected String formatMoney(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(value);
    }

    @Override
    public String toString() {
        return String.format("Conta #%d - Titular: %s - Saldo: %s", numero, titular, formatMoney(saldo));
    }
}
