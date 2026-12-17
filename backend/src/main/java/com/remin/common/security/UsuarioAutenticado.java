package com.remin.common.security;

import com.remin.empleado.Enums.Rol;

/** Principal autenticado extraído del JWT y validado contra BD. */
public record UsuarioAutenticado(Long id, String username, Rol rol) {
}
