package ar.serviciotecnico.dto;

import java.util.List;

public record AlertaResponse(
    List<String> admin,
    List<String> tecnico,
    List<String> recepcion
) {}
