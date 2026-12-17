package com.remin.propiedad;

public final class PropiedadEnums {

    private PropiedadEnums() {
    }

    public enum TipoPropiedad { CASA, DEPARTAMENTO }

    public enum Moneda { ARS, USD }

    public enum Operacion { VENTA, ALQUILER }

    public enum EstadoPropiedad { ACTIVA, ARCHIVADA, VENDIDA }

    public enum OrdenCatalogo { RECIENTES, PRECIO_DESC, PRECIO_ASC }
}
