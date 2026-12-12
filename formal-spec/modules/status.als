open modules/user

module modules/status


abstract sig Status {}
one sig Recebido, EmAnalise, Encaminhado, Resolvido, Rejeitado extends Status {}

sig StatusChange {
    actor: one User,
    newStatus: one Status
}

pred CanTransition[from, to: Status] {
    (from = Recebido and to = EmAnalise) or
    (from = EmAnalise and to in Encaminhado + Resolvido + Rejeitado) or
    (from = Encaminhado and to in Resolvido + Rejeitado)
}

