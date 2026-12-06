package com.cadastro.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(name = "dia_aniversario", nullable = false)
    private Integer diaAniversario;

    @Column(name = "mes_aniversario", nullable = false)
    private Integer mesAniversario;

    public Usuario() {
    }

    public Usuario(String nome, Integer diaAniversario, Integer mesAniversario) {
        this.nome = nome;
        this.diaAniversario = diaAniversario;
        this.mesAniversario = mesAniversario;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getDiaAniversario() {
        return diaAniversario;
    }

    public void setDiaAniversario(Integer diaAniversario) {
        this.diaAniversario = diaAniversario;
    }

    public Integer getMesAniversario() {
        return mesAniversario;
    }

    public void setMesAniversario(Integer mesAniversario) {
        this.mesAniversario = mesAniversario;
    }
}
