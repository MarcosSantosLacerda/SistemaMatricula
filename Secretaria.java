package com.universidade.matriculas.model;

public class Secretaria extends Usuario {
    private String setor = "Secretaria Acadêmica";

    @Override public Papel getPapel() { return Papel.SECRETARIA; }
    public String getSetor() { return setor; }
    public void setSetor(String setor) { this.setor = setor; }
}
