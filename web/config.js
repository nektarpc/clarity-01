// The API serves this page, so requests go to the same origin.
// The separate local static server on port 5173 talks to the API on 8080.
window.CLARITY_API_URL = location.port === "5173" ? "http://localhost:8080" : "";
