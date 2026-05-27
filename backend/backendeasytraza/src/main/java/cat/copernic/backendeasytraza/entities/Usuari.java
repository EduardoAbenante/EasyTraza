/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.backendeasytraza.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 *
 * @author eduab
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Usuari {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    @NotBlank
    private String nomUsuari;

    private Boolean esAdmin = false;

    @Email
    @NotBlank
    @Column(unique = true)
    private String email;

    @NotBlank
    private String password;

    @Lob
    private byte[] foto;

    public Usuari(String nomUsuari, boolean esAdmin) {
        this.nomUsuari = nomUsuari;
        this.esAdmin = esAdmin;
    }

    public Usuari(String nomUsuari, boolean esAdmin, String email, String password) {
        this.nomUsuari = nomUsuari;
        this.esAdmin = esAdmin;
        this.email = email;
        this.password = password;
    }
}