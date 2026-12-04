package br.edu.ufcg.cuida.config;

import br.edu.ufcg.cuida.model.Campus;
import br.edu.ufcg.cuida.model.Notification;
import br.edu.ufcg.cuida.model.Report;
import br.edu.ufcg.cuida.model.ReportCategory;
import br.edu.ufcg.cuida.model.ReportStatus;
import br.edu.ufcg.cuida.model.ReportStatusHistory;
import br.edu.ufcg.cuida.model.ReportSupport;
import br.edu.ufcg.cuida.model.User;
import br.edu.ufcg.cuida.model.UserRole;
import br.edu.ufcg.cuida.repository.NotificationRepository;
import br.edu.ufcg.cuida.repository.ReportRepository;
import br.edu.ufcg.cuida.repository.ReportStatusHistoryRepository;
import br.edu.ufcg.cuida.repository.ReportSupportRepository;
import br.edu.ufcg.cuida.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Popula contas de demonstracao e ocorrencias iniciais quando o banco esta vazio (Secao 4.3).
 */
@Component
@Profile("!test")
public class DemoDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ReportRepository reportRepository;
    private final ReportStatusHistoryRepository historyRepository;
    private final ReportSupportRepository supportRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(
            final UserRepository userRepository,
            final ReportRepository reportRepository,
            final ReportStatusHistoryRepository historyRepository,
            final ReportSupportRepository supportRepository,
            final NotificationRepository notificationRepository,
            final PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.reportRepository = reportRepository;
        this.historyRepository = historyRepository;
        this.supportRepository = supportRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(final String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        final User student = userRepository.save(new User(
                "usuario@estudante.ufcg.edu.br",
                passwordEncoder.encode("Ufcg@2026"),
                "Maria",
                "Maria Eduarda Silva",
                "123110001",
                UserRole.USER
        ));

        final User secondStudent = userRepository.save(new User(
                "joao.silva@ccc.ufcg.edu.br",
                passwordEncoder.encode("Ufcg@2026"),
                "João",
                "João Pedro Silva",
                "123110042",
                UserRole.USER
        ));

        final User triageUser = userRepository.save(new User(
                "triagem@prefeitura.ufcg.edu.br",
                passwordEncoder.encode("Triagem@2026"),
                "Prefeitura",
                "Equipe Prefeitura Universitária",
                "SIAPE-9001",
                UserRole.TRIAGE
        ));

        final Report r1 = buildReport(new SeedSpec(
                "Vazamento contínuo na pia do banheiro masculino",
                "Registro de água acumulando próximo à entrada do bloco desde ontem à tarde.",
                Campus.CAMPINA_GRANDE,
                ReportCategory.AGUA_INSTALACOES,
                ReportStatus.EM_ANALISE,
                -7.2138,
                -35.9082,
                "Bloco CN - Térreo",
                false,
                student
        ));
        final Report saved1 = reportRepository.save(r1);
        historyRepository.save(new ReportStatusHistory(
                saved1, triageUser, ReportStatus.RECEBIDO, ReportStatus.EM_ANALISE,
                "Equipe hidráulica acionada para vistoria ainda hoje."
        ));
        notificationRepository.save(new Notification(
                student,
                saved1.getId(),
                saved1.getTitle(),
                ReportStatus.EM_ANALISE,
                "Equipe hidráulica acionada para vistoria ainda hoje.",
                "Seu relato \"" + saved1.getTitle() + "\" mudou para a situação: Em análise."
        ));
        addSupport(saved1, secondStudent);

        final Report r2 = buildReport(new SeedSpec(
                "Postes apagados na passarela entre CAA e Biblioteca",
                "Trecho completamente escuro após as 18h30, gerando insegurança na saída das aulas.",
                Campus.CAMPINA_GRANDE,
                ReportCategory.ILUMINACAO,
                ReportStatus.ENCAMINHADO,
                -7.2149,
                -35.9094,
                "Passarela CAA / Biblioteca Central",
                true,
                student
        ));
        final Report saved2 = reportRepository.save(r2);
        historyRepository.save(new ReportStatusHistory(
                saved2, triageUser, ReportStatus.RECEBIDO, ReportStatus.ENCAMINHADO,
                "Ordem de serviço OS-2026-114 aberta junto ao setor de elétrica."
        ));
        addSupport(saved2, secondStudent);
        addSupport(saved2, triageUser);

        final Report r3 = buildReport(new SeedSpec(
                "Banheiro sem sabonete líquido e papel toalha",
                "Reposição pendente nos dois banheiros do 1º andar.",
                Campus.CAMPINA_GRANDE,
                ReportCategory.BANHEIROS_HIGIENE,
                ReportStatus.RECEBIDO,
                -7.2141,
                -35.9073,
                "Bloco CAA - 1º Andar",
                false,
                secondStudent
        ));
        final Report saved3 = reportRepository.save(r3);
        addSupport(saved3, student);

        final Report r4 = buildReport(new SeedSpec(
                "Rampa de acesso com piso solto na entrada lateral",
                "Bloco de concreto deslocado dificultando a passagem de cadeirantes.",
                Campus.CAMPINA_GRANDE,
                ReportCategory.ACESSIBILIDADE,
                ReportStatus.RESOLVIDO,
                -7.2153,
                -35.9086,
                "Centro de Extensão José Farias Nóbrega",
                true,
                secondStudent
        ));
        final Report saved4 = reportRepository.save(r4);
        historyRepository.save(new ReportStatusHistory(
                saved4, triageUser, ReportStatus.RECEBIDO, ReportStatus.RESOLVIDO,
                "Piso nivelado e fixado pela equipe de manutenção predial."
        ));

        final Report r5 = buildReport(new SeedSpec(
                "Projetor multimídia sem sinal HDMI na sala 204",
                "Cabo danificado impede uso durante as aulas da manhã.",
                Campus.CAMPINA_GRANDE,
                ReportCategory.EQUIPAMENTOS,
                ReportStatus.RECEBIDO,
                -7.2133,
                -35.9091,
                "Bloco CD - Sala 204",
                false,
                student
        ));
        reportRepository.save(r5);

        final Report r6 = buildReport(new SeedSpec(
                "Carteiras quebradas e soltas no auditório menor",
                "Pelo menos cinco assentos estão com encosto solto.",
                Campus.CAMPINA_GRANDE,
                ReportCategory.ESTRUTURA_MOBILIARIO,
                ReportStatus.RECEBIDO,
                -7.2146,
                -35.9078,
                "Bloco RE - Auditório",
                false,
                secondStudent
        ));
        reportRepository.save(r6);
    }

    private Report buildReport(final SeedSpec spec) {
        final Report report = new Report();
        report.setTitle(spec.title());
        report.setDescription(spec.description());
        report.setCampus(spec.campus());
        report.setCategory(spec.category());
        report.setStatus(spec.status());
        report.setLatitude(spec.lat());
        report.setLongitude(spec.lng());
        report.setLocationDetail(spec.detail());
        report.setShowFirstName(spec.showFirstName());
        report.setSupportCount(0);
        report.setAuthor(spec.author());
        return report;
    }

    private record SeedSpec(
            String title,
            String description,
            Campus campus,
            ReportCategory category,
            ReportStatus status,
            double lat,
            double lng,
            String detail,
            boolean showFirstName,
            User author
    ) {
    }

    private void addSupport(final Report report, final User user) {
        supportRepository.save(new ReportSupport(report, user));
        report.setSupportCount(report.getSupportCount() + 1);
        reportRepository.save(report);
    }
}
