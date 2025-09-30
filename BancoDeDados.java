package conta_bancaria;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;


public class BancoDeDados {
private final List<Conta> contas = new ArrayList<>();
private final AtomicInteger contador = new AtomicInteger(1000);


public int gerarNumero() { return contador.getAndIncrement(); }


public void adicionarConta(Conta c) {
contas.add(c);
}


public List<Conta> listarContas() {
return new ArrayList<>(contas);
}


public Optional<Conta> buscarPorNumero(int numero) {
return contas.stream().filter(c -> c.getNumero() == numero).findFirst();
}


public boolean transferirInterno(int origem, int destino, BigDecimal valor) {
if (valor.compareTo(BigDecimal.ZERO) <= 0) return false;
Optional<Conta> o1 = buscarPorNumero(origem);
Optional<Conta> o2 = buscarPorNumero(destino);
if (o1.isEmpty() || o2.isEmpty()) return false;
Conta c1 = o1.get();
Conta c2 = o2.get();


synchronized (this) {
boolean sucesso = c1.sacar(valor);
if (!sucesso) return false;
c2.depositar(valor);
return true;
}
}


public boolean transferirExterno(int origem, String destinoExterno, BigDecimal valor) {
if (valor.compareTo(BigDecimal.ZERO) <= 0) return false;
Optional<Conta> o1 = buscarPorNumero(origem);
if (o1.isEmpty()) return false;
Conta c1 = o1.get();


synchronized (this) {
boolean sucesso = c1.sacar(valor);
if (!sucesso) return false;

System.out.printf("Transferência externa efetuada: R$%s enviada de Conta #%d para '%s' (simulada).\n",
valor.setScale(2), origem, destinoExterno);
return true;
}
}


public void aplicarTaxasEmTodasContas() {
for (Conta c : contas) {
c.aplicarTaxa();
}
}
}