package com.uniajc.modelo;

public class GrupoDetalle {
    private final int idGrupo;
    private final String materia;
    private final String docente;
    private final String aula;
    private final String horario;

    public GrupoDetalle(int idGrupo, String materia, String docente, String aula, String horario) {
        this.idGrupo = idGrupo;
        this.materia = materia;
        this.docente = docente;
        this.aula = aula;
        this.horario = horario;
    }

    public int getIdGrupo() { return idGrupo; }
    public String getMateria() { return materia; }
    public String getDocente() { return docente; }
    public String getAula() { return aula; }
    public String getHorario() { return horario; }

    @Override
    public String toString() {
        return "#" + idGrupo + " - " + materia + " | " + docente + " | " + aula + " | " + horario;
    }
}