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
    one r: Report |
        r.showFirstName = True and
        #r.history = 1 and
        #r.supporters = 1
    #User <= 3
    #Notification = 1
}

run ShowSimpleSystem for 3

-- Assercoes para verificacao formal no Alloy Analyzer

-- Garante que nenhum relato anonimo expoe o primeiro nome publicamente
assert NoIdentityLeakWhenAnonymous {
    all r: Report | r.showFirstName = False implies no r.publicAuthor
}

-- Garante que nenhum usuario comum realiza alteracao de situacao
assert OnlyTriageChangesStatus {
    all sc: StatusChange | sc.actor.role = TriageRole
}

-- Garante que o autor sempre possui notificacao para mudancas no seu relato
assert AuthorAlwaysNotified {
    all r: Report, sc: r.history.elems |
        some n: Notification |
            n.recipient = r.author and
            n.report = r and
            n.targetStatus = sc.newStatus
}

-- Garante que a lista de apoiadores e um conjunto (sem votos duplicados por usuario)
assert UniqueSupportersSet {
    all r: Report, u: User | u in r.supporters implies #(r.supporters & u) = 1
}

assert ResolvedAlwaysAnalyzed {
    all r: Report | r.status = Resolvido implies
        (some sc: r.history.elems | sc.newStatus = EmAnalise)
}

assert TerminalStatesAreFinal {
    all r: Report, i: r.history.inds - r.history.lastIdx |
        r.history[i].newStatus not in Resolvido + Rejeitado
}

check ResolvedAlwaysAnalyzed for 6
check TerminalStatesAreFinal for 6
check NoIdentityLeakWhenAnonymous for 6
check OnlyTriageChangesStatus for 6
check AuthorAlwaysNotified for 6
check UniqueSupportersSet for 6
