
import urllib.request
import json
import uuid
import time
from getpass import getpass
from datetime import date, timedelta

TOKEN = getpass("Enter fresh admin JWT: ")
URL = "http://localhost:8080/api/tasks"

success = 0
failed = 0
batch = uuid.uuid4().hex[:8]

for i in range(1, 131):

    status = "TODO" if i <= 65 else "DONE"

    body = {
        "title": f"Paging Demo {batch} - {i:03}",
        "description": "Task for pagination review",
        "status": status,
        "userId": 30001 if i % 2 else 30002,
        "dueDate": str(date.today() + timedelta(days=7))
    }

    request = urllib.request.Request(
        URL,
        data=json.dumps(body).encode(),
        headers={
            "Authorization": f"Bearer {TOKEN}",
            "Content-Type": "application/json",
            "Idempotency-Key": str(uuid.uuid4())
        },
        method="POST"
    )

    try:
        with urllib.request.urlopen(request, timeout=15) as response:
            result = json.loads(response.read())
            success += 1
            print(f"{i}/130 | {status} | Task ID: {result['id']}")

    except Exception as e:
        failed += 1
        print(f"{i}/130 | Failed: {e}")

    time.sleep(0.15)

print("Successful:", success)
print("Failed:", failed)
