package com.inno.business.auth.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import com.inno.business.auth.application.CheckIdentifiantUseCaseImpl;
import com.inno.business.auth.application.GetCurrentUserUseCaseImpl;
import com.inno.business.auth.application.LoginUseCaseImpl;
import com.inno.business.auth.application.RegisterUseCaseImpl;
import com.inno.business.auth.domain.port.in.CheckIdentifiantUseCase;
import com.inno.business.auth.domain.port.in.GetCurrentUserUseCase;
import com.inno.business.auth.domain.port.in.LoginUseCase;
import com.inno.business.auth.domain.port.in.RegisterUseCase;
import com.inno.business.auth.domain.port.out.CompanyRepositoryPort;
import com.inno.business.auth.domain.port.out.FileStoragePort;
import com.inno.business.auth.domain.port.out.PasswordEncoderPort;
import com.inno.business.auth.domain.port.out.PasswordVerifierPort;
import com.inno.business.auth.domain.port.out.TokenGeneratorPort;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringCompanyRepository;
import com.inno.business.management.activite.application.CreateActiviteUseCaseImpl;
import com.inno.business.management.activite.application.DeleteActiviteUseCaseImpl;
import com.inno.business.management.activite.application.GetActivitesUseCaseImpl;
import com.inno.business.management.activite.application.UpdateActiviteUseCaseImpl;
import com.inno.business.management.activite.domain.port.in.CreateActiviteUseCase;
import com.inno.business.management.activite.domain.port.in.DeleteActiviteUseCase;
import com.inno.business.management.activite.domain.port.in.GetActivitesUseCase;
import com.inno.business.management.activite.domain.port.in.UpdateActiviteUseCase;
import com.inno.business.management.activite.domain.port.out.ActiviteRepositoryPort;
import com.inno.business.management.beneficiaire.application.CreateBeneficiaireUseCaseImpl;
import com.inno.business.management.beneficiaire.application.DeleteBeneficiaireUseCaseImpl;
import com.inno.business.management.beneficiaire.application.ExportBeneficiairesUseCaseImpl;
import com.inno.business.management.beneficiaire.application.GetBeneficiairesUseCaseImpl;
import com.inno.business.management.beneficiaire.application.ImportBeneficiairesUseCaseImpl;
import com.inno.business.management.beneficiaire.application.UpdateBeneficiaireUseCaseImpl;
import com.inno.business.management.beneficiaire.domain.port.in.CreateBeneficiaireUseCase;
import com.inno.business.management.beneficiaire.domain.port.in.DeleteBeneficiaireUseCase;
import com.inno.business.management.beneficiaire.domain.port.in.ExportBeneficiairesUseCase;
import com.inno.business.management.beneficiaire.domain.port.in.GetBeneficiairesUseCase;
import com.inno.business.management.beneficiaire.domain.port.in.ImportBeneficiairesUseCase;
import com.inno.business.management.beneficiaire.domain.port.in.UpdateBeneficiaireUseCase;
import com.inno.business.management.beneficiaire.domain.port.out.BeneficiaireRepositoryPort;
import com.inno.business.management.beneficiaire.infrastructure.adapter.out.persistence.SpringBeneficiaireRepository;
import com.inno.business.management.companie.application.AssignManagerUseCaseImpl;
import com.inno.business.management.companie.application.ChangeManagerPasswordUseCaseImpl;
import com.inno.business.management.companie.application.CreateManagerUseCaseImpl;
import com.inno.business.management.companie.application.CreateSocieteUseCaseImpl;
import com.inno.business.management.companie.application.DeleteManagerUseCaseImpl;
import com.inno.business.management.companie.application.DeleteSocieteUseCaseImpl;
import com.inno.business.management.companie.application.GetSocietesUseCaseImpl;
import com.inno.business.management.companie.application.UpdateManagerUseCaseImpl;
import com.inno.business.management.companie.application.UpdateSocieteUseCaseImpl;
import com.inno.business.management.companie.domain.ports.in.AssignManagerUseCase;
import com.inno.business.management.companie.domain.ports.in.ChangeManagerPasswordUseCase;
import com.inno.business.management.companie.domain.ports.in.CreateManagerUseCase;
import com.inno.business.management.companie.domain.ports.in.CreateSocieteUseCase;
import com.inno.business.management.companie.domain.ports.in.DeleteManagerUseCase;
import com.inno.business.management.companie.domain.ports.in.DeleteSocieteUseCase;
import com.inno.business.management.companie.domain.ports.in.GetSocietesUseCase;
import com.inno.business.management.companie.domain.ports.in.UpdateManagerUseCase;
import com.inno.business.management.companie.domain.ports.in.UpdateSocieteUseCase;
import com.inno.business.management.companie.domain.ports.out.ManagerRepositoryPort;
import com.inno.business.management.companie.domain.ports.out.SocieteRepositoryPort;
import com.inno.business.management.importplanification.application.ImportPlanificationUseCaseImpl;
import com.inno.business.management.importplanification.domain.port.in.ImportPlanificationUseCase;
import com.inno.business.management.planification.application.CancelPlanificationUseCaseImpl;
import com.inno.business.management.planification.application.CreatePlanificationUseCaseImpl;
import com.inno.business.management.planification.application.GetPlanificationsUseCaseImpl;
import com.inno.business.management.planification.application.GetShiftsForDateUseCaseImpl;
import com.inno.business.management.planification.domain.port.in.CancelPlanificationUseCase;
import com.inno.business.management.planification.domain.port.in.CreatePlanificationUseCase;
import com.inno.business.management.planification.domain.port.in.GetPlanificationsUseCase;
import com.inno.business.management.planification.domain.port.in.GetShiftsForDateUseCase;
import com.inno.business.management.planification.domain.port.out.PlanificationRepositoryPort;
/* --- DÉSACTIVÉ (classes absentes sur dev) ---
import com.inno.business.management.importplanification.application.ImportPlanificationUseCaseImpl;
import com.inno.business.management.importplanification.domain.port.in.ImportPlanificationUseCase;
import com.inno.business.management.planification.application.CancelPlanificationUseCaseImpl;
import com.inno.business.management.planification.application.CreatePlanificationUseCaseImpl;
import com.inno.business.management.planification.application.GetPlanificationsUseCaseImpl;
import com.inno.business.management.planification.application.GetShiftsForDateUseCaseImpl;
import com.inno.business.management.planification.domain.port.in.CancelPlanificationUseCase;
import com.inno.business.management.planification.domain.port.in.CreatePlanificationUseCase;
import com.inno.business.management.planification.domain.port.in.GetPlanificationsUseCase;
import com.inno.business.management.planification.domain.port.in.GetShiftsForDateUseCase;
import com.inno.business.management.planification.domain.port.out.PlanificationRepositoryPort;
--- FIN DÉSACTIVÉ --- */
import com.inno.business.management.reservation.application.CalculateRouteUseCaseImpl;
import com.inno.business.management.reservation.application.CancelReservationUseCaseImpl;
import com.inno.business.management.reservation.application.CreateReservationUseCaseImpl;
import com.inno.business.management.reservation.application.GetReservationsUseCaseImpl;
import com.inno.business.management.reservation.domain.port.in.CalculateRouteUseCase;
import com.inno.business.management.reservation.domain.port.in.CancelReservationUseCase;
import com.inno.business.management.reservation.domain.port.in.CreateReservationUseCase;
import com.inno.business.management.reservation.domain.port.in.GetReservationsUseCase;
import com.inno.business.management.reservation.domain.port.out.ReservationRepositoryPort;
import com.inno.business.management.reservation.infrastructure.adapter.service.OsrmRouteService;
import com.inno.business.management.shift.application.CreateShiftUseCaseImpl;
import com.inno.business.management.shift.application.DeleteShiftUseCaseImpl;
import com.inno.business.management.shift.application.GetShiftsUseCaseImpl;
import com.inno.business.management.shift.application.UnassignBeneficiairesFromShiftUseCaseImpl;
import com.inno.business.management.shift.application.UpdateShiftUseCaseImpl;
import com.inno.business.management.shift.domain.port.in.CreateShiftUseCase;
import com.inno.business.management.shift.domain.port.in.DeleteShiftUseCase;
import com.inno.business.management.shift.domain.port.in.GetShiftsUseCase;
import com.inno.business.management.shift.domain.port.in.UnassignBeneficiairesFromShiftUseCase;
import com.inno.business.management.shift.domain.port.in.UpdateShiftUseCase;
import com.inno.business.management.shift.domain.port.out.ShiftRepositoryPort;
import com.inno.business.management.sites.application.CreateSiteUseCaseImpl;
import com.inno.business.management.sites.application.DeleteSiteUseCaseImpl;
import com.inno.business.management.sites.application.GetSitesUseCaseImpl;
import com.inno.business.management.sites.application.UpdateSiteUseCaseImpl;
import com.inno.business.management.sites.domain.port.in.CreateSiteUseCase;
import com.inno.business.management.sites.domain.port.in.DeleteSiteUseCase;
import com.inno.business.management.sites.domain.port.in.GetSitesUseCase;
import com.inno.business.management.sites.domain.port.in.UpdateSiteUseCase;
import com.inno.business.management.sites.domain.port.out.SiteRepositoryPort;
import com.inno.business.management.sites.application.AssignSiteResponsableUseCaseImpl;
import com.inno.business.management.sites.domain.port.in.AssignSiteResponsableUseCase;

@Configuration
public class BeanConfig {

    @Bean
    public LoginUseCase loginUseCase(UserRepositoryPort userRepository,
            TokenGeneratorPort tokenGenerator,
            PasswordVerifierPort passwordVerifier, SpringCompanyRepository companyRepository) {
        return new LoginUseCaseImpl(userRepository, tokenGenerator, passwordVerifier, companyRepository);
    }

    @Bean
    public RegisterUseCase registerUseCase(UserRepositoryPort userRepository, CompanyRepositoryPort companyRepository, PasswordEncoderPort passwordEncoder, FileStoragePort fileStorage) {
        return new RegisterUseCaseImpl(userRepository, companyRepository, passwordEncoder, fileStorage);
    }

    @Bean
    public GetSocietesUseCase getSocietesUseCase(UserRepositoryPort userRepository,
            SocieteRepositoryPort societeRepository) {
        return new GetSocietesUseCaseImpl(userRepository, societeRepository);
    }

    @Bean
    public CreateSocieteUseCase createSocieteUseCase(UserRepositoryPort userRepository,
            SocieteRepositoryPort societeRepository,
            FileStoragePort fileStorage) {
        return new CreateSocieteUseCaseImpl(userRepository, societeRepository, fileStorage);
    }

    @Bean
    public UpdateSocieteUseCase updateSocieteUseCase(UserRepositoryPort userRepository,
            SocieteRepositoryPort societeRepository) {
        return new UpdateSocieteUseCaseImpl(userRepository, societeRepository);
    }

    @Bean
    public DeleteSocieteUseCase deleteSocieteUseCase(UserRepositoryPort userRepository,
            SocieteRepositoryPort societeRepository) {
        return new DeleteSocieteUseCaseImpl(userRepository, societeRepository);
    }

    @Bean
    public CreateManagerUseCase createManagerUseCase(UserRepositoryPort userRepository,
            PasswordEncoderPort passwordEncoder,
            SocieteRepositoryPort societeRepository,
            ManagerRepositoryPort managerRepository) {
        return new CreateManagerUseCaseImpl(
                userRepository, passwordEncoder, societeRepository, managerRepository);
    }

    @Bean
    public AssignManagerUseCase assignManagerUseCase(UserRepositoryPort userRepository,
            SocieteRepositoryPort societeRepository) {
        return new AssignManagerUseCaseImpl(userRepository, societeRepository);
    }

    @Bean
    public UpdateManagerUseCase updateManagerUseCase(UserRepositoryPort userRepository,
            ManagerRepositoryPort managerRepository,
            SocieteRepositoryPort societeRepository) {
        return new UpdateManagerUseCaseImpl(userRepository, managerRepository, societeRepository);
    }

    @Bean
    public GetCurrentUserUseCase getCurrentUserUseCase(UserRepositoryPort userRepository) {
        return new GetCurrentUserUseCaseImpl(userRepository);
    }

    @Bean
    public CheckIdentifiantUseCase checkIdentifiantUseCase(CompanyRepositoryPort companyRepository) {
        return new CheckIdentifiantUseCaseImpl(companyRepository);
    }

    @Bean
    public ChangeManagerPasswordUseCase changeManagerPasswordUseCase(UserRepositoryPort userRepository,
            ManagerRepositoryPort managerRepository,
            PasswordEncoderPort passwordEncoder) {
        return new ChangeManagerPasswordUseCaseImpl(userRepository, managerRepository, passwordEncoder);
    }
    @Bean
    public DeleteManagerUseCase deleteManagerUseCase(UserRepositoryPort userRepository,
            ManagerRepositoryPort managerRepository,
            SocieteRepositoryPort societeRepository) {
        return new DeleteManagerUseCaseImpl(userRepository, managerRepository, societeRepository);
    }

    // Sites 
    @Bean
    public GetSitesUseCase getSitesUseCase(UserRepositoryPort u, SiteRepositoryPort s,
            SpringCompanyRepository c) {
        return new GetSitesUseCaseImpl(u, s, c);
    }

    @Bean
    public CreateSiteUseCase createSiteUseCase(UserRepositoryPort u, SiteRepositoryPort s,
            PasswordEncoderPort p, SpringCompanyRepository c) {
        return new CreateSiteUseCaseImpl(u, s, p, c);
    }

    @Bean
    public UpdateSiteUseCase updateSiteUseCase(UserRepositoryPort u, SiteRepositoryPort s,
            SpringCompanyRepository c) {
        return new UpdateSiteUseCaseImpl(u, s, c);
    }

    @Bean
    public DeleteSiteUseCase deleteSiteUseCase(UserRepositoryPort u, SiteRepositoryPort s,
            SpringCompanyRepository c) {
        return new DeleteSiteUseCaseImpl(u, s, c);
    }
    //  Bénéficiaires 

    @Bean
    public GetBeneficiairesUseCase getBeneficiairesUseCase(UserRepositoryPort u,
            BeneficiaireRepositoryPort b,
            SpringCompanyRepository c) {
        return new GetBeneficiairesUseCaseImpl(u, b, c);
    }

    @Bean
    public CreateBeneficiaireUseCase createBeneficiaireUseCase(UserRepositoryPort u,
            SiteRepositoryPort s,
            BeneficiaireRepositoryPort b,
            SpringCompanyRepository c) {
        return new CreateBeneficiaireUseCaseImpl(u, s, b, c);
    }

    @Bean
    public UpdateBeneficiaireUseCase updateBeneficiaireUseCase(UserRepositoryPort u,
            BeneficiaireRepositoryPort b,
            SpringCompanyRepository c) {
        return new UpdateBeneficiaireUseCaseImpl(u, b, c);
    }

    @Bean
    public DeleteBeneficiaireUseCase deleteBeneficiaireUseCase(UserRepositoryPort u,
            BeneficiaireRepositoryPort b,
            SpringCompanyRepository c) {
        return new DeleteBeneficiaireUseCaseImpl(u, b, c);
    }

    @Bean
    public ImportBeneficiairesUseCase importBeneficiairesUseCase(UserRepositoryPort u,
            SiteRepositoryPort s,
            BeneficiaireRepositoryPort b,
            SpringCompanyRepository c) {
        return new ImportBeneficiairesUseCaseImpl(u, s, b, c);
    }

    @Bean
    public ExportBeneficiairesUseCase exportBeneficiairesUseCase(UserRepositoryPort u,
            BeneficiaireRepositoryPort b,
            SpringCompanyRepository c) {
        return new ExportBeneficiairesUseCaseImpl(u, b, c);
    }
    //shifts 

    @Bean
    public AssignSiteResponsableUseCase assignSiteResponsableUseCase(UserRepositoryPort u, SiteRepositoryPort s,
            PasswordEncoderPort p, SpringCompanyRepository c) {
        return new AssignSiteResponsableUseCaseImpl(u, s, p, c);
    }

    @Bean
    public GetShiftsUseCase getShiftsUseCase(UserRepositoryPort userRepository, ShiftRepositoryPort shiftRepository, BeneficiaireRepositoryPort beneficiaireRepository) {
        return new GetShiftsUseCaseImpl(userRepository, shiftRepository, beneficiaireRepository);
    }

    @Bean
    public CreateShiftUseCase createShiftUseCase(UserRepositoryPort userRepository, ShiftRepositoryPort shiftRepository) {
        return new CreateShiftUseCaseImpl(userRepository, shiftRepository);
    }

    @Bean
    public UpdateShiftUseCase updateShiftUseCase(UserRepositoryPort userRepository, ShiftRepositoryPort shiftRepository) {
        return new UpdateShiftUseCaseImpl(userRepository, shiftRepository);
    }

    @Bean
    public DeleteShiftUseCase deleteShiftUseCase(UserRepositoryPort userRepository, ShiftRepositoryPort shiftRepository, BeneficiaireRepositoryPort beneficiaireRepository) {
        return new DeleteShiftUseCaseImpl(userRepository, shiftRepository, beneficiaireRepository);
    }

    @Bean
    public UnassignBeneficiairesFromShiftUseCase unassignBeneficiairesFromShiftUseCase(UserRepositoryPort userRepository, ShiftRepositoryPort shiftRepository, BeneficiaireRepositoryPort beneficiaireRepository) {
        return new UnassignBeneficiairesFromShiftUseCaseImpl(userRepository, shiftRepository, beneficiaireRepository);
    }

    // planification
    @Bean
    public GetPlanificationsUseCase getPlanificationsUseCase(
            UserRepositoryPort userRepository,
            PlanificationRepositoryPort planifRepository) {
        return new GetPlanificationsUseCaseImpl(userRepository, planifRepository);
    }

    @Bean
    public CreatePlanificationUseCase createPlanificationUseCase(
            UserRepositoryPort userRepository,
            PlanificationRepositoryPort planifRepository,
            SiteRepositoryPort siteRepository,
            SpringCompanyRepository companyRepository) {
        return new CreatePlanificationUseCaseImpl(
                userRepository, planifRepository, siteRepository, companyRepository);
    }

    @Bean
    public CancelPlanificationUseCase cancelPlanificationUseCase(
            UserRepositoryPort userRepository,
            PlanificationRepositoryPort planifRepository) {
        return new CancelPlanificationUseCaseImpl(userRepository, planifRepository);
    }

    @Bean
    public GetShiftsForDateUseCase getShiftsForDateUseCase(
            UserRepositoryPort userRepository,
            ShiftRepositoryPort shiftRepository) {
        return new GetShiftsForDateUseCaseImpl(userRepository, shiftRepository);
    }

    // Import Planification
    @Bean
    public ImportPlanificationUseCase importPlanificationUseCase(
            UserRepositoryPort userRepository,
            PlanificationRepositoryPort planifRepository,
            SpringBeneficiaireRepository beneficiaireRepo,
            SpringCompanyRepository companyRepository) {
        return new ImportPlanificationUseCaseImpl(
                userRepository, planifRepository, beneficiaireRepo, companyRepository);
    }

    // reservation  
    // restTemplate : pour appeler osrm
    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        return new RestTemplate(factory);
    }

    @Bean
    public CalculateRouteUseCase calculateRouteUseCase(OsrmRouteService osrmService) {
        return new CalculateRouteUseCaseImpl(osrmService);
    }

    @Bean
    public CreateReservationUseCase createReservationUseCase(
            UserRepositoryPort userRepository,
            ReservationRepositoryPort reservationRepository,
            SpringBeneficiaireRepository beneficiaireRepo,
            SpringCompanyRepository companyRepository,
            CalculateRouteUseCase calculateRoute) {
        return new CreateReservationUseCaseImpl(
                userRepository, reservationRepository,
                beneficiaireRepo, companyRepository, calculateRoute);
    }

    @Bean
    public GetReservationsUseCase getReservationsUseCase(
            UserRepositoryPort userRepository,
            ReservationRepositoryPort reservationRepository) {
        return new GetReservationsUseCaseImpl(userRepository, reservationRepository);
    }

    @Bean
    public CancelReservationUseCase cancelReservationUseCase(
            UserRepositoryPort userRepository,
            ReservationRepositoryPort reservationRepository) {
        return new CancelReservationUseCaseImpl(userRepository, reservationRepository);
    }

    //activite
    @Bean
    public GetActivitesUseCase getActivitesUseCase(UserRepositoryPort userRepository,
            ActiviteRepositoryPort activiteRepository,
            SpringCompanyRepository companyRepository) {
        return new GetActivitesUseCaseImpl(userRepository, activiteRepository, companyRepository);
    }

    @Bean
    public CreateActiviteUseCase createActiviteUseCase(UserRepositoryPort userRepository,
            ActiviteRepositoryPort activiteRepository,
            SpringCompanyRepository companyRepository) {
        return new CreateActiviteUseCaseImpl(userRepository, activiteRepository, companyRepository);
    }

    @Bean
    public UpdateActiviteUseCase updateActiviteUseCase(UserRepositoryPort userRepository,
            ActiviteRepositoryPort activiteRepository,
            SpringCompanyRepository companyRepository) {
        return new UpdateActiviteUseCaseImpl(userRepository, activiteRepository, companyRepository);
    }

    @Bean
    public DeleteActiviteUseCase deleteActiviteUseCase(UserRepositoryPort userRepository,
            ActiviteRepositoryPort activiteRepository,
            SpringCompanyRepository companyRepository) {
        return new DeleteActiviteUseCaseImpl(userRepository, activiteRepository, companyRepository);
    }
}
