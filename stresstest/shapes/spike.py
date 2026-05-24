from locust import LoadTestShape


class SpikeShape(LoadTestShape):
    """
    Spike Test — sudden extreme traffic surge.
    Stages (cumulative seconds):
      0–60s    warm up at 10 users
      60–90s   spike to 200 users
      90–210s  hold spike (2 min)
      210–240s drop back to 10 users
      240–420s recovery at 10 users (3 min)
    """
    stages = [
        {"duration": 60,  "users": 10,  "spawn_rate": 1},
        {"duration": 90,  "users": 200, "spawn_rate": 100},
        {"duration": 210, "users": 200, "spawn_rate": 100},
        {"duration": 240, "users": 10,  "spawn_rate": 100},
        {"duration": 420, "users": 10,  "spawn_rate": 1},
    ]

    def tick(self):
        run_time = self.get_run_time()
        for stage in self.stages:
            if run_time < stage["duration"]:
                return stage["users"], stage["spawn_rate"]
        return None