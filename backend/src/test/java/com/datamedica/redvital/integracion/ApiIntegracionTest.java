package com.datamedica.redvital.integracion;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Pruebas de integración de la API REST con la base H2 y los datos iniciales. */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "redvital.evidencias.directorio=target/evidencias-test")
class ApiIntegracionTest {

    @Autowired
    private MockMvc mvc;

    private String tokenAdmin;

    @BeforeEach
    void iniciarSesion() throws Exception {
        tokenAdmin = login("admin@redvital.pe", "RedVital2025!");
    }

    private String login(String email, String password) throws Exception {
        String json = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(json, "$.token");
    }

    @Test
    @DisplayName("POST /auth/login con contraseña incorrecta responde 401 con Problem Details")
    void loginInvalido() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@redvital.pe\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Credenciales inválidas"));
    }

    @Test
    @DisplayName("Sin token la API responde 401")
    void sinToken() throws Exception {
        mvc.perform(get("/api/v1/ranking")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /hospitales lista los 14 hospitales de Lima")
    void listaHospitales() throws Exception {
        mvc.perform(get("/api/v1/hospitales").header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(14)));
    }

    @Test
    @DisplayName("GET /ranking devuelve los hospitales en orden descendente de índice")
    void ranking() throws Exception {
        mvc.perform(get("/api/v1/ranking").header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(14)))
                .andExpect(jsonPath("$[0].posicion").value(1))
                .andExpect(jsonPath("$[0].semaforo").value("ROJO"));
    }

    @Test
    @DisplayName("GET /hospitales/{id}/indice devuelve el índice y sus variables")
    void indiceDeHospital() throws Exception {
        mvc.perform(get("/api/v1/hospitales/loayza/indice").header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.semaforo").value("ROJO"))
                .andExpect(jsonPath("$.indice", greaterThanOrEqualTo(75.0)))
                .andExpect(jsonPath("$.componentes.R").exists())
                .andExpect(jsonPath("$.pesos.R").value(0.35));
    }

    @Test
    @DisplayName("POST /obras con un CUI duplicado responde 409")
    void cuiDuplicado() throws Exception {
        mvc.perform(post("/api/v1/obras").header("Authorization", tokenAdmin).contentType(MediaType.APPLICATION_JSON)
                        .content(obraJson("CUI-2234891")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("POST /obras registra la obra y responde 201 con Location")
    void registraObra() throws Exception {
        mvc.perform(post("/api/v1/obras").header("Authorization", tokenAdmin).contentType(MediaType.APPLICATION_JSON)
                        .content(obraJson("CUI-9990001")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/obras/obra-")))
                .andExpect(jsonPath("$.estado").value("EN_EJECUCION"));
    }

    @Test
    @DisplayName("POST /obras con datos inválidos responde 400 con el detalle de los campos")
    void obraInvalida() throws Exception {
        mvc.perform(post("/api/v1/obras").header("Authorization", tokenAdmin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cui\":\"123\",\"hospitalId\":\"loayza\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.cui").exists());
    }

    @Test
    @DisplayName("Un funcionario DIRIS no puede registrar obras (RBAC) y recibe 403")
    void funcionarioNoRegistraObras() throws Exception {
        String tokenDiris = login("diris.centro@redvital.pe", "RedVital2025!");
        mvc.perform(post("/api/v1/obras").header("Authorization", tokenDiris).contentType(MediaType.APPLICATION_JSON)
                        .content(obraJson("CUI-9990002")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PATCH /obras/{id}/estado a PARALIZADA genera una alerta (Observer)")
    void paralizarObraGeneraAlerta() throws Exception {
        mvc.perform(patch("/api/v1/obras/obra-011/estado").header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"PARALIZADA\",\"motivo\":\"Abandono del contratista\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PARALIZADA"));

        mvc.perform(get("/api/v1/alertas").param("estado", "pendiente").header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.obraId == 'obra-011' && @.tipo == 'PARALIZACION')]").exists());
    }

    @Test
    @DisplayName("PATCH /alertas/{id} marca la alerta como revisada")
    void revisarAlerta() throws Exception {
        String json = mvc.perform(get("/api/v1/alertas").param("estado", "pendiente").header("Authorization", tokenAdmin))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(json, "$[0].id");
        mvc.perform(patch("/api/v1/alertas/" + id).header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"REVISADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("REVISADA"))
                .andExpect(jsonPath("$.revisadaPor").value("admin@redvital.pe"));
    }

    @Test
    @DisplayName("Expediente: registra una nueva etapa y cierra la anterior")
    void registraEtapa() throws Exception {
        mvc.perform(post("/api/v1/obras/obra-002/expediente/etapas").header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"LICITACION\",\"fechaInicio\":\"" + java.time.LocalDate.now()
                                + "\",\"responsable\":\"OEC MINSA\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.actual").value(true));

        mvc.perform(get("/api/v1/obras/obra-002/expediente/etapas").header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.actual == true)]", hasSize(1)));
    }

    @Test
    @DisplayName("Presupuesto: consulta y actualiza la desviación")
    void presupuesto() throws Exception {
        mvc.perform(put("/api/v1/obras/obra-008/presupuesto").header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"montoAsignado\":1000000,\"montoEjecutado\":800000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.porcentajeEjecucion").value(80.0));
    }

    @Test
    @DisplayName("Mantenimiento: registra una acción y aparece en el historial")
    void mantenimiento() throws Exception {
        mvc.perform(post("/api/v1/obras/obra-004/mantenimientos").header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"PREVENTIVO\",\"descripcion\":\"Revisión de tableros eléctricos\",\"fecha\":\""
                                + java.time.LocalDate.now() + "\",\"costo\":12000}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/obras/obra-004/mantenimientos").header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.descripcion == 'Revisión de tableros eléctricos')]").exists());
    }

    @Test
    @DisplayName("Evidencias: adjunta una imagen (multipart) y rechaza formatos no permitidos")
    void evidencias() throws Exception {
        MockMultipartFile foto = new MockMultipartFile("archivo", "grieta.png", "image/png", new byte[]{1, 2, 3, 4});
        mvc.perform(multipart("/api/v1/obras/obra-001/evidencias").file(foto).param("descripcion", "Grieta en muro")
                        .header("Authorization", tokenAdmin))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombreArchivo").value("grieta.png"));

        MockMultipartFile exe = new MockMultipartFile("archivo", "virus.exe", "application/octet-stream", new byte[]{1});
        mvc.perform(multipart("/api/v1/obras/obra-001/evidencias").file(exe).header("Authorization", tokenAdmin))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Una obra inexistente responde 404 con Problem Details")
    void obraInexistente() throws Exception {
        mvc.perform(get("/api/v1/obras/no-existe").header("Authorization", tokenAdmin))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"));
    }

    @Test
    @DisplayName("GET /recomendaciones prioriza hospitales críticos")
    void recomendaciones() throws Exception {
        mvc.perform(get("/api/v1/recomendaciones").header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].prioridad").value(1))
                .andExpect(jsonPath("$[0].indice", greaterThanOrEqualTo(75.0)));
    }

    private String obraJson(String cui) {
        return "{\"cui\":\"" + cui + "\",\"hospitalId\":\"loayza\",\"tipo\":\"EQUIPAMIENTO\","
                + "\"fechaFinEstimada\":\"2027-06-30\",\"montoAsignado\":2500000,\"montoEjecutado\":0,"
                + "\"contratista\":\"Equipos Médicos SAC\",\"supervisor\":\"Ing. Rosa Díaz\"}";
    }
}
