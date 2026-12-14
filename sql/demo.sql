SELECT Planet.PlanetId, COUNT(*) AS NumberOfMoons
FROM StarPlanet JOIN Planet JOIN PlanetMoon
ON StarPlanet.PlanetId = Planet.PlanetId AND Planet.PlanetId = PlanetMoon.PlanetId
WHERE StarPlanet.StarId = 183
GROUP BY Planet.PlanetId
ORDER BY COUNT(*)
LIMIT 5;

SELECT Star.Color, AVG(Star.Mass) AS AverageMass, COUNT(*) AS NumberOfStars
FROM Star
GROUP BY Star.Color
ORDER BY AVG(Star.Mass) DESC
LIMIT 5;

SELECT Planet.PlanetId, COUNT(*) AS NumberOfMoons
FROM StarPlanet JOIN Planet JOIN PlanetMoon
ON StarPlanet.PlanetId = Planet.PlanetId AND Planet.PlanetId = PlanetMoon.PlanetId
WHERE StarPlanet.StarId = 183
GROUP BY Planet.PlanetId
HAVING COUNT(*) > 5;
