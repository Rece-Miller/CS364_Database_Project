-- query 1
SELECT Planet.PlanetId, COUNT(*) AS NumberOfMoons
FROM StarPlanet JOIN Planet JOIN PlanetMoon
ON StarPlanet.PlanetId = Planet.PlanetId AND Planet.PlanetId = PlanetMoon.PlanetId
WHERE StarPlanet.StarId = 183
GROUP BY Planet.PlanetId
ORDER BY COUNT(*)
LIMIT 5;

-- query 2
SELECT Star.Color, AVG(Star.Mass) AS AverageMass, COUNT(*) AS NumberOfStars
FROM Star
GROUP BY Star.Color
ORDER BY AVG(Star.Mass) DESC
LIMIT 5;

-- query 3
SELECT Planet.PlanetId, COUNT(*) AS NumberOfMoons
FROM StarPlanet JOIN Planet JOIN PlanetMoon
ON StarPlanet.PlanetId = Planet.PlanetId AND Planet.PlanetId = PlanetMoon.PlanetId
WHERE StarPlanet.StarId = 183
GROUP BY Planet.PlanetId
HAVING COUNT(*) > 5;

-- query 4
SELECT Galaxy.GalaxyId, COUNT(BlackHoleStar.StarId) AS NumberOfStars
FROM Galaxy
LEFT JOIN GalaxyBlackHole
    ON Galaxy.GalaxyId = GalaxyBlackHole.GalaxyId
LEFT JOIN BlackHoleStar
    ON GalaxyBlackHole.BlackHoleId = BlackHoleStar.BlackHoleId
LEFT JOIN Star
    ON BlackHoleStar.StarId = Star.StarId
GROUP BY Galaxy.GalaxyId
HAVING COUNT(BlackHoleStar.StarId) >= 1;

-- query 5
SELECT PlanetMoon.PlanetId, COUNT(PlanetMoon.MoonId) AS NumberOfMoons
FROM StarPlanet JOIN PlanetMoon ON StarPlanet.PlanetId = PlanetMoon.PlanetId
WHERE StarPlanet.StarId = 183
GROUP BY PlanetMoon.PlanetId
HAVING COUNT(PlanetMoon.MoonId) > (
    SELECT COUNT(PlanetMoon.MoonId)
    FROM StarPlanet JOIN PlanetMoon ON StarPlanet.PlanetId = PlanetMoon.PlanetId
    WHERE StarPlanet.StarId = 183
    GROUP BY PlanetMoon.PlanetId
    ORDER BY COUNT(PlanetMoon.MoonId) DESC
    LIMIT 1
)

--query 6
Finding the elements that are found on at least one planet but on no
moons. Uses a subquery with NOT IN, comparing Planet Element
against Moon Element

SELECT DISTINCT PlanetElement.NumProtons
FROM PlanetElement
WHERE PlanetElement.NumProtons NOT IN (
    SELECT MoonElement.NumProtons
    FROM MoonElement
)
