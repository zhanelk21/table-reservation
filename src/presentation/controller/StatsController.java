package presentation.controller;

import application.service.StatisticsService;

/** Әкімшіге арналған есеп. */
public class StatsController {
    private final StatisticsService stats;

    public StatsController(StatisticsService stats) {
        this.stats = stats;
    }

    public String report() {
        return stats.buildReport();
    }
}
