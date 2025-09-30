package conta_bancaria;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Terminal {
    private static final Scanner scanner = new Scanner(System.in);
    private static final BancoDeDados banco = new BancoDeDados();

    public static void main(String[] args) {
        boolean rodando = true;
        while (rodando) {
            mostrarMenu();
            String opc = scanner.nextLine().trim();
            switch (opc) {
                case "1" -> criarConta();
                case "2" -> listarContas();
                case "3" -> realizarTransferencia();
                case "4" -> depositar();
                case "5" -> sacar();
                case "6" -> aplicarTaxas();
                case "0" -> { rodando = false; System.out.println("Saindo... Obrigado."); }
                default -> System.out.println("Opção inválida. Tente novamente.");
            }
            System.out.println();
        }
    }

    private static void mostrarMenu() {
        System.out.println("=== Core Banking v4 - Terminal ===");
        System.out.println("1. Criar nova conta (Corrente / Poupança)");
        System.out.println("2. Listar todas as contas");
        System.out.println("3. Realizar transferência (Interna / Externa)");
        System.out.println("4. Depositar");
        System.out.println("5. Sacar");
        System.out.println("6. Aplicar taxas/juros em todas as contas");
        System.out.println("0. Sair");
        System.out.print("Escolha: ");
    }

    private static void criarConta() {
        System.out.print("Tipo (1-Corrente / 2-Poupança): ");
        String t = scanner.nextLine().trim();
        System.out.print("Nome do titular: ");
        String nome = scanner.nextLine().trim();
        System.out.print("Depósito inicial (ex: 1000.00): ");
        BigDecimal deposito = parseDecimalOrZero(scanner.nextLine());

        int numero = banco.gerarNumero();
        if (t.equals("1")) {
            System.out.print("Limite do cheque especial (ex: 500.00): ");
            BigDecimal limite = parseDecimalOrZero(scanner.nextLine());
            ContaCorrente cc = new ContaCorrente(numero, nome, deposito, limite);
            banco.adicionarConta(cc);
            System.out.println("Conta Corrente criada: " + cc);
        } else if (t.equals("2")) {
            System.out.print("Taxa de juros mensal (ex: 0.005 para 0.5%): ");
            BigDecimal juros = parseDecimalOrZero(scanner.nextLine());
            ContaPoupanca cp = new ContaPoupanca(numero, nome, deposito, juros);
            banco.adicionarConta(cp);
            System.out.println("Conta Poupança criada: " + cp);
        } else {
            System.out.println("Tipo inválido. Operação cancelada.");
        }
    }

    private static void listarContas() {
        List<Conta> lista = banco.listarContas();
        if (lista.isEmpty()) {
            System.out.println("Nenhuma conta cadastrada.");
            return;
        }
        System.out.println("== Contas cadastradas ==");
        for (Conta c : lista) {
            System.out.println(c.toString());
        }
    }

    private static void realizarTransferencia() {
        System.out.print("1-Interna  2-Externa: ");
        String op = scanner.nextLine().trim();
        if (op.equals("1")) {
            System.out.print("Número da conta de origem: ");
            int origem = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Número da conta de destino: ");
            int destino = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Valor (ex: 100.00): ");
            BigDecimal valor = parseDecimalOrZero(scanner.nextLine());
            boolean ok = banco.transferirInterno(origem, destino, valor);
            System.out.println(ok ? "Transferência interna realizada com sucesso." : "Falha na transferência interna.");
        } else if (op.equals("2")) {
            System.out.print("Número da conta de origem: ");
            int origem = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Identificador do destino externo (PIX/TED): ");
            String dest = scanner.nextLine().trim();
            System.out.print("Valor (ex: 100.00): ");
            BigDecimal valor = parseDecimalOrZero(scanner.nextLine());
            boolean ok = banco.transferirExterno(origem, dest, valor);
            System.out.println(ok ? "Transferência externa simulada (débito efetuado)." : "Falha na transferência externa.");
        } else {
            System.out.println("Opção inválida.");
        }
    }

    private static void depositar() {
        try {
            System.out.print("Número da conta: ");
            int num = Integer.parseInt(scanner.nextLine().trim());
            Optional<Conta> oc = banco.buscarPorNumero(num);
            if (oc.isEmpty()) { System.out.println("Conta não encontrada."); return; }
            System.out.print("Valor para depositar: ");
            BigDecimal v = parseDecimalOrZero(scanner.nextLine());
            oc.get().depositar(v);
            System.out.println("Depósito realizado. Novo saldo: " + oc.get().getSaldo());
        } catch (Exception e) {
            System.out.println("Erro no depósito: " + e.getMessage());
        }
    }

    private static void sacar() {
        try {
            System.out.print("Número da conta: ");
            int num = Integer.parseInt(scanner.nextLine().trim());
            Optional<Conta> oc = banco.buscarPorNumero(num);
            if (oc.isEmpty()) { System.out.println("Conta não encontrada."); return; }
            System.out.print("Valor para sacar: ");
            BigDecimal v = parseDecimalOrZero(scanner.nextLine());
            boolean ok = oc.get().sacar(v);
            System.out.println(ok ? "Saque realizado. Novo saldo: " + oc.get().getSaldo() : "Saque recusado (fundos insuficientes).");
        } catch (Exception e) {
            System.out.println("Erro no saque: " + e.getMessage());
        }
    }

    private static void aplicarTaxas() {
        banco.aplicarTaxasEmTodasContas();
        System.out.println("Taxas/juros aplicados a todas as contas.");
    }

    private static BigDecimal parseDecimalOrZero(String s) {
        try {
            String cleaned = s.trim().replace(',', '.');
            if (cleaned.isEmpty()) return BigDecimal.ZERO;
            return new BigDecimal(cleaned);
        } catch (Exception e) { return BigDecimal.ZERO; }
    }
}
