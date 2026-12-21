# API walkthrough

Start the server using mvn spring-boot:run. In a second terminal:

    curl -i -X POST http://localhost:8080/api/tasks \
      -H 'Content-Type: application/json' \
      -d '{"title":"Learn REST","description":"Build an API"}'

Expect 201 and a Location header (for example /api/tasks/1). Use the ID returned in your response. Example below assumes 1.

    curl -i http://localhost:8080/api/tasks/1
    curl -i -X PUT http://localhost:8080/api/tasks/1 \
      -H 'Content-Type: application/json' \
      -d '{"title":"Learn REST","description":"Done","status":"DONE"}'
    curl -i 'http://localhost:8080/api/tasks?status=DONE'
    curl -i -X DELETE http://localhost:8080/api/tasks/1
    curl -i http://localhost:8080/api/tasks/1

Expected: 200, 200, 200 with the matching list, 204, then 404.

Try POST with {"title":" "}. The result is 400 with a body like:
    {"code":"VALIDATION_FAILED","message":"Check the request fields.","fieldErrors":{"title":"must not be blank"}}

Statuses are case-sensitive. Use the full title/status with PUT. Unknown resource: 404; malformed JSON, missing title or invalid status: 400. The service normalizes missing description to an empty string. Retry POST creates another distinct task (not idempotent).
