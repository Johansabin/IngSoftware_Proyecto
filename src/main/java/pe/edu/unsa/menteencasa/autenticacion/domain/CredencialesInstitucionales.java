package pe.edu.unsa.menteencasa.autenticacion.domain;

import java.util.Objects;

public final class CredencialesInstitucionales {
    private final String codigoUniversitario;
    private final String hashContrasena;

    public CredencialesInstitucionales(String codigoUniversitario, String hashContrasena) {
        if (codigoUniversitario == null || codigoUniversitario.isBlank()) {
            throw new IllegalArgumentException("El código universitario no puede estar vacío.");
        }
        if (hashContrasena == null || hashContrasena.isBlank()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        }
        this.codigoUniversitario = codigoUniversitario.trim();
        this.hashContrasena = hashContrasena;
    }

    public boolean esCodigoValido() {
        return this.codigoUniversitario.matches("^\\d{8}$");
    }

    public void validarFormato() {
        if (!esCodigoValido()) {
            throw new IllegalArgumentException("El código universitario debe tener exactamente 8 dígitos numéricos.");
        }
    }

    public String getCodigoUniversitario() { return codigoUniversitario; }
    public String getHashContrasena() { return hashContrasena; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CredencialesInstitucionales that)) return false;
        return codigoUniversitario.equals(that.codigoUniversitario) && hashContrasena.equals(that.hashContrasena);
    }

    @Override
    public int hashCode() { return Objects.hash(codigoUniversitario, hashContrasena); }

    @Override
    public String toString() {
        return "CredencialesInstitucionales{codigoUniversitario='" + codigoUniversitario + "', hashContrasena='[PROTECTED]'}";
    }
}
