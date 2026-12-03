package co.sena.adso.combos.exception;

import org.springframework.http.HttpStatus;

public class SimuladorException extends RuntimeException {

    private final String codigo;
    private final HttpStatus estado;

    public SimuladorException(
            String codigo,
            String mensaje,
            HttpStatus estado) {

        super(mensaje);
        this.codigo = codigo;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public HttpStatus getEstado() {
        return estado;
    }
}