package br.edu.ufcg.cuida.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ufcg.cuida.dto.CreateReportRequest;
import br.edu.ufcg.cuida.dto.ReportDetailResponse;
import br.edu.ufcg.cuida.dto.ReportResponse;
import br.edu.ufcg.cuida.dto.ReportSummaryResponse;
import br.edu.ufcg.cuida.dto.SupportToggleResponse;
import br.edu.ufcg.cuida.dto.UpdateStatusRequest;
import br.edu.ufcg.cuida.exception.BusinessException;
import br.edu.ufcg.cuida.exception.ResourceNotFoundException;
import br.edu.ufcg.cuida.exception.UnauthorizedActionException;
import br.edu.ufcg.cuida.model.Campus;
import br.edu.ufcg.cuida.model.Report;
import br.edu.ufcg.cuida.model.ReportCategory;
import br.edu.ufcg.cuida.model.ReportStatus;
import br.edu.ufcg.cuida.model.ReportStatusHistory;
import br.edu.ufcg.cuida.model.ReportSupport;
import br.edu.ufcg.cuida.model.User;
import br.edu.ufcg.cuida.model.UserRole;
import br.edu.ufcg.cuida.repository.ReportRepository;
import br.edu.ufcg.cuida.repository.ReportStatusHistoryRepository;
import br.edu.ufcg.cuida.repository.ReportSupportRepository;
import br.edu.ufcg.cuida.repository.UserRepository;
import br.edu.ufcg.cuida.security.AuthenticatedUser;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;
    @Mock
    private ReportStatusHistoryRepository historyRepository;
    @Mock
    private ReportSupportRepository supportRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NotificationService notificationService;

    private ReportService reportService;
    private User student;
    private User triageUser;

    @BeforeEach
    void setUp() {
        reportService = new ReportService(
                reportRepository,
                historyRepository,
                supportRepository,
                userRepository,
                notificationService,
                new ReportInputHelper()
        );
        student = new User("maria@estudante.ufcg.edu.br", "h", "Maria", "Maria Silva", "123", UserRole.USER);
        student.setId(1L);
        triageUser = new User("triagem@prefeitura.ufcg.edu.br", "h", "Prefeitura", "Equipe", "999", UserRole.TRIAGE);
        triageUser.setId(2L);
    }

    @Test
    void shouldCreateAnonymousReportByDefaultAndShowFirstNameWhenOptedIn() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(reportRepository.save(any(Report.class))).thenAnswer(inv -> {
            final Report r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });

        final CreateReportRequest anonymousReq = baseCreateRequest();
        anonymousReq.setShowFirstName(false);
        final ReportResponse anonResp = reportService.createReport(anonymousReq, 1L);
        assertEquals("Anônimo", anonResp.getAuthorDisplayName());
        assertEquals(ReportStatus.RECEBIDO, anonResp.getStatus());
        assertEquals("Corredor escuro à noite", anonResp.getDescription());
        assertEquals("Bloco CN", anonResp.getLocationDetail());
        assertEquals(0, anonResp.getSupportCount());

        final CreateReportRequest namedReq = baseCreateRequest();
        namedReq.setShowFirstName(true);
        namedReq.setPhotoData("data:image/jpeg;base64,AQID");
        final ReportResponse namedResp = reportService.createReport(namedReq, 1L);
        assertEquals("Maria", namedResp.getAuthorDisplayName());
        assertEquals("data:image/jpeg;base64,AQID", namedResp.getPhotoData());

        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> reportService.createReport(anonymousReq, 99L));
    }

    @Test
    void shouldRejectInvalidPhotoFormatOrOversizedPhoto() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));

        final CreateReportRequest invalidFormat = baseCreateRequest();
        invalidFormat.setPhotoData("not-an-image");
        assertThrows(BusinessException.class, () -> reportService.createReport(invalidFormat, 1L));

        final CreateReportRequest hugePhoto = baseCreateRequest();
        hugePhoto.setPhotoData("data:image/jpeg;base64," + "A".repeat(700_005));
        assertThrows(BusinessException.class, () -> reportService.createReport(hugePhoto, 1L));
    }

    @Test
    void shouldRejectReportOutside100MetersFromCampusPerimeter() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));

        final CreateReportRequest farRequest = baseCreateRequest();
        farRequest.setLatitude(-7.2190);
        farRequest.setLongitude(-35.9088);

        final BusinessException ex = assertThrows(
                BusinessException.class, () -> reportService.createReport(farRequest, 1L));
        assertTrue(ex.getMessage().contains("100 m"));
    }

    @Test
    void shouldAllowAuthorAndTriageToDeleteReportAndRejectOthers() {
        final Report report = buildReport(88L, ReportStatus.RECEBIDO, 1);
        final AuthenticatedUser authorActor = new AuthenticatedUser(
                1L, student.getEmail(), "Maria", UserRole.USER);
        final AuthenticatedUser otherActor = new AuthenticatedUser(
                99L, "outro@estudante.ufcg.edu.br", "Outro", UserRole.USER);
        final AuthenticatedUser triageActor = new AuthenticatedUser(
                2L, triageUser.getEmail(), "Prefeitura", UserRole.TRIAGE);

        when(reportRepository.findById(88L)).thenReturn(Optional.of(report));
        assertThrows(UnauthorizedActionException.class,
                () -> reportService.deleteReport(88L, otherActor));

        reportService.deleteReport(88L, authorActor);
        verify(notificationService).deleteByReportId(88L);
        verify(supportRepository).deleteByReportId(88L);
        verify(historyRepository).deleteByReportId(88L);
        verify(reportRepository).delete(report);

        reportService.deleteReport(88L, triageActor);

        when(reportRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> reportService.deleteReport(999L, authorActor));
    }

    @Test
    void shouldToggleSupportOnAndOffWithoutDuplicates() {
        final Report report = buildReport(10L, ReportStatus.RECEBIDO, 0);
        when(reportRepository.findById(10L)).thenReturn(Optional.of(report));
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(reportRepository.save(any(Report.class))).thenAnswer(inv -> inv.getArgument(0));

        when(supportRepository.findByReportIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        final SupportToggleResponse added = reportService.toggleSupport(10L, 1L);
        assertTrue(added.supportedByCurrentUser());
        assertEquals(1, added.supportCount());

        final ReportSupport existing = new ReportSupport(report, student);
        when(supportRepository.findByReportIdAndUserId(10L, 1L)).thenReturn(Optional.of(existing));
        final SupportToggleResponse removed = reportService.toggleSupport(10L, 1L);
        assertFalse(removed.supportedByCurrentUser());
        assertEquals(0, removed.supportCount());
        verify(supportRepository).delete(existing);
    }

    @Test
    void shouldListReportsWithSortingAndReturnDetailWithOwnershipFlags() {
        final Report report = buildReport(50L, ReportStatus.RECEBIDO, 4);
        when(reportRepository.findByFilters(any(), any(), any(), any())).thenReturn(List.of(report));
        when(supportRepository.findSupportedReportIdsByUserId(1L)).thenReturn(List.of(50L));

        final List<ReportResponse> byRelevance = reportService.listReports(
                Campus.CAMPINA_GRANDE, ReportCategory.ILUMINACAO, ReportStatus.RECEBIDO, "relevance", 1L);
        assertEquals(1, byRelevance.size());
        assertTrue(byRelevance.get(0).isAuthoredByCurrentUser());
        assertTrue(byRelevance.get(0).isSupportedByCurrentUser());

        final List<ReportResponse> byRecent = reportService.listReports(null, null, null, "recent", null);
        assertEquals(1, byRecent.size());
        assertFalse(byRecent.get(0).isAuthoredByCurrentUser());
        assertFalse(byRecent.get(0).isSupportedByCurrentUser());

        when(reportRepository.findById(50L)).thenReturn(Optional.of(report));
        when(supportRepository.existsByReportIdAndUserId(50L, 1L)).thenReturn(true);
        when(historyRepository.findByReportIdOrderByChangedAtAsc(50L)).thenReturn(List.of());

        final ReportDetailResponse detailForAuthor = reportService.getReportDetail(50L, 1L);
        assertTrue(detailForAuthor.report().isAuthoredByCurrentUser());
        assertTrue(detailForAuthor.report().isSupportedByCurrentUser());

        final ReportDetailResponse detailForOther = reportService.getReportDetail(50L, 2L);
        assertFalse(detailForOther.report().isAuthoredByCurrentUser());
        assertFalse(detailForOther.report().isSupportedByCurrentUser());

        final ReportDetailResponse detailAnonymousViewer = reportService.getReportDetail(50L, null);
        assertFalse(detailAnonymousViewer.report().isAuthoredByCurrentUser());
        assertFalse(detailAnonymousViewer.report().isSupportedByCurrentUser());
    }

    @Test
    void shouldAllowOnlyTriageToUpdateStatusAndPreserveStatusEvenIfNotificationFails() {
        final Report report = buildReport(20L, ReportStatus.RECEBIDO, 2);
        final AuthenticatedUser normalActor = new AuthenticatedUser(1L, student.getEmail(), "Maria", UserRole.USER);
        final AuthenticatedUser triageActor = new AuthenticatedUser(
                2L, triageUser.getEmail(), "Prefeitura", UserRole.TRIAGE);

        assertThrows(UnauthorizedActionException.class, () -> reportService.updateStatus(
                20L, new UpdateStatusRequest(ReportStatus.EM_ANALISE, "ok"), normalActor));

        when(reportRepository.findById(20L)).thenReturn(Optional.of(report));
        when(userRepository.findById(2L)).thenReturn(Optional.of(triageUser));
        when(historyRepository.findByReportIdOrderByChangedAtAsc(20L)).thenReturn(List.of(
                new ReportStatusHistory(report, triageUser, ReportStatus.RECEBIDO,
                        ReportStatus.ENCAMINHADO, "Enviado para elétrica")
        ));
        doThrow(new RuntimeException("Falha simulada")).when(notificationService)
                .notifyStatusChange(any(), any(), any());

        final ReportDetailResponse detail = reportService.updateStatus(
                20L, new UpdateStatusRequest(ReportStatus.ENCAMINHADO, "Enviado para elétrica"), triageActor);

        assertEquals(ReportStatus.ENCAMINHADO, detail.report().getStatus());
        assertEquals(1, detail.history().size());
        verify(historyRepository).save(any(ReportStatusHistory.class));
    }

    @Test
    void shouldDetectNearbySimilarReportsWithin120Meters() {
        final Report nearby = buildReport(30L, ReportStatus.RECEBIDO, 3);
        nearby.setLatitude(-7.2145);
        nearby.setLongitude(-35.9088);

        final Report farAway = buildReport(31L, ReportStatus.RECEBIDO, 1);
        farAway.setLatitude(-7.2200);
        farAway.setLongitude(-35.9200);

        when(reportRepository.findByCampusAndCategoryAndStatusNot(
                Campus.CAMPINA_GRANDE, ReportCategory.ILUMINACAO, ReportStatus.REJEITADO))
                .thenReturn(List.of(nearby, farAway));
        when(supportRepository.findSupportedReportIdsByUserId(1L)).thenReturn(List.of(30L));

        final List<ReportResponse> similar = reportService.findSimilarReports(
                Campus.CAMPINA_GRANDE, ReportCategory.ILUMINACAO, -7.2146, -35.9089, 1L);

        assertEquals(1, similar.size());
        assertEquals(30L, similar.get(0).getId());
        assertTrue(similar.get(0).isSupportedByCurrentUser());
        assertNotNull(similar.get(0).getStatusColor());
    }

    @Test
    void shouldAggregateSummaryCountsByStatusForCampus() {
        when(reportRepository.countGroupedByStatus(Campus.CAMPINA_GRANDE)).thenReturn(List.of(
                statusCount(ReportStatus.RECEBIDO, 4L),
                statusCount(ReportStatus.EM_ANALISE, 2L),
                statusCount(ReportStatus.ENCAMINHADO, 1L),
                statusCount(ReportStatus.RESOLVIDO, 5L),
                statusCount(ReportStatus.REJEITADO, 3L)
        ));

        final ReportSummaryResponse summary = reportService.getSummary(Campus.CAMPINA_GRANDE);

        assertEquals(new ReportSummaryResponse(15L, 4L, 2L, 1L, 5L, 3L), summary);
        verify(reportRepository).countGroupedByStatus(Campus.CAMPINA_GRANDE);
    }

    @Test
    void shouldReturnZeroForMissingStatusesAndAcceptAllCampuses() {
        when(reportRepository.countGroupedByStatus(null)).thenReturn(List.of(
                statusCount(ReportStatus.RESOLVIDO, 7L)
        ));

        final ReportSummaryResponse summary = reportService.getSummary(null);

        assertEquals(new ReportSummaryResponse(7L, 0L, 0L, 0L, 7L, 0L), summary);
    }

    @Test
    void shouldReturnEmptySummaryWhenThereAreNoReports() {
        when(reportRepository.countGroupedByStatus(Campus.SOUSA)).thenReturn(List.of());

        final ReportSummaryResponse summary = reportService.getSummary(Campus.SOUSA);

        assertEquals(new ReportSummaryResponse(0L, 0L, 0L, 0L, 0L, 0L), summary);
    }

    @Test
    void shouldThrowNotFoundForMissingReportDetail() {
        when(reportRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> reportService.getReportDetail(999L, 1L));
    }

    private ReportSummaryResponse.StatusCount statusCount(final ReportStatus status, final Long total) {
        return new ReportSummaryResponse.StatusCount() {
            @Override
            public ReportStatus getStatus() {
                return status;
            }

            @Override
            public Long getTotal() {
                return total;
            }
        };
    }

    private CreateReportRequest baseCreateRequest() {
        final CreateReportRequest req = new CreateReportRequest();
        req.setTitle("Lâmpada queimada no corredor");
        req.setDescription("Corredor escuro à noite");
        req.setCampus(Campus.CAMPINA_GRANDE);
        req.setCategory(ReportCategory.ILUMINACAO);
        req.setLatitude(-7.2145);
        req.setLongitude(-35.9088);
        req.setLocationDetail("Bloco CN");
        return req;
    }

    private Report buildReport(final Long id, final ReportStatus status, final int supportCount) {
        final Report r = new Report();
        r.setId(id);
        r.setTitle("Problema teste");
        r.setCampus(Campus.CAMPINA_GRANDE);
        r.setCategory(ReportCategory.ILUMINACAO);
        r.setStatus(status);
        r.setLatitude(-7.2145);
        r.setLongitude(-35.9088);
        r.setSupportCount(supportCount);
        r.setAuthor(student);
        return r;
    }
}
