module ufcg_cuida

open util/boolean

-- Dominios e tipos basicos
sig InstitutionalEmail {}
sig Name {}

abstract sig Role {}
one sig UserRole, TriageRole extends Role {}

abstract sig Campus {}
one sig CampinaGrande, Cajazeiras, Sousa, Patos, Cuite, Sume, Pombal extends Campus {}

abstract sig Category {}
one sig BanheirosHigiene, Iluminacao, AguaInstalacoes, Equipamentos, Acessibilidade, EstruturaMobiliario extends Category {}

abstract sig Status {}
one sig Recebido, EmAnalise, Encaminhado, Resolvido, Rejeitado extends Status {}

-- Entidades principais do dominio
sig User {
    email: one InstitutionalEmail,
    firstName: one Name,
    role: one Role
}

sig StatusChange {
    actor: one User,
    newStatus: one Status
}

sig Report {
    author: one User,
    campus: one Campus,
    category: one Category,
    status: one Status,
    showFirstName: one Bool,
    publicAuthor: lone Name,
    supporters: set User,
    history: set StatusChange
}

sig Notification {
    recipient: one User,
    report: one Report,
    targetStatus: one Status
}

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
    all r: Report, sc: r.history | sc.actor.role = TriageRole
}

-- RF-02 e RF-08: cada registro de historico pertence a exatamente um relato
fact HistoryOwnership {
    all sc: StatusChange | one r: Report | sc in r.history
}

-- RF-10: toda mudanca de situacao gera uma notificacao para o autor do relato
fact NotificationOnStatusChange {
    all r: Report, sc: r.history |
        some n: Notification |
            n.recipient = r.author and
            n.report = r and
            n.targetStatus = sc.newStatus
}

-- Se nao ha historico de triagem, o relato permanece no estado inicial Recebido
fact InitialStatusConsistency {
    all r: Report | no r.history implies r.status = Recebido
}

-- Predicado de simulacao de um cenario valido do sistema
pred ShowValidSystem {
    some r1, r2: Report |
        r1 != r2 and
        r1.showFirstName = False and
        r2.showFirstName = True and
        some r1.history and
        some r2.supporters
}

run ShowValidSystem for 4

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
    all r: Report, sc: r.history |
        some n: Notification |
            n.recipient = r.author and
            n.report = r and
            n.targetStatus = sc.newStatus
}

-- Garante que a lista de apoiadores e um conjunto (sem votos duplicados por usuario)
assert UniqueSupportersSet {
    all r: Report, u: User | u in r.supporters implies #(r.supporters & u) = 1
}

check NoIdentityLeakWhenAnonymous for 6
check OnlyTriageChangesStatus for 6
check AuthorAlwaysNotified for 6
check UniqueSupportersSet for 6
