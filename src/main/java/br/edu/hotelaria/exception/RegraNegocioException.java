package br.edu.hotelaria.exception;

public class RegraNegocioException extends RuntimeException {
    private final String codigo;
    public RegraNegocioException(String codigo, String mensagem) {
        super(codigo + ": " + mensagem);
        this.codigo = codigo;
    }
    public String getCodigo() { return codigo; }
}
