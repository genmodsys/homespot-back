# HomeSpot REST API

For a detailed view and description of returned DTOs go to the Swagger UI:

`http://127.0.0.1:8080/swagger-ui/index.html`

## General

-   **Base URL:** `http://127.0.0.1:8080`
-   **Examples:** The curl commands use Bash syntax.

------------------------------------------------------------------------

# 1. AlbumController

## Endpoint overview

Album endpoints don't need authentication except the two:

`/albums/tracks?uri={uri}` 

and

`/albums/{id}`

This only if searching by Spotify URI instead of id and the album is not in the database.



  --------------------------------------------------------------------------------
  Method                  Endpoint                         Description
  ----------------------- -------------------------------- -----------------------
  GET                     `/home`                          Check API status

  GET                     `/albums`                        Retrieve all stored
                                                           albums

  GET                     `/albums?name={name}`            Filter albums by artist,
                                                           album and copyright

  GET                     `/albums/{id}`                   Retrieve an album by
                                                           database ID or Spotify
                                                           URI

  GET                     `/albums/{id}/cover`             Retrieve the album
                                                           cover as JPEG

  GET                     `/albums/similar/{artistName}`   Find albums by similar
                                                           artists

  PUT                     `/albums/tracks?uri={uri}`       Import tracks of an album

  DELETE                  `/albums/{id}`                   Delete an album
  
  --------------------------------------------------------------------------------

## GET `/home`

Checks whether the API is reachable.

``` bash
curl http://127.0.0.1:8080/home
```

## GET `/albums`

Returns all stored albums. Results are sorted by `addedAt` in descending
order (newest first).

``` bash
curl http://127.0.0.1:8080/albums
```

Response: JSON array of `AlbumDto` objects.

## GET `/albums?name={name}`

Filters albums by a search term using artist, album. Also the copyright allowing 
to search for e.g. audiophile labels like ECM, Chesky.

``` bash
curl -G http://127.0.0.1:8080/albums \
  --data-urlencode "name=Chopin"
```

Response: JSON array of matching `AlbumDto` objects.

## GET `/albums/{id}`

Returns an album by its database ID or Spotify URI.

-   A numeric value is interpreted as a database ID.
-   A value containing `:` is treated as a Spotify URI.
-   If no matching database entry is found, the controller attempts to
    retrieve a Spotify album as stub and returns it with attribute inlibrary = false.
    If desired then import it with `/sp/addalbum/{uri}`

Using a database ID:

``` bash
curl http://127.0.0.1:8080/albums/123
```

Using a Spotify URI:

``` bash
curl -G http://127.0.0.1:8080/albums/spotify:album:1vKJQC0oJs0ui1EsIHf7KH
```

Response: `AlbumDto`.

## GET `/albums/{id}/cover`

Returns the cover as a JPEG image. The response is cached for 30 days.
The covers are saved with database id, so clear the cache when you delete album table and reimport.

``` bash
curl http://127.0.0.1:8080/albums/123/cover \
  --output cover.jpg
```

## GET `/albums/similar/{artistName}`

Finds albums by similar artists through the `MusicMapService`.

``` bash
curl "http://127.0.0.1:8080/albums/similar/Alice%20Sara%20Ott"
```

Response: JSON array of `AlbumDto` objects.

## PUT `/albums/tracks?uri={uri}`

Adds tracks to an album using its Spotify URI.

``` bash
curl -X PUT -G http://127.0.0.1:8080/albums/tracks \
  --data-urlencode "uri=spotify:album:1vKJQC0oJs0ui1EsIHf7KH"
```

Response: updated `AlbumDto`.

## DELETE `/albums/{id}`

Deletes an album by its database ID.

``` bash
curl -i -X DELETE http://127.0.0.1:8080/albums/123
```

Possible HTTP status codes:

  Status             Meaning
  ------------------ ----------------------------
  `204 No Content`   Album deleted successfully
  `404 Not Found`    Album not found

------------------------------------------------------------------------

# 2. SpotifyController

All endpoints in this controller use the `/sp` prefix.

Spotify authentication must be done before.

## Endpoint overview

  --------------------------------------------------------------------------------
  Method                  Endpoint                         Description
  ----------------------- -------------------------------- -----------------------
  GET                     `/sp/queue`                      Retrieve the Spotify
                                                           playback queue

  GET                     `/sp/devices`                    Retrieve available
                                                           Spotify devices

  GET                     `/sp/status`                     Retrieve the current
                                                           playback status

  POST                    `/sp/addalbum/{uri}`             Add an album to the
                                                           local collection

  GET                     `/sp/refresh`                    Refresh album data

  PUT                     `/sp/seek?positionMs={ms}`       Set the playback
                                                           position

  GET                     `/sp/previous`                   Play the previous track

  GET                     `/sp/next`                       Play the next track

  GET                     `/sp/pause`                      Pause playback

  GET                     `/sp/play?uri={uri}`             Play an album or
                                                           Spotify context

  GET                     `/sp/playalbumtrack?uri={uri}`   Play a track from a
                                                           stored album

  GET                     `/sp/playtrack?uri={uri}`        Play an individual
                                                           Spotify track
                                                           
  --------------------------------------------------------------------------------

## GET `/sp/queue`

Returns the current Spotify playback queue.

``` bash
curl http://127.0.0.1:8080/sp/queue
```


## GET `/sp/devices`

Returns the available Spotify playback devices.

``` bash
curl http://127.0.0.1:8080/sp/devices
```

Response: JSON array of Spotify device entries
(`SpotifyDevicesResponse.Item`).

## GET `/sp/status`

Returns information about the current playback.

``` bash
curl http://127.0.0.1:8080/sp/status
```

Response: `CurrentlyPlayingDto`.

## POST `/sp/addalbum/{uri}`

Adds an album to the local collection using its Spotify URI.

``` bash
curl -X POST \
  "http://127.0.0.1:8080/sp/addalbum/spotify:album:5RnHtbCqLugpau4oH05M2t"
```

Response: `AlbumDto`.

## GET `/sp/refresh`

Refreshes album data through the Spotify service.


``` bash
curl http://127.0.0.1:8080/sp/refresh
```


## PUT `/sp/seek?positionMs={ms}`

Sets the playback position in milliseconds.

Example: seek to 90 seconds (`90000` ms).

``` bash
curl -X PUT -G http://127.0.0.1:8080/sp/seek \
  --data-urlencode "positionMs=90000"
```

On success:

``` json
{
  "status": "ok"
}
```

On failure, the endpoint returns the corresponding HTTP status code with
this response body:

``` json
{
  "status": "error"
}
```

## GET `/sp/previous`

Skips to the previous track.

``` bash
curl http://127.0.0.1:8080/sp/previous
```


## GET `/sp/next`

Skips to the next track.

``` bash
curl http://127.0.0.1:8080/sp/next
```


## GET `/sp/pause`

Pauses playback.

``` bash
curl http://127.0.0.1:8080/sp/pause
```


## GET `/sp/play?uri={uri}`

Starts playback using the supplied URI. The accepted URI type and
playback behavior are determined by `SpotifyService.play(uri)`.

``` bash
curl -G http://127.0.0.1:8080/sp/play \
  --data-urlencode "spotify:album:0PwuOsIEnZ5qUFeE5fEEXp"
```


## GET `/sp/playalbumtrack?uri={uri}`

Plays a track from a stored album and adds the subsequent tracks to the
queue.

``` bash
curl -G http://127.0.0.1:8080/sp/playalbumtrack \
  --data-urlencode "uri=spotify:track:TRACK_ID"
```


## GET `/sp/playtrack?uri={uri}`

Plays an individual track using its Spotify URI.

``` bash
curl -G http://127.0.0.1:8080/sp/playtrack \
  --data-urlencode "uri=spotify:track:TRACK_ID"
```



------------------------------------------------------------------------

# 3. DeviceSettingController

The controller stores the selected Spotify playback device in the database.
It uses the fixed record with ID `1`.

## Endpoint overview

| Method | Endpoint | Description |
|---|---|---|
| GET | `/settings/device` | Retrieve the saved Spotify device setting |
| PUT | `/settings/device` | Save the selected device and activate playback on it |

## GET `/settings/device`

Returns the saved device setting. If no setting with ID `1` exists, an empty
`DeviceSetting` object is returned.

```bash
curl http://127.0.0.1:8080/settings/device
```

Example response:

```json
{
  "deviceId": "4adc7fe83d6d3c0f7a46daa272e085304dc58b84",
  "deviceName": "spotux"
}
```

## PUT `/settings/device`

Saves the selected Spotify device. The request body contains the device ID and
device name. The controller then calls play with that device.

```bash
curl -X PUT http://127.0.0.1:8080/settings/device \
  -H "Content-Type: application/json" \
  -d '{
    "deviceId": "4adc7fe82c6d3c0f7a46daa272e085304dc58b84",
    "deviceName": "spotux"
  }'
```


------------------------------------------------------------------------

# 4. PlaybackScheduleController

Set an alarm clock for day MONDAY to SUNDAY and time, the album URI to start is optional.
If not set the actual queue will start.


## GET `/settings/playback`

```bash
curl http://127.0.0.1:8080/settings/playback
```

Returns a JSON array of all weekdays as `PlaybackSchedule` objects.


## PUT `/settings/playback`

To activate set active: true
Returns a list of all weekdays.

```bash
curl -X 'PUT' \
  'http://127.0.0.1:8080/settings/playback' \
  -H 'Content-Type: application/json' \
  -d '[
  {
    "active": true,
    "albumUri": "spotify:album:7uBQaO7vTO0Ixj1vU8Dkf8",
    "dayOfWeek": "MONDAY",
    "time": "07:05:00"
  }
]'
```


------------------------------------------------------------------------

# 4. SleepScheduleController

Set a sleep timer with DateTime.


## GET `/settings/sleep`

Retrieve current sleep time if set

```bash
curl http://127.0.0.1:8080/settings/sleep
```

Returns a `SleepSchedule` with sleepTime when set or an empty object.


## PUT `/settings/sleep`


```bash
curl -X 'PUT' \
  'http://127.0.0.1:8080/settings/sleep' \
  -H 'Content-Type: application/json' \
  -d '{
  "sleepTime": "2026-12-13T20:30",
  "active": true
}'
```

Returns the new `SleepSchedule`

