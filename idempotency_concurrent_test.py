
import urllib.request
import urllib.error
import json
import uuid
import threading
from concurrent.futures import ThreadPoolExecutor
from getpass import getpass
from datetime import date, timedelta

TOKEN = getpass("Enter fresh admin JWT: ")
URL = "http://localhost:8080/api/tasks"

KEY = str(uuid.uuid4())
barrier = threading.Barrier(10)

body = {
    "title": f"Concurrent Test {KEY[:8]}",
    "description": "Testing concurrent idempotency",
    "status": "TODO",
    "userId": 30001,
    "dueDate": str(date.today() + timedelta(days=7))
}

def send_request(i):
    request = urllib.request.Request(
        URL,
        data=json.dumps(body).encode(),
        headers={
            "Authorization": f"Bearer {TOKEN}",
            "Content-Type": "application/json",
            "Idempotency-Key": KEY
        },
        method="POST"
    )

    barrier.wait()

    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            result = json.loads(response.read())
            return i, response.status, result["id"]

    except urllib.error.HTTPError as e:
        return i, e.code, None

    except Exception as e:
        return i, str(e), None

print("Idempotency Key:", KEY)

with ThreadPoolExecutor(max_workers=10) as executor:
    results = list(executor.map(send_request, range(1, 11)))

ids = set()

for number, status, task_id in results:
    print(f"Request {number}: HTTP {status}, Task ID: {task_id}")
    if task_id is not None:
        ids.add(task_id)

print("Unique task IDs:", ids)
print("Unique task count:", len(ids))

if all(status == 201 for _, status, _ in results) and len(ids) == 1:
    print("PASS: All requests returned the same task.")
else:
    print("CHECK: Inspect the responses.")
