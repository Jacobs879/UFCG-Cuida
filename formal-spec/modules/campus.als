module modules/campus

abstract sig Campus {}
one sig
    CampinaGrande,
    CampinaGrandeCCBS,
    Cajazeiras,
    Sousa,
    SousaCentro,
    Patos,
    Cuite,
    Sume,
    Pombal
extends Campus {}

-- Representa coordenadas geograficas dentro do perimetro permitido (ate 100 m) de um campus
sig GeoLocation {
    withinPerimeterOf: set Campus
}