package com.datamedica.redvital.iam.domain.model.aggregates;

import com.datamedica.redvital.iam.domain.model.valueobjects.Rol;
import jakarta.persistence.*;

/** Usuario del sistema: funcionario del MINSA o de una DIRIS. */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "nombre_completo", nullable = false, length = 120)
    private String nombreCompleto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Rol rol;

    @Column(length = 30)
    private String diris;

    private boolean activo = true;

    protected Usuario() {
    }

    public Usuario(String email, String passwordHash, String nombreCompleto, Rol rol, String diris) {
        this.email = email.toLowerCase();
        this.passwordHash = passwordHash;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.diris = diris;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getNombreCompleto() { return nombreCompleto; }
    public Rol getRol() { return rol; }
    public String getDiris() { return diris; }
    public boolean isActivo() { return activo; }
}
