-- query 1
SELECT Planet.Name AS PlanetName, Element.Name AS ElementName,
       PlanetElement.PercentMass
FROM Planet JOIN PlanetElement JOIN Element ON
    Planet.PlanetId = PlanetElement.PlanetId AND
    PlanetElement.NumProtons = Element.NumProtons
WHERE PlanetElement.PlanetId = 4
ORDER BY PercentMass DESC
LIMIT 5;

-- query 2
SELECT Star.Color,
	AVG(Star.Mass) AS AverageMass,
    COUNT(*) AS NumberOfStars
FROM Star
GROUP BY Star.Color
ORDER BY AVG(Star.Mass) DESC
LIMIT 5

-- query 3
SELECT Planet.Name AS PlanetName,
    COUNT(*) AS NumberOfElements
FROM Planet JOIN PlanetElement ON
    Planet.PlanetId = PlanetElement.PlanetId
GROUP BY Planet.PlanetId
HAVING COUNT(*) >= 5
ORDER BY COUNT(*) DESC;

-- query 4
SELECT Galaxy.Name AS GalaxyName,
	COUNT(DISTINCT Star.StarId) AS NumberOfStars
FROM Galaxy
LEFT JOIN GalaxyBlackHole
    ON Galaxy.GalaxyId = GalaxyBlackHole.GalaxyId
LEFT JOIN BlackHoleStar
    ON GalaxyBlackHole.BlackHoleId = BlackHoleStar.BlackHoleId
LEFT JOIN Star
    ON BlackHoleStar.StarId = Star.StarId
GROUP BY Galaxy.GalaxyId, Galaxy.Name
HAVING COUNT(DISTINCT Star.StarId) >= 9
ORDER BY NumberOfStars DESC

-- query 5
SELECT Star.Name AS StarName, Star.Radius AS StarRadius
FROM Star
WHERE Star.Radius > (
	SELECT Star.Radius
	FROM Star
	WHERE Star.StarId = 183
)
ORDER BY Star.Radius DESC;

--query 6
SELECT DISTINCT Element.NumProtons,
	Element.Name AS ElementName
FROM PlanetElement
JOIN Element
    ON PlanetElement.NumProtons = Element.NumProtons
WHERE PlanetElement.NumProtons NOT IN (
	SELECT MoonElement.NumProtons
    FROM MoonElement
)
    ORDER BY Element.NumProtons
)
