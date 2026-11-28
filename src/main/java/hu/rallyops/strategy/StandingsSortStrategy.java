package hu.rallyops.strategy;

import hu.rallyops.domain.StandingEntry;

import java.util.ArrayList;
import java.util.List;

public interface StandingsSortStrategy {

    String getName();

    List<StandingEntry> sort(List<StandingEntry> entries);

    class TotalTime implements StandingsSortStrategy {

        @Override
        public String getName() {
            return "Osszido szerint";
        }

        @Override
        public List<StandingEntry> sort(List<StandingEntry> entries) {
            List<StandingEntry> sorted = new ArrayList<>(entries);
            sorted.sort(null);
            return sorted;
        }
    }

    class CarNumber implements StandingsSortStrategy {

        @Override
        public String getName() {
            return "Rajtszam szerint novekvoen";
        }

        @Override
        public List<StandingEntry> sort(List<StandingEntry> entries) {
            List<StandingEntry> sorted = new ArrayList<>(entries);
            sorted.sort((a, b) -> Integer.compare(a.car().getCarNumber(), b.car().getCarNumber()));
            return sorted;
        }
    }
}