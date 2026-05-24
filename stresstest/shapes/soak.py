from locust import LoadTestShape


class SoakShape(LoadTestShape):
    """
    Soak Test — extended duration at moderate load.
    Stages (cumulative seconds):
      0–120s    ramp to 50 users
      120–1920s hold at 50 users (30 min)
      1920–2040s ramp down
    """
    stages = [
        {"duration": 120,  "users": 50, "spawn_rate": 1},
        {"duration": 1920, "users": 50, "spawn_rate": 10},
        {"duration": 2040, "users": 0,  "spawn_rate": 10},
    ]

    def tick(self):
        run_time = self.get_run_time()
        for stage in self.stages:
            if run_time < stage["duration"]:
                return stage["users"], stage["spawn_rate"]
        return None