from dataclasses import dataclass


@dataclass(frozen=True)
class CampusConfig:
    code: str
    label: str
    latitude: float
    longitude: float
    zoom: int
    min_zoom: int
    city_bounds: tuple[tuple[float, float], tuple[float, float]]
    bounds: tuple[tuple[float, float], ...]


CG_CITY_BOUNDS = ((-7.29, -36.02), (-7.15, -35.80))
CZ_CITY_BOUNDS = ((-6.94, -38.62), (-6.82, -38.49))
SS_CITY_BOUNDS = ((-6.83, -38.31), (-6.71, -38.17))
PT_CITY_BOUNDS = ((-7.11, -37.34), (-6.98, -37.21))
CT_CITY_BOUNDS = ((-6.54, -36.22), (-6.44, -36.10))
SM_CITY_BOUNDS = ((-7.72, -36.96), (-7.62, -36.83))
PB_CITY_BOUNDS = ((-6.84, -37.86), (-6.73, -37.74))


CAMPUSES: dict[str, CampusConfig] = {
    "CAMPINA_GRANDE": CampusConfig(
        code="CAMPINA_GRANDE",
        label="Campina Grande (Sede)",
        latitude=-7.214243,
        longitude=-35.907747,
        zoom=16,
        min_zoom=13,
        city_bounds=CG_CITY_BOUNDS,
        bounds=(
            (-7.216545, -35.912719),
            (-7.216851, -35.912555),
            (-7.216944, -35.912282),
            (-7.217293, -35.909457),
            (-7.216239, -35.905796),
            (-7.212072, -35.905777),
            (-7.211667, -35.905913),
            (-7.211324, -35.906354),
            (-7.211200, -35.907666),
            (-7.212072, -35.909151),
            (-7.214105, -35.909616),
            (-7.214829, -35.910345),
            (-7.215834, -35.912271),
            (-7.216545, -35.912719),
        ),
    ),
    "CAMPINA_GRANDE_CCBS": CampusConfig(
        code="CAMPINA_GRANDE_CCBS",
        label="Campina Grande (CCBS)",
        latitude=-7.211320,
        longitude=-35.918980,
        zoom=17,
        min_zoom=13,
        city_bounds=CG_CITY_BOUNDS,
        bounds=(
            (-7.210597, -35.919943),
            (-7.211453, -35.920268),
            (-7.211559, -35.919810),
            (-7.211691, -35.919240),
            (-7.211791, -35.918807),
            (-7.211859, -35.918621),
            (-7.212001, -35.918199),
            (-7.211134, -35.917701),
            (-7.210816, -35.919021),
            (-7.210597, -35.919943),
        ),
    ),
    "CAJAZEIRAS": CampusConfig(
        code="CAJAZEIRAS",
        label="Cajazeiras",
        latitude=-6.872446,
        longitude=-38.557207,
        zoom=16,
        min_zoom=13,
        city_bounds=CZ_CITY_BOUNDS,
        bounds=(
            (-6.872851, -38.559674),
            (-6.873555, -38.558550),
            (-6.874519, -38.558769),
            (-6.875256, -38.558227),
            (-6.872042, -38.554381),
            (-6.869840, -38.554078),
            (-6.869571, -38.557315),
            (-6.871481, -38.559192),
            (-6.872851, -38.559674),
        ),
    ),
    "SOUSA": CampusConfig(
        code="SOUSA",
        label="Sousa (BR-230)",
        latitude=-6.784729,
        longitude=-38.259304,
        zoom=16,
        min_zoom=13,
        city_bounds=SS_CITY_BOUNDS,
        bounds=(
            (-6.781785, -38.262641),
            (-6.787731, -38.262589),
            (-6.787674, -38.255967),
            (-6.781728, -38.256019),
            (-6.781785, -38.262641),
        ),
    ),
    "SOUSA_CENTRO": CampusConfig(
        code="SOUSA_CENTRO",
        label="Sousa (Centro)",
        latitude=-6.762716,
        longitude=-38.228152,
        zoom=18,
        min_zoom=13,
        city_bounds=SS_CITY_BOUNDS,
        bounds=(
            (-6.762835, -38.228507),
            (-6.763229, -38.228491),
            (-6.763185, -38.227931),
            (-6.762340, -38.227965),
            (-6.762332, -38.227794),
            (-6.762200, -38.227798),
            (-6.762225, -38.228476),
            (-6.762835, -38.228507),
        ),
    ),
    "PATOS": CampusConfig(
        code="PATOS",
        label="Patos",
        latitude=-7.059168,
        longitude=-37.274463,
        zoom=17,
        min_zoom=13,
        city_bounds=PT_CITY_BOUNDS,
        bounds=(
            (-7.058731, -37.277225),
            (-7.059045, -37.276582),
            (-7.059650, -37.276264),
            (-7.059781, -37.275188),
            (-7.060292, -37.275238),
            (-7.060481, -37.274983),
            (-7.060449, -37.274213),
            (-7.060746, -37.272585),
            (-7.059945, -37.272471),
            (-7.059904, -37.272746),
            (-7.059439, -37.272677),
            (-7.059473, -37.272447),
            (-7.058381, -37.272341),
            (-7.057480, -37.275483),
            (-7.057987, -37.275933),
            (-7.057609, -37.276681),
            (-7.058731, -37.277225),
        ),
    ),
    "CUITE": CampusConfig(
        code="CUITE",
        label="Cuité",
        latitude=-6.494735,
        longitude=-36.159079,
        zoom=17,
        min_zoom=14,
        city_bounds=CT_CITY_BOUNDS,
        bounds=(
            (-6.495448, -36.161574),
            (-6.496126, -36.159986),
            (-6.496484, -36.157519),
            (-6.494189, -36.157401),
            (-6.493951, -36.157335),
            (-6.493649, -36.156789),
            (-6.492834, -36.156607),
            (-6.494054, -36.158943),
            (-6.494559, -36.160446),
            (-6.495448, -36.161574),
        ),
    ),
    "SUME": CampusConfig(
        code="SUME",
        label="Sumé",
        latitude=-7.662023,
        longitude=-36.893078,
        zoom=16,
        min_zoom=14,
        city_bounds=SM_CITY_BOUNDS,
        bounds=(
            (-7.661452, -36.895699),
            (-7.663483, -36.893640),
            (-7.665506, -36.892165),
            (-7.665191, -36.890642),
            (-7.660387, -36.891245),
            (-7.659924, -36.891567),
            (-7.658249, -36.893834),
            (-7.658416, -36.894318),
            (-7.659661, -36.895540),
            (-7.661452, -36.895699),
        ),
    ),
    "POMBAL": CampusConfig(
        code="POMBAL",
        label="Pombal",
        latitude=-6.784693,
        longitude=-37.802526,
        zoom=16,
        min_zoom=14,
        city_bounds=PB_CITY_BOUNDS,
        bounds=(
            (-6.787359, -37.804679),
            (-6.787780, -37.803864),
            (-6.787276, -37.801879),
            (-6.785617, -37.802652),
            (-6.785068, -37.802727),
            (-6.784978, -37.800447),
            (-6.784408, -37.800887),
            (-6.783702, -37.801063),
            (-6.783507, -37.800297),
            (-6.781741, -37.801766),
            (-6.781888, -37.801960),
            (-6.781739, -37.802163),
            (-6.782053, -37.802721),
            (-6.782985, -37.802255),
            (-6.783662, -37.803472),
            (-6.784056, -37.803456),
            (-6.784109, -37.804320),
            (-6.787359, -37.804679),
        ),
    ),
}


def get_campus_config(campus_code: str | None) -> CampusConfig:
    if not campus_code:
        return CAMPUSES["CAMPINA_GRANDE"]
    return CAMPUSES.get(campus_code.strip().upper(), CAMPUSES["CAMPINA_GRANDE"])
