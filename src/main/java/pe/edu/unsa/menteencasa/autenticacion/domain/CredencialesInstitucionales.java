package pe.edu.unsa.menteencasa.autenticacion.domain;

public record CredencialesInstitucionales(String codigoUniversitario, String hashContrasena) {
    public CredencialesInstitucionales {
        if (codigoUniversitario == null || codigoUniversitario.isBlank()) {
            throw new IllegalArgumentException("El código universitario no puede estar vacío.");
        }
        if (hashContrasena == null || hashContrasena.isBlank()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        }
        codigoUniversitario = codigoUniversitario.trim();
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
    public String toString() {
        return "CredencialesInstitucionales{codigoUniversitario='" + codigoUniversitario + "', hashContrasena='[PROTECTED]'}";
    }
}
