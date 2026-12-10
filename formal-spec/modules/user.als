module modules/user

sig InstitutionalEmail {}
sig Name {}

abstract sig Role {}
one sig UserRole, TriageRole extends Role {}

sig User {
    email: one InstitutionalEmail,
    firstName: one Name,
    role: one Role
}
