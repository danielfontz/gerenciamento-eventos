package com.danielfontz.gerenciamento_eventos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class ApiKey {

    private @Id @GeneratedValue Long id;

    @Column(nullable = false, length = 100)
    private String proprietario;

    @Column(unique = true, nullable = false)
    private String chave;

    @Column(nullable = false, length = 20)
    private String nivelAcesso = "USER";

    private boolean ativa = true;

    private LocalDateTime criadaEm = LocalDateTime.now();

    public ApiKey() {}

    public ApiKey(String proprietario, String chave, String nivelAcesso) {
        this.proprietario = proprietario;
        this.chave = chave;
        this.nivelAcesso = nivelAcesso;
        this.ativa = true;
        this.criadaEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProprietario() { return proprietario; }
    public void setProprietario(String proprietario) { this.proprietario = proprietario; }
    public String getChave() { return chave; }
    public void setChave(String chave) { this.chave = chave; }
    public String getNivelAcesso() { return nivelAcesso; }
    public void setNivelAcesso(String nivelAcesso) { this.nivelAcesso = nivelAcesso; }
    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }
}
