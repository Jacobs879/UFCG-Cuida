from dataclasses import dataclass


@dataclass(frozen=True)
class CampusConfig:
    code: str
    label: str
    latitude: float
    longitude: float
    zoom: int


CAMPUSES: dict[str, CampusConfig] = {
    "CAMPINA_GRANDE": CampusConfig("CAMPINA_GRANDE", "Campina Grande (Sede)", -7.2145, -35.9088, 17),
    "CAJAZEIRAS": CampusConfig("CAJAZEIRAS", "Cajazeiras", -6.8902, -38.5561, 16),
    "SOUSA": CampusConfig("SOUSA", "Sousa", -6.7623, -38.2292, 16),
    "PATOS": CampusConfig("PATOS", "Patos", -7.0642, -37.2756, 16),
    "CUITE": CampusConfig("CUITE", "Cuité", -6.4847, -36.1536, 16),
    "SUME": CampusConfig("SUME", "Sumé", -7.6742, -36.8856, 16),
    "POMBAL": CampusConfig("POMBAL", "Pombal", -6.7745, -37.7988, 16),
}


def get_campus_config(campus_code: str | None) -> CampusConfig:
    if not campus_code:
        return CAMPUSES["CAMPINA_GRANDE"]
    return CAMPUSES.get(campus_code.upper(), CAMPUSES["CAMPINA_GRANDE"])
