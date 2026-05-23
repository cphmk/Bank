from locust import LoadTestShape


class StressShape(LoadTestShape):
    """
    Stress Test — stepwise load increase to find breaking point.
    Stages (cumulative seconds):
      0–60s    50 users
      60–120s  100 users
      120–180s 150 users
      180–240s 200 users
      240–300s 250 users
      300–360s 300 users
    Test stops when the system fails or all stages complete.
    """
    stages = [
        {"duration": 60,  "users": 50,  "spawn_rate": 10},
        {"duration": 120, "users": 100, "spawn_rate": 10},
        {"duration": 180, "users": 150, "spawn_rate": 10},
        {"duration": 240, "users": 200, "spawn_rate": 10},
        {"duration": 300, "users": 250, "spawn_rate": 10},
        {"duration": 360, "users": 300, "spawn_rate": 10},
    ]

    def tick(self):
        run_time = self.get_run_time()
        for stage in self.stages:
            if run_time < stage["duration"]:
                return stage["users"], stage["spawn_rate"]
        return None