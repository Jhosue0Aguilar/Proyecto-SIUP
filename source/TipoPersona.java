// Tipos de persona
public enum TipoPersona {
    ESTUDIANTE("Estudiante", "Codigo:", "Carrera:"),
    DOCENTE("Docente", "Codigo:", "Departamento:"),
    EXTERNO("Externo", "Empresa:", "RUC:");

    // Nombre visible
    private final String etiqueta;
    // Primer campo
    private final String etiquetaDato1;
    // Segundo campo
    private final String etiquetaDato2;

    // Constructor del enum
    TipoPersona(String etiqueta, String etiquetaDato1, String etiquetaDato2) {
        this.etiqueta = etiqueta;
        this.etiquetaDato1 = etiquetaDato1;
        this.etiquetaDato2 = etiquetaDato2;
    }

    // Obtiene etiqueta
    public String getEtiqueta() { 
        return etiqueta; 
    }
    // Obtiene etiqueta 1
    public String getEtiquetaDato1() { 
        return etiquetaDato1; 
    }
    // Obtiene etiqueta 2
    public String getEtiquetaDato2() { 
        return etiquetaDato2; 
    }

    // Texto para mostrar
    @Override
    public String toString() { 
        return etiqueta; 
    }
}
