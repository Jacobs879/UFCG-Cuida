open modules/user

module modules/status


abstract sig Status {}
one sig Recebido, EmAnalise, Encaminhado, Resolvido, Rejeitado extends Status {}

sig StatusChange {
    actor: one User,
    newStatus: one Status
}

