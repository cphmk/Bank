from locust import LoadTestShape


class LoadShape(LoadTestShape):
    """
    Load Test — steady-state load.
    Stages (cumulative seconds):
      0–60s   ramp to 50 users
      60–120s ramp to 100 users
      120–420s hold at 100 users (5 min)
      420–480s ramp down
    """
    stages = [
        {"duration": 60,  "users": 50,  "spawn_rate": 1},
        {"duration": 120, "users": 100, "spawn_rate": 1},
        {"duration": 420, "users": 100, "spawn_rate": 10},
        {"duration": 480, "users": 0,   "spawn_rate": 10},
    ]

    def tick(self):
        run_time = self.get_run_time()
        for stage in self.stages:
            if run_time < stage["duration"]:
                return stage["users"], stage["spawn_rate"]
        return None
