module modules/user

sig InstitutionalEmail {}
sig Name {}
sig RegistrationNumber {}

abstract sig Role {}
one sig UserRole, TriageRole extends Role {}

sig User {
    email: one InstitutionalEmail,
    firstName: one Name,
    registrationNumber: lone RegistrationNumber,
    role: one Role
}
