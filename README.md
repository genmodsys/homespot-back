# HomeSpot - Backend

HomeSpot is no Spotify clone, it's for managing the personal music collection from Spotify, browsing and playing albums of your library.

It is a combination of **Spring Boot** and **Angular** for a simple overview of your albums and for controlling like a local music collection on a media server.

Album **information** is imported from Spotify and stored in a local database. Not the mediafiles.

I don't see the fun managing hundreds of albums with the official Spotify client, so I'm starting my own one - also to learn Spring/Angular.


## Features

Searching is beside artist or album also the album copyright, allowing to search e.g. for special labels like the audiophile ones ECM, Chesky.

A search for similarities does a search on music-map.de with a given artist and filters your own collection by albums found there.

An alarm clock may be set per day with optional starting a defined album, otherwise the current queue.

Also a sleep timer is available.

Albums can be rated by number.


## Architecture

This Spring Boot part is the backend used by my Angular frontend
found here [homespot-front](https://github.com/genmodsys/homespot-front)

Album information is imported from Spotify and stored in a H2 database.

It is meant to run on one machine permanently, with either the official Spotify client on and connected to your stereo
OR for example Raspberry with raspotify or some other Spotify Connect client.

Anyway it does not need to run there, HomeSpot is the control for connect clients.


## Spotify Authentication

You need to setup a Spotify developer account as described below.

On start you login with any Spotify account.

Any call to the backend then uses that single user logged in and refreshes the
access token automatically, there is no need for session handling or anything else.


## Playback and Settings

Set a Spotify Connect device in the settings. Playback will always activate that device.

Get the available devices:

  `http://127.0.0.1:8080/sp/devices`

Save device:

## PUT `/settings/device`

```bash
curl -X PUT http://127.0.0.1:8080/settings/device \
  -H "Content-Type: application/json" \
  -d '{
    "deviceId": "4adc7fe82c6d3c0f7a46daa272e085304dc58b84",
    "deviceName": "spotux"
  }'
```

Most actions are simple GET requests like get albums, play or play album

  `http://127.0.0.1:8080/albums`

  `http://127.0.0.1:8080/sp/play`

  `http://127.0.0.1:8080/sp/play?uri=spotify:album:3ZsCBY6P5IGezYZCEUx60a`

## Local Database

Adding or removing albums in HomeSpot only changes the local database not the real Spotify library.
If an album not in the database is actual playing, you can add it easy.


## Requirements

  * JDK
  * Maven


## Building from source

Clone the repository:

  `git@github.com:genmodsys/homespot-backend.git`

Cd into homespot-backend folder and run:

  `mvn install`

Put the homespot-0.1.0.jar from target folder and application.yml into the same folder.


## Configure Spotify access

You need a Spotify Developer account on `developer.spotify.com` and create an app to get your Client ID and Client Secret.
Also set the redirect URI on that page:

  `http://127.0.0.1:8080/login/oauth2/code/spotify`

Rename your `application.yml.example` to `application.yml` and set your IDs.


## Configuration for the backend

Configuration parameters are in `config.properties`

| Parameter | Description |
|---|---|
| `MAX_IMPORTS` | Maximum number of albums imported on one refresh.  |
| `IMPORT_TRACKS` | If `true` import tracks at the same time. |
| `REDIRECTION_URL` | The redirect after login to front- or just backend |
| `CORS_ALLOW` | Allow access from the backend running on a different host (DEV) |
| `OPEN_BROWSER` | On start opens URL from STARTUP_URL. Unit Tests don't evaluate and will never open. |
| `STARTUP_URL` | Go to Spotify Login or start without authentication |

**Note:** Importing a large number of albums with their tracks at once may result in Spotify rate limiting ("Too Many Requests") and block the account temporarily.
The WEB-API access - you still will be able to listen music.

Default values are safe enough for a try-out.

Adding tracks later to an album stored without tracks can be done with album URI.

  `PUT /albums/tracks?uri={uri}`


## Build versions

Since HomeSpot uses two technologies, I created builds for each, if one doesn't want to configure two development environments.

Find it here:

[HomeSpot-Backend](https://github.com/genmodsys/homespot-back/releases/latest)

[HomeSpot-Frontend](https://github.com/genmodsys/homespot-front/releases/latest)


## First Start

1.  Configure your Spotify Client ID and Client Secret in `application.yml`.
2.  In the folder with the `homespot-jar` and `application.yml` run

    `java -jar homespot-0.1.0.jar`

3.  After start open `http://127.0.0.1:8080/sp/status`
4.  You will be redirected to Spotify for authentication.
5.  After successful login you will be redirected to `/albums` (the local database will initially be empty).
6.  Start the initial import by calling:

    `GET http://127.0.0.1:8080/sp/refresh`
    
## Frontend from the build
  
Copy the dist folder to any webserver

or start with npm installed server

  http-server `dist/homespot/browser/`

or if using python

cd into `dist/homespot/browser/` 
and start `python3 -m http.server 4200`
  

## API documentation

  [API-Doc](/docs/HomeSpot-API.md)


