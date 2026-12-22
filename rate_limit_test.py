
import urllib.request
import urllib.error
from concurrent.futures import ThreadPoolExecutor
from collections import Counter
from getpass import getpass
import time

URL = "http://localhost:8080/api/tasks/60001"
TOKEN = getpass("Enter your JWT token: ")

def send_request(i):
    request = urllib.request.Request(
        URL,
        headers={"Authorization": f"Bearer {TOKEN}"}
    )

    try:
        with urllib.request.urlopen(request, timeout=15) as response:
            return response.status

    except urllib.error.HTTPError as e:
        return e.code

    except Exception as e:
        return f"Error: {e}"

start = time.time()

with ThreadPoolExecutor(max_workers=100) as executor:
    results = list(executor.map(send_request, range(100)))

counts = Counter(results)

print("\n--- Rate Limiting Test Results ---")
print("Total requests:", len(results))

for status, count in counts.items():
    print(f"HTTP {status}: {count}")

print(f"Time taken: {time.time() - start:.2f} seconds")
