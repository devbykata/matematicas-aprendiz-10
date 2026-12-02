package co.sena.adso.porcentajes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PorcentajesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void ivaCorrecto() throws Exception {
        mockMvc.perform(post("/api/porcentajes/iva")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"base":10050,"tarifa":19}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.iva").value(1910))
                .andExpect(jsonPath("$.total").value(11960))
                .andExpect(jsonPath("$.compatibilidad").doesNotExist());
    }

    @Test
    void descuentoCorrecto() throws Exception {
        mockMvc.perform(post("/api/porcentajes/descuento")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"precio":85000,"porcentaje":12.5}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descuento").value(10625))
                .andExpect(jsonPath("$.precioFinal").value(74375));
    }

    @Test
    void tarifaInvalida() throws Exception {
        mockMvc.perform(post("/api/porcentajes/iva")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"base":10050,"tarifa":10}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("TARIFA_INVALIDA"));
    }

    @Test
    void baseNegativa() throws Exception {
        mockMvc.perform(post("/api/porcentajes/iva")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"base":-5000,"tarifa":19}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("FUERA_DE_RANGO"));
    }

    @Test
    void tarifaFaltante() throws Exception {
        mockMvc.perform(post("/api/porcentajes/iva")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"base":10050}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    void descuentoFueraDeRango() throws Exception {
        mockMvc.perform(post("/api/porcentajes/descuento")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"precio":85000,"porcentaje":110}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("FUERA_DE_RANGO"));
    }

    @Test
    void porcentajeFaltante() throws Exception {
        mockMvc.perform(post("/api/porcentajes/descuento")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"precio":85000}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    void tipoIncorrecto() throws Exception {
        mockMvc.perform(post("/api/porcentajes/iva")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"base":"10050","tarifa":19}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    void baseMaximaPermitida() throws Exception {
        mockMvc.perform(post("/api/porcentajes/iva")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"base":10000000000,"tarifa":19}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.iva").value(1900000000L))
                .andExpect(jsonPath("$.total").value(11900000000L));
    }

    @Test
    void descuentoDelCienPorCiento() throws Exception {
        mockMvc.perform(post("/api/porcentajes/descuento")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"precio":85000,"porcentaje":100}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descuento").value(85000))
                .andExpect(jsonPath("$.precioFinal").value(0));
    }
}