# Projet Réservations – API Artistes

## Voir les artistes

- `GET /api/artists` : la liste de tous les artistes
- `GET /api/artists/1` : l'artiste n° 1

## Les liens

Chaque réponse contient des liens (`_links`) pour naviguer dans l'API :

- `self` : l'adresse de l'artiste
- `artists` : l'adresse de la liste des artistes

Exemple :

```json
{
  "id": 1,
  "firstname": "Daniel",
  "lastname": "Marcelin",
  "_links": {
    "self": { "href": "http://localhost:8080/api/artists/1" },
    "artists": { "href": "http://localhost:8080/api/artists" }
  }
}
```

## Ajouter, modifier, supprimer

Il faut un compte administrateur.

- `POST /api/admin/artists` : ajouter un artiste
- `PUT /api/admin/artists/1` : modifier l'artiste n° 1
- `DELETE /api/admin/artists/1` : supprimer l'artiste n° 1

Il faut aussi envoyer le jeton CSRF : l'API le donne dans le cookie `XSRF-TOKEN`,
et on le renvoie dans l'en-tête `X-XSRF-TOKEN`.