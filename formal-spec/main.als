module ufcg_cuida

open modules/campus
open modules/notification
open modules/report
open modules/status
open modules/user
open util/boolean

-- Fatos (invariantes de negocio e LGPD)

-- RNF/SEG-05 e RNF/LEG-08: e-mails institucionais unicos por usuario
fact UniqueEmails {
    all u1, u2: User | u1 != u2 implies u1.email != u2.email
}

fact UniqueNotifications {
    all disj n1, n2: Notification |
        not (n1.report = n2.report and n1.targetStatus = n2.targetStatus)
}

fact ValidNotificationsOnly {
    all n: Notification |
        n.recipient = n.report.author and
        (some sc: n.report.history.elems | sc.newStatus = n.targetStatus)
}

-- RF-05 e RNF/SEG-05: relato anonimo por padrao; so exibe primeiro nome mediante opt-in
fact PublicPrivacyRule {
    all r: Report |
        (r.showFirstName = False implies no r.publicAuthor) and
        (r.showFirstName = True implies r.publicAuthor = r.author.firstName)
}

-- RF-08: apenas usuarios da equipe de triagem podem alterar a situacao do relato
fact OnlyTriageUpdatesStatus {
    all r: Report, sc: r.history.elems | sc.actor.role = TriageRole
}

-- RF-02 e RF-08: cada registro de historico pertence a exatamente um relato e nao se repete na sequencia
fact HistoryOwnership {
    all r: Report | not r.history.hasDups
    all sc: StatusChange | one r: Report | sc in r.history.elems
}

-- RF-10: toda mudanca de situacao gera uma notificacao para o autor do relato
fact NotificationOnStatusChange {
    all r: Report, sc: r.history.elems |
        some n: Notification |
            n.recipient = r.author and
            n.report = r and
            n.targetStatus = sc.newStatus
}

-- Se o historico esta vazio, o status e Recebido.
-- Se ha historico, o status atual e obrigatoriamente o do ultimo registro.
fact StatusChronology {
    all r: Report |
        (r.history.isEmpty implies r.status = Recebido) and
        (not r.history.isEmpty implies r.status = r.history.last.newStatus)
}

fact StrictStatusWorkflow {
    all r: Report | not r.history.isEmpty implies {
        -- 1. A primeira mudanca no historico deve partir obrigatoriamente de 'Recebido'
        CanTransition[Recebido, r.history.first.newStatus]

        -- 2. Cada mudanca subsequente (i -> i+1) deve obedecer a tabela de transicoes
        all i: r.history.inds - r.history.lastIdx |
            CanTransition[r.history[i].newStatus, r.history[plus[i, 1]].newStatus]
    }
}

-- RF-03: todo relato deve apontar para uma localizacao dentro do perimetro permitido (100 m) do campus
fact ReportWithinCampusPerimeter {
    all r: Report | r.campus in r.location.withinPerimeterOf
}

-- Predicado de simulacao de um cenario valido do sistema
pred ShowValidSystem {
    some r1, r2: Report |
        r1 != r2 and
        r1.showFirstName = False and
        r2.showFirstName = True and
        not r1.history.isEmpty and
        some r2.supporters
}

run ShowValidSystem for 4

-- Predicado de simulacao enxuto para visualizacao limpa
pred ShowSimpleSystem {
    #Report = 1
    one r: Report |
        r.showFirstName = True and
        #r.history = 1 and
        #r.supporters = 1
    #User <= 3
    #Notification = 1
}

run ShowSimpleSystem for 3

-- Assercoes para verificacao formal no Alloy Analyzer
assert RegularUsersNeverChangeStatus {
    all sc: StatusChange | sc.actor.role != UserRole
}

assert NoNotificationsWithoutHistory {
    all r: Report | r.history.isEmpty implies
        no n: Notification | n.report = r
}


assert ConcludedReportsWereAnalyzed {
    all r: Report | r.status in Resolvido + Rejeitado implies
        (some sc: r.history.elems | sc.newStatus = EmAnalise)
}

assert ResolvedAlwaysAnalyzed {
    all r: Report | r.status = Resolvido implies
        (some sc: r.history.elems | sc.newStatus = EmAnalise)
}

assert TerminalStatesAreFinal {
    all r: Report, i: r.history.inds - r.history.lastIdx |
        r.history[i].newStatus not in Resolvido + Rejeitado
}

assert ExactNotificationCount {
    #Notification = #StatusChange
}

assert AnonymousReportsNeverExposeName {
    all r: Report | r.showFirstName = False implies no r.publicAuthor
}

assert AllReportsWithinCampusPerimeter {
    all r: Report | r.campus in r.location.withinPerimeterOf
}

assert RegularUserCannotDeleteOthersReport {
    all u: User, r: Report |
        (u.role = UserRole and u != r.author) implies not CanDeleteReport[u, r]
}

assert OnlyAuthorCanMarkNotificationAsRead {
    all u: User, n: Notification |
        CanMarkAsRead[u, n] implies u = n.report.author
}

check RegularUsersNeverChangeStatus for 6
check NoNotificationsWithoutHistory for 6
check ConcludedReportsWereAnalyzed for 6
check ResolvedAlwaysAnalyzed for 6
check TerminalStatesAreFinal for 6
check ExactNotificationCount for 6
check AnonymousReportsNeverExposeName for 6
check AllReportsWithinCampusPerimeter for 6
check RegularUserCannotDeleteOthersReport for 6
check OnlyAuthorCanMarkNotificationAsRead for 6

