# Video Category API

## Overview

Videos now support a category relationship. Upload requests provide a
`categoryId`, and video responses include both the category ID and category
details.

## Upload a Video

### Endpoint

```http
POST /api/videos
Content-Type: multipart/form-data
Authorization: Bearer <token>
```

### Multipart Fields

| Field | Required | Description |
|---|---:|---|
| `video` | Yes | Video file |
| `thumbnail` | No | Thumbnail file |
| `data` | Yes | JSON video metadata |

### `data` Request Body

```json
{
  "title": "My Video",
  "description": "Video description",
  "visibility": "PUBLIC",
  "categoryId": "550e8400-e29b-41d4-a716-446655440000"
}
```

### Success Response

```http
HTTP/1.1 201 Created
```

```json
{
  "id": "3f4e49f8-c01f-4b15-8f23-6177bb81783a",
  "title": "My Video",
  "description": "Video description",
  "thumbnailUrl": "/videos/3f4e49f8-c01f-4b15-8f23-6177bb81783a/thumbnail",
  "videoUrl": "/videos/3f4e49f8-c01f-4b15-8f23-6177bb81783a/stream",
  "status": "READY",
  "visibility": "PUBLIC",
  "createdAt": "2026-12-25T14:40:00Z",
  "uploaderName": "admin",
  "uploaderProfileUrl": "/users/0f1c2d3e-4a5b-6789-abcd-ef0123456789/profile",
  "durationSeconds": 120,
  "viewCount": 0,
  "categoryId": "550e8400-e29b-41d4-a716-446655440000",
  "category": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Music",
    "description": "Music videos"
  }
}
```

### Error Responses

```http
HTTP/1.1 404 Not Found
```

```json
{
  "message": "Category not found"
}
```

If `categoryId` is missing, validation returns HTTP `400`.

## Fetch One Video

### Endpoint

```http
GET /api/videos/{id}
```

### Success Response

```http
HTTP/1.1 200 OK
```

```json
{
  "id": "3f4e49f8-c01f-4b15-8f23-6177bb81783a",
  "title": "My Video",
  "description": "Video description",
  "thumbnailUrl": "/videos/3f4e49f8-c01f-4b15-8f23-6177bb81783a/thumbnail",
  "videoUrl": "/videos/3f4e49f8-c01f-4b15-8f23-6177bb81783a/stream",
  "status": "READY",
  "visibility": "PUBLIC",
  "createdAt": "2026-12-25T14:40:00Z",
  "uploaderName": "admin",
  "uploaderProfileUrl": "/users/0f1c2d3e-4a5b-6789-abcd-ef0123456789/profile",
  "durationSeconds": 120,
  "viewCount": 1,
  "categoryId": "550e8400-e29b-41d4-a716-446655440000",
  "category": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Music",
    "description": "Music videos"
  }
}
```

## Fetch Videos

### Endpoint

```http
GET /api/videos?keyword=&page=0&size=10
```

### Success Response

```http
HTTP/1.1 200 OK
```

```json
{
  "content": [
    {
      "id": "3f4e49f8-c01f-4b15-8f23-6177bb81783a",
      "title": "My Video",
      "description": "Video description",
      "thumbnailUrl": "/videos/3f4e49f8-c01f-4b15-8f23-6177bb81783a/thumbnail",
      "videoUrl": "/videos/3f4e49f8-c01f-4b15-8f23-6177bb81783a/stream",
      "status": "READY",
      "visibility": "PUBLIC",
      "createdAt": "2026-12-25T14:40:00Z",
      "uploaderName": "admin",
      "uploaderProfileUrl": "/users/0f1c2d3e-4a5b-6789-abcd-ef0123456789/profile",
      "durationSeconds": 120,
      "viewCount": 1,
      "categoryId": "550e8400-e29b-41d4-a716-446655440000",
      "category": {
        "id": "550e8400-e29b-41d4-a716-446655440000",
        "name": "Music",
        "description": "Music videos"
      }
    }
  ],
  "pageable": {},
  "last": true,
  "totalPages": 1,
  "totalElements": 1,
  "size": 10,
  "number": 0,
  "sort": {},
  "first": true,
  "numberOfElements": 1,
  "empty": false
}
```
