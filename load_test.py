import json
import random
import statistics
import time
import concurrent.futures
import urllib.request
import urllib.error

URL = "http://localhost:8080/bid-request"
NUM_REQUESTS = 1000
CONCURRENCY = 100

def send_request(_i):
    payload = {
        "publisherId": f"pub-{random.randint(1, 5)}",
        "adSlotId": f"slot-{random.randint(1, 10)}",
        "country": random.choice(["US", "IN", "UK", "DE"]),
        "device": random.choice(["mobile", "desktop", "tablet"]),
        "floorPrice": round(random.uniform(0.5, 3.0), 2),
    }
    data = json.dumps(payload).encode("utf-8")
    request = urllib.request.Request(
        URL,
        data=data,
        headers={"Content-Type": "application/json"},
        method="POST",
    )

    start = time.perf_counter()
    try:
        with urllib.request.urlopen(request, timeout=5) as response:
            response.read()
    except (urllib.error.URLError, urllib.error.HTTPError):
        return None
    return (time.perf_counter() - start) * 1000.0

def percentile(sorted_values, p):
    if not sorted_values:
        return 0.0
    index = max(0, int(len(sorted_values) * p) - 1)
    return sorted_values[index]

def main():
    latencies = []
    failures = 0

    start_time = time.perf_counter()
    with concurrent.futures.ThreadPoolExecutor(max_workers=CONCURRENCY) as executor:
        futures = [executor.submit(send_request, i) for i in range(NUM_REQUESTS)]
        for future in concurrent.futures.as_completed(futures):
            result = future.result()
            if result is None:
                failures += 1
            else:
                latencies.append(result)
    total_wall_time = time.perf_counter() - start_time

    if not latencies:
        print("No successful requests - is the service running on localhost:8080?")
        return

    latencies.sort()
    avg = statistics.mean(latencies)
    p50 = percentile(latencies, 0.50)
    p95 = percentile(latencies, 0.95)
    p99 = percentile(latencies, 0.99)

    print("=== Load test results ===")
    print(f"Total requests sent:     {NUM_REQUESTS}")
    print(f"Successful responses:    {len(latencies)}")
    print(f"Failed requests:         {failures}")
    print(f"Total wall-clock time:   {total_wall_time:.2f} s")
    print(f"Average latency:         {avg:.2f} ms")
    print(f"p50 latency:             {p50:.2f} ms")
    print(f"p95 latency:             {p95:.2f} ms")
    print(f"p99 latency:             {p99:.2f} ms")

if __name__ == "__main__":
    main()
