package br.edu.hotelaria.service;

import org.junit.jupiter.api.extension.*;

public class RegistroExecucao implements BeforeTestExecutionCallback, TestWatcher {
    public void beforeTestExecution(ExtensionContext c) {
        System.out.println("\n[INICIO] " + c.getDisplayName());
    }
    public void testSuccessful(ExtensionContext c) {
        System.out.println("[APROVADO] " + c.getDisplayName());
    }
    public void testFailed(ExtensionContext c, Throwable erro) {
        System.out.println("[REPROVADO] " + c.getDisplayName() + " | " + erro);
        erro.printStackTrace(System.out);
    }
    public void testAborted(ExtensionContext c, Throwable motivo) {
        System.out.println("[BLOQUEADO] " + c.getDisplayName() + " | " + motivo.getMessage());
    }
}
