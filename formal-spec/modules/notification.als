module modules/notification

open modules/user
open modules/report
open modules/status

sig Notification {
    recipient: one User,
    report: one Report,
    targetStatus: one Status
}

