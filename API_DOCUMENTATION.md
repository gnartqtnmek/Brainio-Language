# Brainio REST API Documentation

## Overview
Brainio provides comprehensive REST APIs for language learning platform integration. All APIs return JSON responses and follow RESTful conventions.

## Base URL
```
http://localhost:8080/api
```

## Authentication
Most endpoints require authentication. Include session cookies or use Spring Security authentication.

## Response Format
All API responses follow this structure:
```json
{
  "success": boolean,
  "message": "string",
  "data": object,
  "error": "string"
}
```

---

## 🌍 Language & Course APIs

### GET /api/languages
Get all active languages.
- **Public**: ✅
- **Response**: List of Language objects

```bash
curl http://localhost:8080/api/languages
```

### GET /api/courses
Get all courses or filter by language.
- **Public**: ✅ 
- **Query Params**: `language` (optional)
- **Response**: List of Course objects

```bash
curl "http://localhost:8080/api/courses?language=en"
```

### GET /api/courses/{courseId}
Get course details with lessons.
- **Public**: ✅
- **Response**: Course object with lessons array

```bash
curl http://localhost:8080/api/courses/1
```

---

## 📚 Lesson & Exercise APIs

### GET /api/lessons/{lessonId}
Get lesson details with exercises.
- **Auth Required**: ✅
- **Response**: Lesson object with exercises array

```bash
curl -H "Cookie: JSESSIONID=..." http://localhost:8080/api/lessons/1
```

### GET /api/exercises/{exerciseId}
Get exercise details with options.
- **Auth Required**: ✅
- **Response**: Exercise object with options array

```bash
curl -H "Cookie: JSESSIONID=..." http://localhost:8080/api/exercises/1
```

### POST /api/exercises/{exerciseId}/submit
Submit answer for an exercise.
- **Auth Required**: ✅
- **Body**: `{"answer": "user_answer"}`
- **Response**: Submission result with score

```bash
curl -X POST \
  -H "Cookie: JSESSIONID=..." \
  -H "Content-Type: application/json" \
  -d '{"answer":"Hello"}' \
  http://localhost:8080/api/exercises/1/submit
```

---

## 📊 Progress APIs

### GET /api/progress
Get user's learning progress.
- **Auth Required**: ✅
- **Response**: Complete progress data

```bash
curl -H "Cookie: JSESSIONID=..." http://localhost:8080/api/progress
```

### GET /api/progress/lesson/{lessonId}
Get progress for specific lesson.
- **Auth Required**: ✅
- **Response**: UserProgress object

```bash
curl -H "Cookie: JSESSIONID=..." http://localhost:8080/api/progress/lesson/1
```

---

## 👤 User APIs

### GET /api/profile
Get user profile with statistics.
- **Auth Required**: ✅
- **Response**: User profile with learning stats

```bash
curl -H "Cookie: JSESSIONID=..." http://localhost:8080/api/profile
```

### GET /api/leaderboard
Get top users by points and streak.
- **Auth Required**: ✅
- **Response**: Leaderboard data

```bash
curl -H "Cookie: JSESSIONID=..." http://localhost:8080/api/leaderboard
```

---

## 📈 Statistics APIs

### GET /api/stats
Get system statistics.
- **Public**: ✅
- **Response**: Platform statistics

```bash
curl http://localhost:8080/api/stats
```

### GET /api/search
Search courses by query.
- **Public**: ✅
- **Query Params**: `query` (required)
- **Response**: Search results

```bash
curl "http://localhost:8080/api/search?query=english"
```

---

## 🔒 Security Notes

1. **CSRF Protection**: Disabled for API endpoints
2. **CORS**: Enabled for cross-origin requests
3. **Rate Limiting**: Not implemented (add if needed)
4. **Authentication**: Session-based (Spring Security)

## Error Handling

API returns appropriate HTTP status codes:
- `200` - Success
- `400` - Bad Request
- `401` - Unauthorized
- `403` - Forbidden
- `404` - Not Found
- `500` - Internal Server Error

Error response example:
```json
{
  "success": false,
  "message": "Validation failed",
  "error": "Invalid input data"
}
```

## Frontend Integration Examples

### JavaScript/AJAX
```javascript
// Get languages
fetch('/api/languages')
  .then(response => response.json())
  .then(data => console.log(data));

// Submit exercise
fetch('/api/exercises/1/submit', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({answer: 'Hello'})
})
.then(response => response.json())
.then(result => console.log(result));
```

### React Example
```jsx
const [languages, setLanguages] = useState([]);

useEffect(() => {
  fetch('/api/languages')
    .then(res => res.json())
    .then(data => setLanguages(data));
}, []);
```

## Testing
Use tools like Postman, curl, or browser developer tools to test APIs.
Ensure proper authentication for protected endpoints.
