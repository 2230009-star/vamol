package com.example.pantallas;

public class Insumo {
    private int id_ingrediente;              // PK, int, No NULL
    private String nombre;                   // nvarchar(50), No NULL
    private String categoria;                // nvarchar(50), No NULL
    private String unidad_medida;            // nvarchar(50), No NULL
    private String requiere_refrigeracion;   // nvarchar(2), No NULL (ej: "SI"/"NO")
    private int tiempo_vida_util;            // int, No NULL (días)
    private int cantidad_actual;             // int, No NULL
    private int cantidad_minima;             // int, No NULL
    private int cantidad_maxima;             // int, No NULL
    private String es_delicado;              // nvarchar(2), No NULL (ej: "SI"/"NO")
    private int fk_id_compra;                // FK, int, No NULL

}
