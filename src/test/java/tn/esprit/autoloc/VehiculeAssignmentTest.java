package tn.esprit.autoloc;

import jakarta.validation.Validation;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.parser.PartTree;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.Repository.IAgenceRepository;
import tn.esprit.autoloc.Repository.IVehiculeRepository;
import tn.esprit.autoloc.Services.IEquipmentService;
import tn.esprit.autoloc.Services.IReservationService;
import tn.esprit.autoloc.Services.IVehiculeServices;
import tn.esprit.autoloc.Services.Impls.VehiculeServices;
import tn.esprit.autoloc.Web.Controller.VehiculeController;
import tn.esprit.autoloc.Web.Controller.VehiculeRestController;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.Web.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.Web.exception.*;
import tn.esprit.autoloc.Web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Aucun contexte Spring Boot, aucune connexion JDBC, aucune modification de données.
class VehiculeAssignmentTest {
    private final VehiculeMapper mapper = Mappers.getMapper(VehiculeMapper.class);
    private final IVehiculeRepository vehicles = mock(IVehiculeRepository.class);
    private final IAgenceRepository agencies = mock(IAgenceRepository.class);
    private final VehiculeServices service = new VehiculeServices(
            vehicles, agencies, mock(IEquipmentService.class), mapper);

    private VehiculeRequestDTO request() {
        return new VehiculeRequestDTO("120TU1001", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("90.00"), 1L);
    }

    @Test
    void generatedMapperHandlesIdsAgencyAndEquipment() {
        Vehicule vehicle = mapper.toEntity(request());
        assertNull(vehicle.getIdVehicule());
        assertEquals(StatutVehicule.DISPONIBLE, vehicle.getStatut());
        assertNull(mapper.toDto(vehicle).agenceNom());
        assertEquals(List.of(), mapper.toDto(vehicle).equipements());
        vehicle.setEquipements(new ArrayList<>());
        assertEquals(List.of(), mapper.toDto(vehicle).equipements());

        Agence agency = new Agence();
        agency.setNom("Tunis Centre");
        Equipement equipment = new Equipement();
        equipment.setLibelle("GPS");
        vehicle.setIdVehicule(12L);
        vehicle.setAgence(agency);
        vehicle.setEquipements(List.of(equipment));
        assertEquals(12L, mapper.toDto(vehicle).id());
        assertEquals("Tunis Centre", mapper.toDto(vehicle).agenceNom());
        assertEquals(List.of("GPS"), mapper.toDto(vehicle).equipements());
        assertEquals(12L, mapper.toResumeDtoList(List.of(vehicle)).get(0).id());
    }

    @Test
    void createResolvesAgencyAndSynchronizesAssociation() {
        Agence agency = new Agence();
        agency.setNom("Tunis Centre");
        when(agencies.findById(1L)).thenReturn(Optional.of(agency));
        when(vehicles.save(any(Vehicule.class))).thenAnswer(invocation -> {
            Vehicule vehicle = invocation.getArgument(0);
            vehicle.setIdVehicule(12L);
            return vehicle;
        });
        var response = service.create(request());
        assertEquals(12L, response.id());
        assertEquals("Tunis Centre", response.agenceNom());
        assertEquals(StatutVehicule.DISPONIBLE, response.statut());
        assertSame(agency, agency.getVehicules().get(0).getAgence());
    }

    @Test
    void createRejectsDuplicateAndMissingAgency() {
        when(vehicles.existsByImmatriculation("120TU1001")).thenReturn(true);
        assertThrows(DuplicateImmatriculationException.class, () -> service.create(request()));
        verify(vehicles, never()).save(any());
        verifyNoInteractions(agencies);
        when(vehicles.existsByImmatriculation("120TU1001")).thenReturn(false);
        when(agencies.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.create(request()));
        verify(vehicles, never()).save(any());
    }

    @Test
    void detailUsesFetchQueryAndReportsMissingVehicle() {
        Vehicule vehicle = mapper.toEntity(request());
        vehicle.setIdVehicule(12L);
        when(vehicles.findByIdAvecEquipements(12L)).thenReturn(Optional.of(vehicle));
        assertEquals(12L, service.findById(12L).id());
        when(vehicles.findByIdAvecEquipements(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
        verify(vehicles, never()).findById(any());
    }

    @Test
    void requestValidationCoversAllFields() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertTrue(validator.validate(request()).isEmpty());
            var invalid = new VehiculeRequestDTO("INVALID", " ", "x".repeat(31),
                    null, BigDecimal.ZERO, null);
            Set<String> fields = validator.validate(invalid).stream()
                    .map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet());
            assertEquals(Set.of("immatriculation", "marque", "modele", "categorie",
                    "tarifJournalier", "agenceId"), fields);
        }
    }

    @Test
    void routesCoexistAndReturnExpectedStatuses() throws Exception {
        IVehiculeServices services = mock(IVehiculeServices.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new VehiculeRestController(services),
                        new VehiculeController(services, mock(IReservationService.class)))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/vehicules")).andExpect(status().isOk());
        mvc.perform(get("/Vehicules/getAll")).andExpect(status().isOk());
        mvc.perform(get("/vehicules/recherche/categories/CITADINE,SUV")).andExpect(status().isOk());
        verify(services).findByCategorieIn(List.of(CategorieVehicule.CITADINE, CategorieVehicule.SUV));
        String json = """
                {"immatriculation":"120TU1001","marque":"Peugeot","modele":"208",
                 "categorie":"CITADINE","tarifJournalier":90,"agenceId":1}
                """;
        mvc.perform(post("/vehicules").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mvc.perform(post("/vehicules").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.immatriculation").exists())
                .andExpect(jsonPath("$.agenceId").exists());
        when(services.findById(99L)).thenThrow(new ResourceNotFoundException("Véhicule introuvable"));
        mvc.perform(get("/vehicules/99")).andExpect(status().isNotFound());
        when(services.create(any())).thenThrow(new DuplicateImmatriculationException("120TU1001"));
        mvc.perform(post("/vehicules").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void allTenDerivedQueriesResolveEntityProperties() {
        List<String> names = List.of("findByMarque", "findByCategorieAndStatut",
                "findByTarifJournalierBetweenOrderByTarifJournalierAsc",
                "findByModeleContainingIgnoreCase", "findByCategorieIn", "existsByImmatriculation",
                "countByStatut", "findTop3ByOrderByTarifJournalierAsc", "findByAgence_IdAgence",
                "findByAgenceIsNull");
        names.forEach(name -> assertDoesNotThrow(() -> new PartTree(name, Vehicule.class), name));
    }

    @Test
    void allEightJpqlQueriesParseWithoutDatabaseAccess() {
        Configuration configuration = new Configuration();
        for (Class<?> entity : List.of(Vehicule.class, Agence.class, Equipement.class,
                Reservation.class, Client.class, Contrat.class, Paiement.class,
                Employe.class, Maintenance.class)) {
            configuration.addAnnotatedClass(entity);
        }
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
        configuration.setProperty("hibernate.boot.allow_jdbc_metadata_access", "false");
        configuration.setProperty("hibernate.hbm2ddl.auto", "none");
        configuration.setProperty("jakarta.persistence.validation.mode", "none");
        try (var factory = configuration.buildSessionFactory(); var session = factory.openSession()) {
            int count = 0;
            for (var method : IVehiculeRepository.class.getDeclaredMethods()) {
                Query query = method.getAnnotation(Query.class);
                if (query != null) {
                    Class<?> resultType = method.getName().equals("compterParAgence")
                            ? tn.esprit.autoloc.Web.dto.NbVehiculesAgenceDTO.class : Vehicule.class;
                    assertDoesNotThrow(() -> session.createQuery(query.value(), resultType), method.getName());
                    count++;
                }
            }
            assertEquals(8, count);
        }
    }
}
