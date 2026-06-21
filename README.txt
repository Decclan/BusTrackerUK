
# Android Bus Tracker App

Project developed to showcase API data integration and realtime UI displays.

## Features

- Search bus stops by entering postcode, displays local stops.
- User can save stops to a favourites list stored in Room DB.
- Maps feature shows saved stops and live bus tracking.


## API Reference

#### Bus Open Data Service Api

```http
  GET api/v1/datafeed/
```

| Parameter | Type     | Description                |
| :-------- | :------- | :------------------------- |
| `api_key` | `string` | API key |
| `boundingBox` | `string` | Location |

#### Postcodes Api Service

```http
  GET postcodes/{postcode}
```

| Parameter | Type     | Description                       |
| :-------- | :------- | :-------------------------------- |
| `postcode`      | `string` | UK Registered Postcodes |

#### Transport Api Service

```http
  GET v3/uk/bus/stop/{atcoCode}/live.json
```

| Parameter | Type     | Description                       |
| :-------- | :------- | :-------------------------------- |
| `atcoCode`      | `string` | atco Code Locations |
| `app_id`      | `string` | App ID |
| `app_key`      | `string` | App Key |
| `group`      | `string` | Group. Default: route |
| `nextbuses`      | `string` | Next Sheduled Buses. Default: no|
| `nextbuses`      | `int` | Limit. Default: 10|



## Screenshots

![App Screenshot](https://dummyimage.com/468x300?text=App+Screenshot+Here)

