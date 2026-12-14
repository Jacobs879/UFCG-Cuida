module modules/notification

open modules/user
open modules/report
open modules/status
open util/boolean

sig Notification {
    recipient: one User,
    report: one Report,
    targetStatus: one Status,
    read: one Bool
}

-- Apenas o destinatario (autor do relato) pode marcar sua notificacao como lida
pred CanMarkAsRead[actor: User, n: Notification] {
    actor = n.recipient
}

