package pe.edu.unsa.menteencasa.comun;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

class AutorizacionRequestHelperTest {

    @AfterEach
    void limpiarContexto() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void sinContextoHttp_permiteEjecucionYRetornaVacios() {
        RequestContextHolder.resetRequestAttributes();
        UUID cualquiera = UUID.randomUUID();

        assertTrue(AutorizacionRequestHelper.obtenerUsuarioAutenticadoId().isEmpty());
        assertTrue(AutorizacionRequestHelper.obtenerRolAutenticado().isEmpty());
        assertDoesNotThrow(() -> AutorizacionRequestHelper.verificarPropietario(cualquiera));
        assertDoesNotThrow(() -> AutorizacionRequestHelper.verificarRol("PSICOLOGO"));
        assertDoesNotThrow(() -> AutorizacionRequestHelper.verificarPropietarioYRol(cualquiera, "PSICOLOGO"));
    }

    @Test
    void conContextoHttpSinAtributosJwt_permiteEjecucion() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        UUID cualquiera = UUID.randomUUID();

        assertTrue(AutorizacionRequestHelper.obtenerUsuarioAutenticadoId().isEmpty());
        assertTrue(AutorizacionRequestHelper.obtenerRolAutenticado().isEmpty());
        assertDoesNotThrow(() -> AutorizacionRequestHelper.verificarPropietario(cualquiera));
        assertDoesNotThrow(() -> AutorizacionRequestHelper.verificarRol("ESTUDIANTE"));
        assertDoesNotThrow(() -> AutorizacionRequestHelper.verificarPropietarioYRol(cualquiera, "ESTUDIANTE"));
    }

    @Test
    void verificarPropietario_coincidePermite_distintoLanzaAccesoDenegado() {
        UUID autenticadoId = UUID.randomUUID();
        UUID otroId = UUID.randomUUID();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, autenticadoId);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        assertEquals(autenticadoId, AutorizacionRequestHelper.obtenerUsuarioAutenticadoId().orElseThrow());
        assertDoesNotThrow(() -> AutorizacionRequestHelper.verificarPropietario(autenticadoId));
        assertThrows(AccesoDenegadoException.class, () -> AutorizacionRequestHelper.verificarPropietario(otroId));
        assertThrows(AccesoDenegadoException.class, () -> AutorizacionRequestHelper.verificarPropietario(null));
    }

    @Test
    void verificarRol_caseInsensitiveYRechazaRolIncorrectoOAusenteConContextoJwt() {
        UUID autenticadoId = UUID.randomUUID();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, autenticadoId);
        request.setAttribute(AutorizacionRequestHelper.ATTR_ROL, "psicologo");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        assertEquals("psicologo", AutorizacionRequestHelper.obtenerRolAutenticado().orElseThrow());
        assertDoesNotThrow(() -> AutorizacionRequestHelper.verificarRol("PSICOLOGO"));
        assertThrows(AccesoDenegadoException.class, () -> AutorizacionRequestHelper.verificarRol("ESTUDIANTE"));

        MockHttpServletRequest sinRolPeroConJwt = new MockHttpServletRequest();
        sinRolPeroConJwt.setAttribute(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, autenticadoId);
        assertThrows(AccesoDenegadoException.class,
                () -> AutorizacionRequestHelper.verificarRol(sinRolPeroConJwt, "PSICOLOGO"));
    }

    @Test
    void verificarPropietarioYRol_exigeAmbosCuandoHayContextoJwt() {
        UUID propietarioId = UUID.randomUUID();
        UUID otroId = UUID.randomUUID();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(AutorizacionRequestHelper.ATTR_ESTUDIANTE_ID, propietarioId);
        request.setAttribute(AutorizacionRequestHelper.ATTR_ROL, "PSICOLOGO");

        assertDoesNotThrow(() -> AutorizacionRequestHelper.verificarPropietarioYRol(request, propietarioId, "PSICOLOGO"));
        assertThrows(AccesoDenegadoException.class,
                () -> AutorizacionRequestHelper.verificarPropietarioYRol(request, otroId, "PSICOLOGO"));
        assertThrows(AccesoDenegadoException.class,
                () -> AutorizacionRequestHelper.verificarPropietarioYRol(request, propietarioId, "ESTUDIANTE"));

        MockHttpServletRequest soloRol = new MockHttpServletRequest();
        soloRol.setAttribute(AutorizacionRequestHelper.ATTR_ROL, "PSICOLOGO");
        assertThrows(AccesoDenegadoException.class,
                () -> AutorizacionRequestHelper.verificarPropietarioYRol(soloRol, propietarioId, "PSICOLOGO"));
    }
}
