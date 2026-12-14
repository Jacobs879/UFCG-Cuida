module modules/report

open modules/campus
open modules/user
open modules/status

open util/boolean

abstract sig Category {}
one sig BanheirosHigiene, Iluminacao, AguaInstalacoes, Equipamentos, Acessibilidade, EstruturaMobiliario extends Category {}

sig Report {
    author: one User,
    campus: one Campus,
    category: one Category,
    location: one GeoLocation,
    status: one Status,
    showFirstName: one Bool,
    publicAuthor: lone Name,
    supporters: set User,
    history: seq StatusChange
}

-- Apenas o autor do relato ou membro da equipe de triagem pode excluir o relato
pred CanDeleteReport[actor: User, r: Report] {
    actor = r.author or actor.role = TriageRole
}
