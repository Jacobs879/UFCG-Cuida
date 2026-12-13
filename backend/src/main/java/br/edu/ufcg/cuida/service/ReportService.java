package br.edu.ufcg.cuida.service;

import br.edu.ufcg.cuida.dto.CreateReportRequest;
import br.edu.ufcg.cuida.dto.ReportDetailResponse;
import br.edu.ufcg.cuida.dto.ReportResponse;
import br.edu.ufcg.cuida.dto.ReportSummaryResponse;
import br.edu.ufcg.cuida.dto.StatusHistoryResponse;
import br.edu.ufcg.cuida.dto.SupportToggleResponse;
import br.edu.ufcg.cuida.dto.UpdateStatusRequest;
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
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servico central de gestao de relatos, triagem, duplicatas e apoios coletivos (RF-02 a RF-12).
 */
@Service
public class ReportService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReportService.class);

    private final ReportRepository reportRepository;
    private final ReportStatusHistoryRepository historyRepository;
    private final ReportSupportRepository supportRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final ReportInputHelper inputHelper;

    public ReportService(
            final ReportRepository reportRepository,
            final ReportStatusHistoryRepository historyRepository,
            final ReportSupportRepository supportRepository,
            final UserRepository userRepository,
            final NotificationService notificationService,
            final ReportInputHelper inputHelper
    ) {
        this.reportRepository = reportRepository;
        this.historyRepository = historyRepository;
        this.supportRepository = supportRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.inputHelper = inputHelper;
    }

    @Transactional
    public ReportResponse createReport(final CreateReportRequest request, final Long authorId) {
        final User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário autenticado não encontrado."));

        final String normalizedPhoto = inputHelper.validateAndNormalizePhoto(request.getPhotoData());
        inputHelper.validateLocationWithinCampus(request.getCampus(), request.getLatitude(), request.getLongitude());

        final Report report = new Report();
        report.setTitle(request.getTitle().trim());
        report.setDescription(inputHelper.trimToNull(request.getDescription()));
        report.setCampus(request.getCampus());
        report.setCategory(request.getCategory());
        report.setStatus(ReportStatus.RECEBIDO);
        report.setLatitude(request.getLatitude());
        report.setLongitude(request.getLongitude());
        report.setLocationDetail(inputHelper.trimToNull(request.getLocationDetail()));
        report.setPhotoData(normalizedPhoto);
        report.setShowFirstName(request.isShowFirstName());
        report.setSupportCount(0);
        report.setAuthor(author);

        final Report saved = reportRepository.save(report);
        return ReportResponse.from(saved, true, false);
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> listReports(final Campus campus, final ReportCategory category,
            final ReportStatus status, final String sortBy, final Long currentUserId) {
        final Sort sort = "relevance".equalsIgnoreCase(sortBy)
                ? Sort.by(Sort.Order.desc("supportCount"), Sort.Order.desc("createdAt"))
                : Sort.by(Sort.Order.desc("createdAt"));

        final List<Report> reports = reportRepository.findByFilters(campus, category, status, sort);
        final Set<Long> supportedIds = loadSupportedIds(currentUserId);

        return reports.stream()
                .map(report -> toResponse(report, currentUserId, supportedIds))
                .toList();
    }

    /**
     * Contagens agregadas por situacao, opcionalmente filtradas por campus, sem dados pessoais.
     */
    @Transactional(readOnly = true)
    public ReportSummaryResponse getSummary(final Campus campus) {
        return ReportSummaryResponse.fromCounts(reportRepository.countGroupedByStatus(campus));
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> findSimilarReports(final Campus campus, final ReportCategory category,
            final double latitude, final double longitude, final Long currentUserId) {
        final List<Report> candidates = reportRepository.findByCampusAndCategoryAndStatusNot(
                campus, category, ReportStatus.REJEITADO);
        final Set<Long> supportedIds = loadSupportedIds(currentUserId);

        return candidates.stream()
                .filter(report -> inputHelper.isWithinDuplicateRadius(
                        latitude, longitude, report.getLatitude(), report.getLongitude()))
                .map(report -> toResponse(report, currentUserId, supportedIds))
                .toList();
    }

    @Transactional(readOnly = true)
    public ReportDetailResponse getReportDetail(final Long reportId, final Long currentUserId) {
        final Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Relato não encontrado."));
        final boolean isAuthor = currentUserId != null && report.getAuthor().getId().equals(currentUserId);
        final boolean supported = currentUserId != null
                && supportRepository.existsByReportIdAndUserId(reportId, currentUserId);

        final List<StatusHistoryResponse> history = historyRepository.findByReportIdOrderByChangedAtAsc(reportId)
                .stream()
                .map(StatusHistoryResponse::from)
                .toList();

        return new ReportDetailResponse(ReportResponse.from(report, isAuthor, supported), history);
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> listMyReports(final Long currentUserId) {
        final List<Report> reports = reportRepository.findAllByAuthorIdOrderByCreatedAtDesc(currentUserId);
        final Set<Long> supportedIds = loadSupportedIds(currentUserId);
        return reports.stream()
                .map(report -> toResponse(report, currentUserId, supportedIds))
                .toList();
    }

    @Transactional
    public ReportDetailResponse updateStatus(final Long reportId, final UpdateStatusRequest request,
            final AuthenticatedUser actor) {
        if (actor.role() != UserRole.TRIAGE) {
            throw new UnauthorizedActionException("Apenas membros da equipe de triagem podem atualizar a situação.");
        }
        final Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Relato não encontrado."));
        final User triageUser = userRepository.findById(actor.id())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário da equipe de triagem não encontrado."));

        final ReportStatus previousStatus = report.getStatus();
        final String cleanResponse = inputHelper.trimToNull(request.institutionalResponse());

        report.setStatus(request.status());
        reportRepository.save(report);

        final ReportStatusHistory historyEntry = new ReportStatusHistory(
                report,
                triageUser,
                previousStatus,
                request.status(),
                cleanResponse
        );
        historyRepository.save(historyEntry);

        emitNotificationSafely(report, request.status(), cleanResponse);
        return getReportDetail(reportId, actor.id());
    }

    @Transactional
    public SupportToggleResponse toggleSupport(final Long reportId, final Long userId) {
        final Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Relato não encontrado."));
        final User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário autenticado não encontrado."));

        final var existing = supportRepository.findByReportIdAndUserId(reportId, userId);
        final boolean supportedNow;
        if (existing.isPresent()) {
            supportRepository.delete(existing.get());
            report.setSupportCount(Math.max(0, report.getSupportCount() - 1));
            supportedNow = false;
        } else {
            supportRepository.save(new ReportSupport(report, user));
            report.setSupportCount(report.getSupportCount() + 1);
            supportedNow = true;
        }
        reportRepository.save(report);
        return new SupportToggleResponse(report.getId(), report.getSupportCount(), supportedNow);
    }

    @Transactional
    public void deleteReport(final Long reportId, final AuthenticatedUser actor) {
        final Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Relato não encontrado."));
        final boolean isAuthor = report.getAuthor().getId().equals(actor.id());
        final boolean isTriage = actor.role() == UserRole.TRIAGE;
        if (!isAuthor && !isTriage) {
            throw new UnauthorizedActionException(
                    "Apenas o autor do relato ou a equipe de triagem podem excluí-lo.");
        }
        notificationService.deleteByReportId(reportId);
        supportRepository.deleteByReportId(reportId);
        historyRepository.deleteByReportId(reportId);
        reportRepository.delete(report);
    }

    private void emitNotificationSafely(final Report report, final ReportStatus newStatus,
            final String institutionalResponse) {
        try {
            notificationService.notifyStatusChange(report, newStatus, institutionalResponse);
        } catch (RuntimeException ex) {
            // Fluxo secundario RF-10: falha na notificacao preserva a atualizacao de status do relato.
            LOGGER.warn("Falha ao gerar notificacao para o relato {}: {}", report.getId(), ex.getMessage());
        }
    }

    private Set<Long> loadSupportedIds(final Long userId) {
        if (userId == null) {
            return Set.of();
        }
        return Set.copyOf(supportRepository.findSupportedReportIdsByUserId(userId));
    }

    private ReportResponse toResponse(final Report report, final Long currentUserId, final Set<Long> supportedIds) {
        final boolean isAuthor = currentUserId != null && report.getAuthor().getId().equals(currentUserId);
        final boolean supported = supportedIds.contains(report.getId());
        return ReportResponse.from(report, isAuthor, supported);
    }
}
