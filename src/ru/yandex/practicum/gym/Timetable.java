package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {

    private Map<DayOfWeek, DayData> timetable = new HashMap<>();

    public void addNewTrainingSession(TrainingSession session) {
        DayOfWeek day = session.getDayOfWeek();

        DayData data = timetable.computeIfAbsent(day, TOD -> new DayData());

        TimeOfDay time = session.getTimeOfDay();
        List<TrainingSession> listAtTime = data.timeMap.computeIfAbsent(time, TOD -> new ArrayList<>());
        listAtTime.add(session);

        
        int index = Collections.binarySearch(data.sortedSessions, session,
                new Comparator<>() {
                    @Override
                    public int compare(TrainingSession s1, TrainingSession s2) {
                        return s1.getTimeOfDay().compareTo(s2.getTimeOfDay());
                    }
                }
        );

        if (index < 0) {
            index = -(index + 1);
        }

        data.sortedSessions.add(index, session);
    }

    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        DayData data = timetable.get(dayOfWeek);
        if (data == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(data.sortedSessions);
    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        DayData data = timetable.get(dayOfWeek);
        if (data == null) {
            return Collections.emptyList();
        }

        List<TrainingSession> sessions = data.timeMap.get(timeOfDay);
        if (sessions == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(sessions);
    }

    public List<CounterOfTrainings> getCountByCoaches() {
        Map<Coach, Integer> counts = createCounts();

        List<CounterOfTrainings> result = new ArrayList<>();
        for (Map.Entry<Coach, Integer> entry : counts.entrySet()) {
            result.add(new CounterOfTrainings(entry.getKey(), entry.getValue()));
        }

        result.sort(
                new Comparator<CounterOfTrainings>() {
                    @Override
                    public int compare(CounterOfTrainings o1, CounterOfTrainings o2) {
                        return Integer.compare(o1.getCount(), o2.getCount());
                    }
                }.reversed()
        );

        return result;
    }

    private Map<Coach, Integer> createCounts() {
        Map<Coach, Integer> counts = new HashMap<>();

        for (DayData dayData : timetable.values()) {
            for (List<TrainingSession> sessions : dayData.timeMap.values()) {
                for (TrainingSession session : sessions) {
                    Coach coach = session.getCoach();

                    if (counts.containsKey(coach)) {
                        counts.put(coach, counts.get(coach) + 1);
                    } else {
                        counts.put(coach, 1);
                    }
                }
            }
        }
        return counts;
    }

    private static class DayData {
        final TreeMap<TimeOfDay, List<TrainingSession>> timeMap = new TreeMap<>();
        final List<TrainingSession> sortedSessions = new ArrayList<>();
    }
}
